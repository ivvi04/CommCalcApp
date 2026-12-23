package ru.lakeevda.commcalcapp.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.lakeevda.commcalcapp.application.port.out.repository.AccountRepository;
import ru.lakeevda.commcalcapp.application.port.in.service.ConsumptionCalculator;
import ru.lakeevda.commcalcapp.application.port.in.usecase.BillingUseCase;
import ru.lakeevda.commcalcapp.application.usecase.BillingUseCaseImpl;

/**
 * Конфигурация application-бинов.
 * Регистрирует use-case без зависимостей от Spring в самом application-слое - через этот бин зависимость инжектится в UseCaseConfig.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
@Configuration
public class UseCaseConfig {

    /**
     * Создаёт бин сценарного сервиса BillingUseCaseImpl, передавая ему порты.
     *
     * @param accountRepository порт для работы с лицевыми счётами
     * @param consumptionCalculator порт для вызова расчётных функций БД
     * @return экземпляр BillingUseCaseImpl
     */
    @Bean
    public BillingUseCase billingUseCase(AccountRepository accountRepository,
                                         ConsumptionCalculator consumptionCalculator) {
        return new BillingUseCaseImpl(accountRepository, consumptionCalculator);
    }
}
