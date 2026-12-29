package com.example.parking.service.Impl;

import com.example.parking.pojo.entity.Parking;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ForecastCodecTest {
    private final LocalDateTime last = LocalDateTime.of(2024, 6, 30, 23, 0);

    private byte[] tsv(String first) {
        StringBuilder text = new StringBuilder("ds\tyhat\tyhat_lower\tyhat_upper\n");
        for (int i = 1; i <= 720; i++) {
            text.append(last.plusHours(i).toString().replace('T', ' ')).append(":00\t")
                    .append(i == 1 ? first : "2\t1\t3").append('\n');
        }
        return text.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void zeroWidthIsUnknownAndOutOfRangeRemainsVisible() {
        var rows = ForecastServiceImpl.parseResponse(tsv("-1\t0\t0"), 7L, last);
        assertNull(rows.get(0).getProbability());
        assertEquals(-1d, rows.get(0).getYhat());
        assertEquals(0.5d, rows.get(1).getProbability());
        assertEquals(7L, rows.get(1).getParkingLotId());
    }

    @Test
    void rejectNonFiniteReversedOrBrokenSeries() {
        for (String bad : List.of("NaN\t0\t1", "2\t-Infinity\t1", "2\t1\tInfinity",
                "1\t2\t0", "0\t-1e308\t1e308", "1\t0", "1\t0\t1\t2", "1e100\t0\t1")) {
            assertThrows(IllegalArgumentException.class,
                    () -> ForecastServiceImpl.parseResponse(tsv(bad), 1L, last));
        }
        assertThrows(IllegalArgumentException.class,
                () -> ForecastServiceImpl.parseResponse(tsv("1\t0\t1"), 1L, last.plusHours(1)));
        assertThrows(IllegalArgumentException.class,
                () -> ForecastServiceImpl.parseResponse(new byte[0], 1L, last));
    }

    @Test
    void requestBytesBelongToOneLotOnly() {
        var a = ForecastServiceImpl.history(List.of(new Parking(1L, 1L, new Date(), 27)));
        var b = ForecastServiceImpl.history(List.of(new Parking(2L, 2L, new Date(), 53)));
        assertTrue(new String(a.getByteArray(), StandardCharsets.UTF_8).endsWith(",27\n"));
        assertTrue(new String(b.getByteArray(), StandardCharsets.UTF_8).endsWith(",53\n"));
    }
}
