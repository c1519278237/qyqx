# 千预千寻 · MySQL 8 演示库

原归档没有提供建表脚本。这套结构根据 [Java 实体](../backend/src/main/java/com/example/parking/pojo/entity)、[Mapper 与批量写入代码](../backend/src/main/java/com/example/parking/mapper)、[XML 查询](../backend/src/main/resources/mapper)推导。表名和字段对应现有接口，字段宽度、非空约束、精度、默认值、外键和索引是为本地演示选择的。所有样例均为合成数据。

## 原生 MySQL 隔离测试

按[仓库根目录的命令](../README.md#原生-mysql-与浏览器查询)启动 [mysql_demo.py](mysql_demo.py)。仅支持 Windows x64。脚本需要本机已解压的 MySQL 8.4、可用的 `mvn.cmd` 和 Python 预测服务依赖。省略 `--view-seconds` 时直接执行自动测试，设置 1 至 600 秒会在批次重跑后保留浏览器查询时间。

脚本用临时目录初始化新实例，忽略系统 MySQL 配置，禁用 X 协议，只绑定 127.0.0.1。首次启动通过初始化文件设置随机管理口令并创建独立库和临时账号，应用只获得该库的读写及建表权限。Flask 和 Spring Boot 分别使用随机回环端口。正常退出后关闭服务并移除本次数据库，Maven 测试报告保留在 backend/target。无需安装 Windows 服务或提供已有数据库凭据。

验证使用官方 Windows ZIP 8.4.13.1，JDBC 报告 MySQL Server 8.4.13。通过 Druid 直接执行 01 至 03 三份 SQL，生成合成车库和历史。预测、分页、并发写回及第三库历史不足由 [ForecastIT](../backend/src/test/java/com/example/parking/ForecastIT.java) 验证。实际浏览器另外测试了地点切换、半点两个时段、空结果和移动端宽度。仅限本地演示。

## 升级已有演示库

已有上一版演示库时，**跳过下方初始化步骤**。不要重导种子或历史记录。先备份并暂停预测写入，确认旧表来自本仓库、`probability` 为无自定义默认值的 DOUBLE，且车库编号与预测时间均非空。定制表结构请先单独核对。升级只涉及 `parking_prediction`。

[独立升级工具](../backend/src/test/java/com/example/parking/PredictionUpgrade.java)由 JDK 17 直接运行，不会启动 Spring 或执行建库脚本。沿用本地环境变量 `PARKING_DB_URL`、`PARKING_DB_USER` 和 `PARKING_DB_PASSWORD`。以下命令在 `database/` 执行，将驱动路径替换为本机 MySQL Connector/J JAR 的实际路径，最后一个参数替换为预期库名。URL 选中的库与该名称必须完全一致。

```sh
java -cp /path/to/mysql-connector-java-8.0.28.jar ../backend/src/test/java/com/example/parking/PredictionUpgrade.java --check parking
```

- 只读检查会列出每个重复组的车库编号、预测时刻和行数。发现冲突时退出码非零。两个模式都在任何结构变更前执行检查，不选择或删除重复记录。请先核对冲突来源和保留方案。
- 检查通过后才使用下面的命令。工具先按需新增联合唯一索引，再允许 `probability` 为空，保留原普通索引和现有数据。MySQL DDL 会隐式提交，若第二步失败，处理原因后可重跑。最后再次只读检查，两项应均为 `true`。

```sh
java -cp /path/to/mysql-connector-java-8.0.28.jar ../backend/src/test/java/com/example/parking/PredictionUpgrade.java --apply parking
java -cp /path/to/mysql-connector-java-8.0.28.jar ../backend/src/test/java/com/example/parking/PredictionUpgrade.java --check parking
```

[升级测试](../backend/src/test/java/com/example/parking/PredictionUpgradeTest.java)可在 `backend/` 运行 `mvn -Dtest=PredictionUpgradeTest test`。测试使用 H2 内存库的 MySQL 兼容模式，覆盖库名校验、重复报告、升级前后逐行比对、重跑和中断后续跑。尚未在原生 MySQL 8 上实测。

## 新建空库的初始化顺序

在隔离的 MySQL 8 实例中新建并选中一个 **utf8mb4 空库**，确保 Java 连接指向同一个库。使用 MySQL 8.0.16 或更新版本，让 CHECK 约束生效。若使用保留了 `carpark.` 限定名的历史版 Mapper，库名也要选 `carpark`，或先统一 Mapper 的库名。以下命令在当前目录启动的 MySQL 客户端内执行。

```sql
SELECT DATABASE();
SHOW TABLES;
SOURCE 01_schema.sql
SOURCE 02_seed.sql
SOURCE 03_history.sql
```

第一步先确认选中的库确实为空。脚本不创建或切换数据库，不删除表，也不覆盖同名记录。每个脚本只执行一次；遇到重名或约束错误请停止导入。MySQL 建表会隐式提交，测试重置时请另选新空库。

1. [01_schema.sql](01_schema.sql) 建立 10 张业务表。分页类 PageInfoHelper 不落库。
2. [02_seed.sql](02_seed.sql) 写入三座虚构车库、两条公告、两篇文章和八个功能入口。图标使用内嵌 SVG 数据 URI，名称与[小程序首页](../miniprogram/pages/parking/parking.js)的跳转分支一致。图标在不同微信基础库上的实际显示仍需验证。
3. [03_history.sql](03_history.sql) 导入三座演示车库各 720 个小时的合成空位记录。启动 Flask 和 Java 后，调用 `POST /admin/forecast/all-with-n?n=720` 一次生成预测。未执行预测时结果表为空。账号、管理员、反馈和车辆进出记录也保持为空，没有默认登录凭据、电话、车牌或真实定位。

## 数据约定

| 车库 ID | 地址关键词 | 总车位 | 演示余位 |
| --- | --- | ---: | ---: |
| 1 | 演示园区东门 | 120 | 36 |
| 2 | 演示园区西门 | 180 | 62 |
| 3 | 演示园区南门 | 240 | 115 |

- `parking_lot.left_num` 是固定展示值。历史采样和预测写入不会自动修改它。
- 历史记录写入 `parking(time, capacity, parking_lot_id)`，ID 自增。`time` 为本地 DATETIME，格式为 `yyyy-MM-dd HH:mm:ss`。若走 Java 的 `POST /admin/parking/insertData`，上传带表头的两列 CSV，字段顺序为时间、容量，日期改用 `yyyy/MM/dd HH:mm`，另传 `parkingLotId`。
- 预测结果写入 `parking_prediction(ds, yhat, yhat_lower, yhat_upper, probability, parking_lot_id)`，ID 自增。`ds` 也使用本地 DATETIME。Java 按区间相对位置计算 `probability`，不能据此推断真实停车成功率。上下界相等时位置为 NULL。新版表对 `(parking_lot_id, ds)` 强制唯一。重跑更新同一行。旧版普通索引无法防重，已有演示库请按上方说明升级。
- 两张时序表分别按车库和时间建复合索引，历史表另建全局时间索引。`location` 按地址包含关系匹配，输入“演示园区”可匹配三座车库。地址查询使用前后通配符，普通前缀索引无法直接定位子串。

## 检查查询

```sql
SELECT id, address, total, left_num FROM parking_lot ORDER BY id;
SELECT COUNT(*) AS icons FROM t_feature_icon;
SELECT parking_lot_id, COUNT(*) AS samples, MIN(time), MAX(time)
FROM parking GROUP BY parking_lot_id;
SELECT parking_lot_id, COUNT(*) AS predictions, MIN(ds), MAX(ds)
FROM parking_prediction GROUP BY parking_lot_id;
```

可用 `GET /parking/details/1` 查车库、`GET /featureicon` 查入口、`GET /announcements` 查公告。预测数据导入后，使用 `GET /forecast/result/1` 查东库。小程序列表请求 `GET /forecast/resultAndSort`，传入 `location=演示园区`、预测范围内的 `arrivalTime`、`sortType=3`、`page=1`、`pageSize=10`。时间窗口包括指定时刻前后各 30 分钟。

已静态比对 10 个实体的所有持久化字段与八个入口名称。在 H2 2.1.214 的 MySQL 兼容模式中，使用独立内存库执行建表和样例写入，临时将 `START TRANSACTION` 换为 `SET AUTOCOMMIT FALSE`，另测了单条采样、预测入库和按车库关联查询。新库的初始化、预测写入、重复批次和前端查询已在原生 MySQL 8.4.13 复核，旧库升级脚本仍限 H2 测试。
