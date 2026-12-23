package ru.lakeevda.commcalcapp.application.port.out.repository;

import ru.lakeevda.commcalcapp.domain.model.Account;

import java.util.Optional;

/**
 * Доменный порт для работы с лицевыми счётами.
 * Интерфейс определяет операции поиска и подсчёта квартир без привязки к реализации БД.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public interface AccountRepository {

    /**
     * Ищет лицевой счёт по UUID ("Номер Лицевого").
     * Возвращает опциональное значение, так как счёт может отсутствовать в базе.
     */
    Optional<Account> findByAccountNumber(String accountNumber);

    /**
     * Находит общедомовой счётчик (дом) по UUID квартиры ("Номер Лицевого").
     * Используется для навигации от ИПУ к общедомовому счётчику.
     */
    Optional<Account> findBuildingByApartmentAccountNumber(String apartmentAccountNumber);

    /**
     * Считает количество квартир (Тип Лицевого = 1) в доме по UUID дома.
     * Необходимо для равного распределения общедомовых начислений между квартирами.
     */
    long countApartmentsInBuilding(String buildingAccountNumber);
}
