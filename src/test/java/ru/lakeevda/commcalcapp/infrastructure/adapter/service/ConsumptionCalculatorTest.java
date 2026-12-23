package ru.lakeevda.commcalcapp.infrastructure.adapter.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.lakeevda.commcalcapp.application.port.in.service.ConsumptionCalculator;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConsumptionCalculatorTest {

    @Autowired
    private ConsumptionCalculator consumptionCalculator;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String findAccountNumberByAddress(String address) {
        return jdbcTemplate.queryForObject(
                "SELECT \"Номер Лицевого\" FROM testrsch.\"Лицевые Счета\" WHERE \"Адрес\" = ?",
                String.class,
                address
        );
    }

    @Test
    @DisplayName("Расчёт стоимости индивидуального потребления (Sлиц)")
    void calculatePrivateConsumptionSlice() {
        // UUID квартир генерируются случайно при инициализации БД
        String accountNumber = findAccountNumberByAddress("ул. Ленина, 1, кв. 1");
        LocalDateTime start = LocalDateTime.parse("2026-10-01T00:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-10-31T23:59:59");

        BigDecimal result = consumptionCalculator.calculateSlice(accountNumber, start, end);

        assertNotNull(result);
        assertTrue(result.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Сумма стоимости потребления всех квартир дома")
    void sumPrivateConsumptionInBuilding() {
        String buildingNumber = findAccountNumberByAddress("ул. Ленина, 1");
        LocalDateTime start = LocalDateTime.parse("2026-10-01T00:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-10-31T23:59:59");

        BigDecimal result = consumptionCalculator.calculateSumSlice(buildingNumber, start, end);

        assertNotNull(result);
        assertTrue(result.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Расчёт стоимости общедомового потребления")
    void calculateCommonConsumption() {
        String buildingNumber = findAccountNumberByAddress("ул. Ленина, 1");
        LocalDateTime start = LocalDateTime.parse("2026-10-01T00:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-10-31T23:59:59");

        BigDecimal result = consumptionCalculator.calculateCommon(buildingNumber, start, end);

        assertNotNull(result);
        assertTrue(result.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Ошибка: лицевой счёт не найден")
    void calculateWithMissingAccount() {
        LocalDateTime start = LocalDateTime.parse("2026-10-01T00:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-10-31T23:59:59");

        assertThrows(Exception.class,
                () -> consumptionCalculator.calculateSlice("non-existent-uuid-123", start, end));
        assertThrows(Exception.class,
                () -> consumptionCalculator.calculateSumSlice("non-existent-uuid-123", start, end));
        assertThrows(Exception.class,
                () -> consumptionCalculator.calculateCommon("non-existent-uuid-123", start, end));
    }
}
