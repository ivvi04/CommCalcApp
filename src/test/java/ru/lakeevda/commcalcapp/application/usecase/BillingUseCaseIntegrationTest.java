package ru.lakeevda.commcalcapp.application.usecase;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;

import ru.lakeevda.commcalcapp.application.dto.request.ApartmentRequest;
import ru.lakeevda.commcalcapp.application.ports.usecase.BillingUseCase;
import ru.lakeevda.commcalcapp.application.dto.response.BillingResponse;
import ru.lakeevda.commcalcapp.application.exceptions.AccountNotFoundException;
import ru.lakeevda.commcalcapp.application.exceptions.BuildingNotFoundException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class BillingUseCaseIntegrationTest {

//    @Container
//    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
//            .withDatabaseName("testdb")
//            .withUsername("testuser")
//            .withPassword("testpass");

    @Autowired
    private BillingUseCase billingUseCase;

    @Test
    @DisplayName("Сценарий: успешный расчёт начислений за один месяц")
    void calculateSuccessOneMonth() {
        String accountNumber = "a9c8f5b2-4e3d-4c1a-b8f0-e2d7a3c6b1f5";

        ApartmentRequest request = new ApartmentRequest(
                accountNumber,
                "2026-10",
                "2026-11"
        );

        BillingResponse response = billingUseCase.calculate(request);

        assertEquals(accountNumber, response.accountNumber());
        assertNotNull(response.totalAmount());
        assertTrue(response.totalAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Сценарий: ошибка — лицевой счёт не найден")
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
    @DisplayName("Сценарий: ошибка — UUID дома не найден")
    void calculateBuildingNotFound() {
        ApartmentRequest request = new ApartmentRequest(
                "non-building-uuid",
                "2026-10",
                "2026-11"
        );

        BuildingNotFoundException exception = assertThrows(BuildingNotFoundException.class, 
                () -> billingUseCase.calculate(request));

        assertNotNull(exception);
    }
}
