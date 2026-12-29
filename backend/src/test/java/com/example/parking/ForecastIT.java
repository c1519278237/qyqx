package com.example.parking;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.support.EncodedResource;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;
import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.*;

/** Explicit integration check. Requires the local forecast service, never a live database. */
class ForecastIT {
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private String base;

    private JsonNode request(String path, boolean post) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create(base + path)).timeout(Duration.ofMinutes(3));
        if (post) builder.POST(HttpRequest.BodyPublishers.noBody());
        var response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        System.out.println((post ? "POST " : "GET ") + path + " HTTP " + response.statusCode()
                + " " + response.body().substring(0, Math.min(response.body().length(), 180)));
        assertEquals(200, response.statusCode());
        var envelope = json.readTree(response.body());
        assertEquals(1, envelope.path("code").asInt(), response.body());
        return envelope.path("data");
    }

    @Test
    void predictAndFilter(@TempDir Path tmp) throws Exception {
        String url = "jdbc:h2:mem:demo" + UUID.randomUUID().toString().replace("-", "")
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=USER,TIME";
        try (var context = SpringApplication.run(ParkingApplication.class,
                "--spring.profiles.active=h2demo", "--server.address=127.0.0.1", "--server.port=0",
                "--spring.datasource.url=" + url, "--spring.datasource.username=sa",
                "--spring.datasource.password=", "--spring.datasource.driver-class-name=org.h2.Driver",
                "--spring.datasource.type=com.zaxxer.hikari.HikariDataSource",
                "--spring.datasource.hikari.jdbc-url=" + url,
                "--parking.csv-directory=" + tmp, "--api.url=http://127.0.0.1:5000/forecast")) {
            base = "http://127.0.0.1:" + context.getEnvironment().getRequiredProperty("local.server.port");
            DataSource source = context.getBean(DataSource.class);
            try (var connection = source.getConnection()) {
                assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:demo"));
                for (String file : new String[]{"01_schema.sql", "02_seed.sql", "03_history.sql"}) {
                    String sql = Files.readString(Path.of("../database", file))
                            .replace("START TRANSACTION;", "SET AUTOCOMMIT FALSE;");
                    var script = new ByteArrayResource(sql.getBytes(StandardCharsets.UTF_8));
                    ScriptUtils.executeSqlScript(connection, new EncodedResource(script, StandardCharsets.UTF_8));
                }
            }
            var db = new JdbcTemplate(source);
            assertEquals(2160, db.queryForObject("SELECT COUNT(*) FROM parking", Integer.class));
            assertEquals(0, db.queryForObject("SELECT COUNT(*) FROM parking_prediction", Integer.class));
            assertEquals(120, request("/parking/details/1", false).path("total").asInt());
            request("/admin/forecast/all-with-n?n=720", true);
            for (int id = 1; id <= 3; id++) {
                String range = " WHERE parking_lot_id = ?";
                assertEquals(720, db.queryForObject("SELECT COUNT(*) FROM parking" + range, Integer.class, id));
                assertEquals(720, db.queryForObject("SELECT COUNT(DISTINCT ds) FROM parking_prediction" + range, Integer.class, id));
            }
            System.out.println("H2 predictions " + db.queryForList(
                    "SELECT parking_lot_id, COUNT(*) AS rows_written, MIN(ds) AS first_ds, MAX(ds) AS last_ds "
                    + "FROM parking_prediction GROUP BY parking_lot_id ORDER BY parking_lot_id"));
            String query = "/forecast/resultAndSort?page=1&pageSize=10&sortType=3"
                    + "&arrivalTime=2024-07-01%2009:00:00&location=";
            var list = request(query + URLEncoder.encode("演示园区", StandardCharsets.UTF_8), false).path("list");
            assertEquals(3, list.size());
            double previous = Double.POSITIVE_INFINITY;
            for (var item : list) {
                assertTrue(item.path("ds").asText().startsWith("2024-07-01 09:00:00"));
                double probability = item.path("probability").asDouble(Double.NaN);
                assertTrue(Double.isFinite(probability) && probability <= previous);
                previous = probability;
            }
            var east = request(query + URLEncoder.encode("东门", StandardCharsets.UTF_8), false).path("list");
            assertEquals(1, east.size());
            assertEquals(1, east.get(0).path("parkingLot").path("id").asInt());
            Files.writeString(Path.of("target", "forecast-filter.json"), json.writerWithDefaultPrettyPrinter().writeValueAsString(list));
        }
    }
}
