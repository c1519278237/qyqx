package com.example.parking;

import java.io.PrintStream;
import java.sql.*;
import java.util.*;

/** Standalone JDBC utility. No Spring context, no bootstrap scripts and no DML. */
public final class PredictionUpgrade {
    private static final String TABLE = "parking_prediction";
    private static final String KEY = "uq_prediction_lot_ds";

    public static void main(String[] args) throws SQLException {
        if (args.length != 2 || !Set.of("--check", "--apply").contains(args[0]) || args[1].isBlank()) {
            throw new IllegalArgumentException("Usage: PredictionUpgrade.java --check|--apply database_name");
        }
        String url = env("PARKING_DB_URL");
        if (!url.startsWith("jdbc:mysql://")) throw new IllegalArgumentException("Expected MySQL JDBC URL");
        try (Connection db = DriverManager.getConnection(url, env("PARKING_DB_USER"), env("PARKING_DB_PASSWORD"))) {
            run(db, args[1], args[0].equals("--apply"), System.out);
        }
    }

    private static String env(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Missing " + name);
        return value;
    }

    static void run(Connection db, String expected, boolean apply, PrintStream out) throws SQLException {
        if (!db.getAutoCommit()) throw new SQLException("Use a dedicated autocommit connection");
        try (Statement sql = db.createStatement()) {
            try (ResultSet rs = sql.executeQuery("SELECT DATABASE()")) {
                if (!rs.next() || !expected.equals(rs.getString(1))) throw new SQLException("Unexpected database");
            }
            out.println("Database " + expected);
            int conflicts = 0;
            try (ResultSet rows = sql.executeQuery("SELECT parking_lot_id, ds, COUNT(*) AS copies FROM "
                    + TABLE + " GROUP BY parking_lot_id, ds HAVING COUNT(*) > 1 ORDER BY parking_lot_id, ds")) {
                while (rows.next()) {
                    out.printf("Duplicate lot=%s ds=%s rows=%d%n", rows.getString(1), rows.getString(2), rows.getLong(3));
                    conflicts++;
                }
            }
            if (conflicts > 0) throw new SQLException("Duplicate groups: " + conflicts + ". No changes made.");

            DatabaseMetaData meta = db.getMetaData();
            boolean nullable;
            try (ResultSet rs = sql.executeQuery("SELECT probability FROM parking_prediction WHERE 1=0")) {
                ResultSetMetaData fields = rs.getMetaData();
                if (fields.getColumnType(1) != Types.DOUBLE) throw new SQLException("Expected DOUBLE probability");
                nullable = fields.isNullable(1) == ResultSetMetaData.columnNullable;
            }

            Map<String, Map<Integer,String>> unique = new HashMap<>();
            boolean reserved = false;
            try (ResultSet rs = meta.getIndexInfo(db.getCatalog(), null, TABLE, false, false)) {
                while (rs.next()) {
                    String name = rs.getString("INDEX_NAME");
                    if (name == null) continue;
                    if (KEY.equalsIgnoreCase(name)) reserved = true;
                    if (!rs.getBoolean("NON_UNIQUE")) {
                        unique.computeIfAbsent(name, key -> new TreeMap<>())
                                .put(rs.getInt("ORDINAL_POSITION"), rs.getString("COLUMN_NAME"));
                    }
                }
            }
            boolean indexed = unique.values().stream().anyMatch(cols -> cols.size() == 2
                    && "parking_lot_id".equalsIgnoreCase(cols.get(1)) && "ds".equalsIgnoreCase(cols.get(2)));
            if (!indexed && reserved) throw new SQLException("Unexpected existing index " + KEY);
            out.printf("Unique key present=%b, probability nullable=%b%n", indexed, nullable);
            if (!apply) return;
            // Build the constraint first. A late duplicate makes this DDL fail, never discarding rows.
            if (!indexed) sql.executeUpdate("CREATE UNIQUE INDEX " + KEY + " ON parking_prediction(parking_lot_id, ds)");
            if (!nullable) sql.executeUpdate("ALTER TABLE parking_prediction MODIFY COLUMN probability DOUBLE NULL");
            out.println(indexed && nullable ? "Already current" : "Upgrade complete");
        }
    }
}
