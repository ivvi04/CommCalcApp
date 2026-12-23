package ru.lakeevda.commcalcapp.application.usecase;

import ru.lakeevda.commcalcapp.application.dto.request.ApartmentRequest;
import ru.lakeevda.commcalcapp.application.dto.response.BillingResponse;
import ru.lakeevda.commcalcapp.application.exception.AccountNotFoundException;
import ru.lakeevda.commcalcapp.application.exception.AccountNotApartmentException;
import ru.lakeevda.commcalcapp.application.exception.BuildingNotFoundException;
import ru.lakeevda.commcalcapp.application.exception.InvalidPeriodException;
import ru.lakeevda.commcalcapp.application.port.out.repository.AccountRepository;
import ru.lakeevda.commcalcapp.application.port.in.service.ConsumptionCalculator;
import ru.lakeevda.commcalcapp.application.port.in.usecase.BillingUseCase;
import ru.lakeevda.commcalcapp.domain.model.Account;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * Реализация сценария расчёта начислений по лицевому счёту за период.
 * Осуществляет оркестровку вызовов портов: Слиц, Смкд, Собщ и распределение общедомовых расходов.
 * Класс не зависит от Spring: бин регистрируется в инфраструктурном слое (UseCaseConfig).
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public class BillingUseCaseImpl implements BillingUseCase {

    /** Масштаб денежной суммы — 2 знака после запятой для копеек. */
    private static final int MONEY_SCALE = 2;

    /** Масштаб промежуточного деления — 10 знаков для сохранения точности до финального округления. */
    private static final int DIVISION_SCALE = 10;

    private final AccountRepository accountRepository;
    private final ConsumptionCalculator consumptionCalculator;

    /**
     * Создает экземпляр расчётного сервиса с заданными портами.
     *
     * @param accountRepository порт для работы с лицевыми счётами
     * @param consumptionCalculator порт для вызова расчётных функций БД
     */
    public BillingUseCaseImpl(AccountRepository accountRepository,
                              ConsumptionCalculator consumptionCalculator) {
        this.accountRepository = accountRepository;
        this.consumptionCalculator = consumptionCalculator;
    }

    /**
     * Рассчитывает сумму начислений по лицевому счёту за указанный период.
     *
     * @param request запрос с UUID квартиры и периодами начала/конца расчёта
     * @return результат расчёта: UUID, адрес и сумма начислений (Слиц + РСкв)
     */
    @Override
    public BillingResponse calculate(ApartmentRequest request) {
        LocalDateTime start = parsePeriodStart(request.startPeriod());
        LocalDateTime end = parsePeriodEnd(request.endPeriod());
        if (!start.isBefore(end)) {
            throw new InvalidPeriodException("Начало периода должно быть раньше конца периода");
        }

        Account apartment = accountRepository.findByAccountNumber(request.accountNumber())
                .orElseThrow(() -> new AccountNotFoundException(request.accountNumber()));
        if (!apartment.isApartment()) {
            throw new AccountNotApartmentException(apartment.getNumber().getValue());
        }

        // UUID общедомового счётчика получаем по UUID квартиры.
        String buildingAccountNumber = accountRepository
                .findBuildingByApartmentAccountNumber(apartment.getNumber().getValue())
                .map(account ->  account.getNumber().getValue())
                .orElseThrow(() -> new BuildingNotFoundException(apartment.getNumber().getValue()));

        // 1. Слиц — стоимость потребления квартиры за период.
        BigDecimal slice = consumptionCalculator.calculateSlice(
                apartment.getNumber().getValue(), start, end);

        // 2. Смкд — сумма стоимостей всех квартир дома за период.
        BigDecimal sumSlice = consumptionCalculator.calculateSumSlice(
                buildingAccountNumber, start, end);

        // 3. Собщ — стоимость общедомового потребления за период.
        BigDecimal common = consumptionCalculator.calculateCommon(
                buildingAccountNumber, start, end);

        // 4. РСобщ = Собщ - Смкд; РСкв = РСобщ / N (поровну между квартирами).
        long apartmentsCount = accountRepository.countApartmentsInBuilding(buildingAccountNumber);
        if (apartmentsCount <= 0) {
            throw new BuildingNotFoundException(buildingAccountNumber);
        }
        BigDecimal commonDiff = common.subtract(sumSlice);
        BigDecimal perApartment = commonDiff.divide(
                BigDecimal.valueOf(apartmentsCount), DIVISION_SCALE, RoundingMode.HALF_UP);

        // 5. Итог = Слиц + РСкв.
        BigDecimal total = slice.add(perApartment).setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        return new BillingResponse(apartment.getNumber().getValue(), apartment.getAddress().getValue(), total);
    }

    /**
     * Преобразует строку в формате "yyyy-MM" в LocalDateTime — первый день месяца, 00:00:00.
     *
     * @param yearMonth период в формате "yyyy-MM"
     * @return начало периода (первый день месяца)
     */
    public static LocalDateTime parsePeriodStart(String yearMonth) {
        try {
            return YearMonth.parse(yearMonth).atDay(1).atStartOfDay();
        } catch (Exception e) {
            throw new InvalidPeriodException("Некорректный формат начала периода: " + yearMonth);
        }
    }

    /**
     * Преобразует строку в формате "yyyy-MM" в LocalDateTime — последний день месяца, 23:59:59.
     *
     * @param yearMonth период в формате "yyyy-MM"
     * @return конец периода (последний день месяца)
     */
    public static LocalDateTime parsePeriodEnd(String yearMonth) {
        try {
            return YearMonth.parse(yearMonth).atEndOfMonth().atTime(23, 59, 59);
        } catch (Exception e) {
            throw new InvalidPeriodException("Некорректный формат конца периода: " + yearMonth);
        }
    }
}
