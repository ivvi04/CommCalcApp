package ru.lakeevda.commcalcapp.application.usecase;

import lombok.extern.slf4j.Slf4j;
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
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
@Slf4j
public class BillingUseCaseImpl implements BillingUseCase {

    /** Масштаб денежной суммы - 2 знака после запятой для копеек. */
    private static final int MONEY_SCALE = 2;

    /** Масштаб промежуточного деления - 10 знаков для сохранения точности до финального округления. */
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
        log.debug("Начало расчёта начислений: лицевой счёт={}, период={}..{}",
                request.accountNumber(), request.startPeriod(), request.endPeriod());

        LocalDateTime start = parsePeriodStart(request.startPeriod());
        LocalDateTime end = parsePeriodEnd(request.endPeriod());
        if (!start.isBefore(end)) {
            log.warn("Некорректный период: начало={}, конец={}", start, end);
            throw new InvalidPeriodException("Начало периода должно быть раньше конца периода");
        }

        Account apartment = accountRepository.findByAccountNumber(request.accountNumber())
                .orElseThrow(() -> {
                    log.warn("Лицевой счёт не найден: {}", request.accountNumber());
                    return new AccountNotFoundException(request.accountNumber());
                });
        if (!apartment.isApartment()) {
            log.warn("Лицевой счёт не является квартирой: {}", apartment.getNumber().getValue());
            throw new AccountNotApartmentException(apartment.getNumber().getValue());
        }
        log.debug("Найдена квартира: лицевой счёт={}, адрес={}",
                apartment.getNumber().getValue(), apartment.getAddress().getValue());

        // UUID общедомового счётчика получаем по UUID квартиры.
        String buildingAccountNumber = accountRepository
                .findBuildingByApartmentAccountNumber(apartment.getNumber().getValue())
                .map(account -> account.getNumber().getValue())
                .orElseThrow(() -> {
                    log.warn("Дом не найден для квартиры: {}", apartment.getNumber().getValue());
                    return new BuildingNotFoundException(apartment.getNumber().getValue());
                });
        log.debug("Найден дом: квартира={}, дом={}", apartment.getNumber().getValue(), buildingAccountNumber);

        // 1. Слиц - стоимость потребления квартиры за период.
        BigDecimal slice = consumptionCalculator.calculateCost(
                apartment.getNumber().getValue(), start, end);

        // 2. Смкд - сумма стоимостей всех квартир дома за период.
        BigDecimal sumSlice = consumptionCalculator.calculateSumSlice(
                buildingAccountNumber, start, end);

        // 3. Собщ - стоимость общедомового потребления за период.
        BigDecimal common = consumptionCalculator.calculateCost(
                buildingAccountNumber, start, end);

        // 4. РСобщ = Собщ - Смкд; РСкв = РСобщ / N (поровну между квартирами).
        long apartmentsCount = accountRepository.countApartmentsInBuilding(buildingAccountNumber);
        if (apartmentsCount <= 0) {
            log.warn("В доме нет квартир: дом={}", buildingAccountNumber);
            throw new BuildingNotFoundException(buildingAccountNumber);
        }
        BigDecimal commonDiff = common.subtract(sumSlice);
        BigDecimal perApartment = commonDiff.divide(
                BigDecimal.valueOf(apartmentsCount), DIVISION_SCALE, RoundingMode.HALF_UP);

        // 5. Итог = Слиц + РСкв.
        BigDecimal total = slice.add(perApartment).setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        log.debug("Промежуточные значения расчёта: квартира={}, дом={}, Слиц={}, Смкд={}, Собщ={}, "
                        + "РСобщ={}, квартир={}, РСкв={}, итог={}",
                apartment.getNumber().getValue(), buildingAccountNumber, slice, sumSlice, common,
                commonDiff, apartmentsCount, perApartment, total);
        log.info("Начисления рассчитаны: лицевой счёт={}, период={}..{}, итог={}",
                apartment.getNumber().getValue(), start, end, total);

        return new BillingResponse(apartment.getNumber().getValue(), apartment.getAddress().getValue(), total);
    }

    /**
     * Преобразует строку в формате "yyyy-MM" в LocalDateTime - первый день месяца, 00:00:00.
     *
     * @param yearMonth период в формате "yyyy-MM"
     * @return начало периода (первый день месяца)
     */
    public static LocalDateTime parsePeriodStart(String yearMonth) {
        try {
            return YearMonth.parse(yearMonth).atDay(1).atStartOfDay();
        } catch (Exception e) {
            log.warn("Некорректный формат начала периода: {}", yearMonth);
            throw new InvalidPeriodException("Некорректный формат начала периода: " + yearMonth);
        }
    }

    /**
     * Преобразует строку в формате "yyyy-MM" в LocalDateTime - последний день месяца не нужен:
     * возвращается 1-е число следующего месяца, 00:00:00 как эксклюзивная граница конца периода
     * (сравнение в SQL идёт строго "<").
     *
     * @param yearMonth период в формате "yyyy-MM"
     * @return начало месяца, следующего за периодом
     */
    public static LocalDateTime parsePeriodEnd(String yearMonth) {
        try {
            return YearMonth.parse(yearMonth).plusMonths(1).atDay(1).atStartOfDay();
        } catch (Exception e) {
            log.warn("Некорректный формат конца периода: {}", yearMonth);
            throw new InvalidPeriodException("Некорректный формат конца периода: " + yearMonth);
        }
    }
}
