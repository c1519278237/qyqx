"""Run the synthetic ForecastIT on a new private MySQL instance. Windows x64."""
import argparse
import os
from pathlib import Path
import secrets
import shutil
import socket
import subprocess
import sys
import tempfile
import threading
import time

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "forecast"))
from api import app
from werkzeug.serving import make_server


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--mysql-home", required=True, type=Path)
    parser.add_argument("--view-seconds", type=int, default=0, choices=range(601), metavar="0..600")
    params = parser.parse_args()
    home = params.mysql_home.resolve()
    daemon = home / "bin/mysqld.exe"
    admin = home / "bin/mysqladmin.exe"
    maven = shutil.which("mvn.cmd")
    if not (daemon.is_file() and admin.is_file() and maven):
        sys.exit("Requires MySQL 8 for Windows and mvn.cmd in PATH")
    with tempfile.TemporaryDirectory(prefix="qyqx-") as temp:
        folder = Path(temp)
        data = folder / "data"
        args = [daemon, "--no-defaults", f"--basedir={home}", f"--datadir={data}",
                f"--tmpdir={folder}", "--secure-file-priv=NULL", "--console"]
        subprocess.run([*args, "--initialize-insecure"], cwd=folder, check=True)
        with socket.socket() as sock:
            sock.bind(("127.0.0.1", 0))
            port = sock.getsockname()[1]
        token = secrets.token_hex(8)
        db = "demo" + token
        user = "app" + token
        password = secrets.token_hex(24)
        root_password = secrets.token_hex(24)
        init = folder / "init.sql"
        init.write_text(
            f"ALTER USER 'root'@'localhost' IDENTIFIED BY '{root_password}';\n"
            f"CREATE DATABASE {db} CHARACTER SET utf8mb4;\n"
            f"CREATE USER '{user}'@'127.0.0.1' IDENTIFIED BY '{password}';\n"
            f"GRANT CREATE, SELECT, INSERT, UPDATE, DELETE, REFERENCES, INDEX ON {db}.* TO '{user}'@'127.0.0.1';\n",
            encoding="ascii")
        auth = folder / "client.cnf"
        auth.write_text(f"[client]\nuser=root\npassword={root_password}\n", encoding="ascii")
        ctl = [admin, f"--defaults-file={auth}", "--no-login-paths", "--protocol=TCP",
               "--host=127.0.0.1", f"--port={port}", "--connect-timeout=2"]
        proc = subprocess.Popen([*args, f"--init-file={init}", "--bind-address=127.0.0.1",
                                 "--mysqlx=OFF", f"--port={port}", "--skip-log-bin"], cwd=folder)
        try:
            for _ in range(90):
                if proc.poll() is not None:
                    raise RuntimeError("MySQL startup failed")
                if subprocess.run([*ctl, "status"], capture_output=True).returncode == 0:
                    break
                time.sleep(0.5)
            else:
                raise TimeoutError("MySQL not ready")
            init.unlink()
            with make_server("127.0.0.1", 0, app, threaded=True) as server:
                thread = threading.Thread(target=server.serve_forever, daemon=True)
                thread.start()
                try:
                    env = dict(os.environ, QYQX_IT_TOKEN=token, QYQX_IT_PASSWORD=password,
                               QYQX_IT_PORT=str(port), QYQX_IT_FLASK=str(server.server_port),
                               QYQX_IT_VIEW=str(params.view_seconds))
                    subprocess.run([maven, "-B", "-ntp", "-Dtest=ForecastIT", "test"],
                                   cwd=ROOT / "backend", check=True, env=env)
                finally:
                    server.shutdown()
                    thread.join()
        finally:
            if proc.poll() is None:
                try:
                    subprocess.run([*ctl, "shutdown"], timeout=30, capture_output=True)
                    proc.wait(timeout=10)
                finally:
                    if proc.poll() is None:
                        proc.terminate()
                        proc.wait()


if __name__ == "__main__":
    main()
