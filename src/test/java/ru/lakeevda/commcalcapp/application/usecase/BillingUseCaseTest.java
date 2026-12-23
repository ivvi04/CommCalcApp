package ru.lakeevda.commcalcapp.application.usecase;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import ru.lakeevda.commcalcapp.application.dto.request.ApartmentRequest;
import ru.lakeevda.commcalcapp.application.dto.response.BillingResponse;
import ru.lakeevda.commcalcapp.application.exception.AccountNotApartmentException;
import ru.lakeevda.commcalcapp.application.exception.AccountNotFoundException;
import ru.lakeevda.commcalcapp.application.exception.BuildingNotFoundException;
import ru.lakeevda.commcalcapp.application.exception.InvalidPeriodException;
import ru.lakeevda.commcalcapp.application.port.in.usecase.BillingUseCase;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BillingUseCaseTest {

    @Autowired
    private BillingUseCase billingUseCase;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("Успешный расчёт начислений за один месяц")
    void calculateSuccessOneMonth() {
        String accountNumber = findAccountNumberByAddress("ул. Ленина, 1, кв. 1");

        ApartmentRequest request = new ApartmentRequest(
                accountNumber,
                "2026-10",
                "2026-10"
        );

        BillingResponse response = billingUseCase.calculate(request);

        assertEquals(accountNumber, response.accountNumber());
        assertEquals("ул. Ленина, 1, кв. 1", response.address());
        assertNotNull(response.totalAmount());
        assertEquals(2, response.totalAmount().scale());
        assertTrue(response.totalAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Границы периода: показание на 1-е число следующего месяца не включается (строго <)")
    void calculateExcludesReadingAtNextMonthBoundary() {
        String accountNumber = findAccountNumberByAddress("ул. Ленина, 1, кв. 1");
        Integer accountId = jdbcTemplate.queryForObject(
                "SELECT \"Ид Лицевого\" FROM testrsch.\"Лицевые Счета\" WHERE \"Адрес\" = ?",
                Integer.class,
                "ул. Ленина, 1, кв. 1"
        );

        BillingResponse octoberBefore = billingUseCase.calculate(
                new ApartmentRequest(accountNumber, "2026-10", "2026-10"));

        // Показание ровно на границе 2026-11-01 00:00:00 не должно попасть в октябрь
        jdbcTemplate.update(
                "INSERT INTO testrsch.\"Показания\" (\"Ид Лицевого\", \"Дата\", \"Показания\") "
                        + "VALUES (?, ?::timestamp, ?)",
                accountId,
                "2026-11-01 00:00:00",
                new BigDecimal("1100")
        );
        try {
            BillingResponse octoberAfter = billingUseCase.calculate(
                    new ApartmentRequest(accountNumber, "2026-10", "2026-10"));
            assertEquals(0, octoberBefore.totalAmount().compareTo(octoberAfter.totalAmount()),
                    "Показание ровно на эксклюзивной границе конца периода не должно влиять на расчёт");

            // Для периода, включающего ноябрь, это же показание уже учитывается
            BillingResponse octoberNovember = billingUseCase.calculate(
                    new ApartmentRequest(accountNumber, "2026-10", "2026-11"));
            assertTrue(octoberNovember.totalAmount().compareTo(octoberBefore.totalAmount()) > 0);
        } finally {
            jdbcTemplate.update(
                    "DELETE FROM testrsch.\"Показания\" WHERE \"Ид Лицевого\" = ? AND \"Дата\" = ?::timestamp",
                    accountId,
                    "2026-11-01 00:00:00"
            );
        }
    }

    @Test
    @DisplayName("Ошибка: лицевой счёт не найден")
    void calculateNotFound() {
        ApartmentRequest request = new ApartmentRequest(
                "invalid-uuid-not-exist",
                "2026-10",
                "2026-11"
        );

        AccountNotFoundException exception = assertThrows(AccountNotFoundException.class,
                () -> billingUseCase.calculate(request));

        assertNotNull(exception);
    }

    @Test
    @DisplayName("Ошибка: передан UUID дома вместо квартиры")
    void calculateNotApartment() {
        String buildingNumber = findAccountNumberByAddress("ул. Ленина, 1");
        ApartmentRequest request = new ApartmentRequest(
                buildingNumber,
                "2026-10",
                "2026-11"
        );

        AccountNotApartmentException exception = assertThrows(AccountNotApartmentException.class,
                () -> billingUseCase.calculate(request));

        assertNotNull(exception);
    }

    @Test
    @DisplayName("Ошибка: UUID дома не найден для квартиры")
    void calculateBuildingNotFound() {
        String orphanApartmentNumber = UUID.randomUUID().toString();
        jdbcTemplate.update(
                "INSERT INTO testrsch.\"Лицевые Счета\" "
                        + "(\"Номер Лицевого\", \"Адрес\", \"Тип Лицевого\", \"Ид Лицевого Дома\", \"Ид Тарифа\") "
                        + "VALUES (?, ?, 1, NULL, 0)",
                orphanApartmentNumber,
                "ул. Тестовая, кв. 1"
        );
        try {
            ApartmentRequest request = new ApartmentRequest(
                    orphanApartmentNumber,
                    "2026-10",
                    "2026-11"
            );

            BuildingNotFoundException exception = assertThrows(BuildingNotFoundException.class,
                    () -> billingUseCase.calculate(request));

            assertNotNull(exception);
        } finally {
            jdbcTemplate.update(
                    "DELETE FROM testrsch.\"Лицевые Счета\" WHERE \"Номер Лицевого\" = ?",
                    orphanApartmentNumber
            );
        }
    }

    @Test
    @DisplayName("Ошибка: начало периода позже конца")
    void calculateInvalidPeriodOrder() {
        ApartmentRequest request = new ApartmentRequest(
                "invalid-uuid-not-exist",
                "2026-11",
                "2026-10"
        );

        assertThrows(InvalidPeriodException.class, () -> billingUseCase.calculate(request));
    }

    @Test
    @DisplayName("Ошибка: неверный формат периода")
    void calculateInvalidPeriodFormat() {
        ApartmentRequest request = new ApartmentRequest(
                "invalid-uuid-not-exist",
                "2026/10",
                "2026-11"
        );

        assertThrows(InvalidPeriodException.class, () -> billingUseCase.calculate(request));
    }

    private String findAccountNumberByAddress(String address) {
        return jdbcTemplate.queryForObject(
                "SELECT \"Номер Лицевого\" FROM testrsch.\"Лицевые Счета\" WHERE \"Адрес\" = ?",
                String.class,
                address
        );
    }
}
