package ru.lakeevda.commcalcapp.infrastructure.adapter.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.lakeevda.commcalcapp.domain.model.Account;
import ru.lakeevda.commcalcapp.domain.model.AccountType;
import ru.lakeevda.commcalcapp.application.port.out.repository.AccountRepository;
import ru.lakeevda.commcalcapp.infrastructure.persistence.mapper.AccountMapper;
import ru.lakeevda.commcalcapp.infrastructure.persistence.repository.AccountJpaRepository;

import java.util.Optional;

/**
 * Инфраструктурный адаптер доменного порта AccountRepository.
 * Реализует операции поиска и подсчёта лицевых счётов.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
@Component
@RequiredArgsConstructor
public class AccountRepositoryImpl implements AccountRepository {

    private final AccountJpaRepository jpaRepository;

    /**
     * Ищет лицевой счёт по UUID ("Номер Лицевого") в базе данных.
     *
     * @param accountNumber UUID лицевого счёта для поиска
     * @return опциональное значение сущности Account или пустое, если не найдено
     */
    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return jpaRepository.findByAccountNumber(accountNumber)
                .map(AccountMapper::toDomain);
    }

    /**
     * Ищет общедомовой счётчик (дом) по UUID квартиры ("Номер Лицевого") через JOIN на поле "Ид Лицевого Дома".
     *
     * @param apartmentAccountNumber UUID квартиры для поиска
     * @return опциональное значение сущности Account (дома) или пустое, если дом не найден
     */
    @Override
    public Optional<Account> findBuildingByApartmentAccountNumber(String apartmentAccountNumber) {
        return jpaRepository.findBuildingByApartmentAccountNumber(apartmentAccountNumber)
                .map(AccountMapper::toDomain);
    }

    /**
     * Считает количество квартир (Тип Лицевого = 1) в доме по UUID дома.
     *
     * @param buildingAccountNumber UUID дома для подсчёта квартир
     * @return число квартир с типом APARTMENT, связанных с указанным домом
     */
    @Override
    public long countApartmentsInBuilding(String buildingAccountNumber) {
        return jpaRepository.countByBuildingAccountNumberAndType(
                buildingAccountNumber, AccountType.APARTMENT.getCode());
    }
}
