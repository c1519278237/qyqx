package com.example.parking;

import java.io.*;
import java.sql.*;
import java.util.UUID;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class PredictionUpgradeTest {
    private Connection db;
    private Statement sql;
    private String name;
    private final ByteArrayOutputStream log = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(log);

    @BeforeEach
    void init() throws SQLException {
        name = "demo" + UUID.randomUUID().toString().replace("-", "");
        db = DriverManager.getConnection("jdbc:h2:mem:" + name + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE");
        sql = db.createStatement();
        sql.executeUpdate("CREATE TABLE parking_prediction (id BIGINT PRIMARY KEY, parking_lot_id BIGINT NOT NULL,"
                + " ds DATETIME NOT NULL, probability DOUBLE NOT NULL, INDEX idx_prediction_lot_ds(parking_lot_id,ds))");
        sql.executeUpdate("INSERT INTO parking_prediction VALUES (7,1,'2024-07-01 09:00:00',0.5),"
                + "(8,2,'2024-07-01 09:00:00',0.6)");
    }

    @AfterEach
    void close() throws SQLException { db.close(); }

    private String snapshot() throws SQLException {
        StringBuilder rows = new StringBuilder();
        try (var rs = sql.executeQuery("SELECT * FROM parking_prediction ORDER BY id")) {
            while (rs.next()) for (int i = 1; i <= 4; i++) rows.append(rs.getString(i)).append('|');
        }
        return rows.toString();
    }

    @Test
    void checksDatabaseAndReportsAllDuplicatesBeforeDDL() throws SQLException {
        assertThrows(SQLException.class, () -> PredictionUpgrade.run(db, "wrong", true, out));
        PredictionUpgrade.run(db, name, false, out);
        sql.executeUpdate("INSERT INTO parking_prediction VALUES (9,1,'2024-07-01 09:00:00',0.2),"
                + "(10,2,'2024-07-01 09:00:00',0.3)");
        String before = snapshot();
        assertThrows(SQLException.class, () -> PredictionUpgrade.run(db, name, true, out));
        assertTrue(log.toString().contains("Duplicate lot=1"));
        assertTrue(log.toString().contains("Duplicate lot=2"));
        assertEquals(before, snapshot());
        assertThrows(SQLException.class, () -> sql.executeUpdate("UPDATE parking_prediction SET probability=NULL"));
    }

    @Test
    void migrationPreservesRowsAndCanBeRerun() throws SQLException {
        String before = snapshot();
        PredictionUpgrade.run(db, name, true, out);
        PredictionUpgrade.run(db, name, true, out);
        assertTrue(log.toString().contains("Already current"));
        assertEquals(before, snapshot());
        assertThrows(SQLException.class, () -> sql.executeUpdate(
                "INSERT INTO parking_prediction VALUES (9,1,'2024-07-01 09:00:00',0.1)"));
        assertEquals(1, sql.executeUpdate("UPDATE parking_prediction SET probability=NULL WHERE id=7"));
    }

    @Test
    void resumesAfterUniqueIndexStep() throws SQLException {
        sql.executeUpdate("CREATE UNIQUE INDEX uq_prediction_lot_ds ON parking_prediction(parking_lot_id,ds)");
        PredictionUpgrade.run(db, name, true, out);
        assertEquals(2, sql.executeUpdate("UPDATE parking_prediction SET probability=NULL"));
    }
}
