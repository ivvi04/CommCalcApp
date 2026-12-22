package ru.lakeevda.commcalcapp.domain.model;

import lombok.Value;

/**
 * Доменная модель лицевого счёта.
 * Содержит UUID лицевого, адрес и тип счёта (квартира/дом) без привязки к реализации БД.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
@Value
public class Account {

    /** "Номер Лицевого" — уникальный идентификатор лицевого счёта (UUID). */
    String accountNumber;

    /** "Адрес" — адрес квартиры или общедомового счётчика. */
    String address;

    /** "Тип Лицевого" — дом (общедомовой счётчик) или квартира (ИПУ). */
    AccountType type;

    /**
     * Проверяет, является ли лицевой счёт квартирой с ИПУ.
     *
     * @return true если тип лицевого — квартира (APARTMENT), false если дом (BUILDING)
     */
    public boolean isApartment() {
        return type == AccountType.APARTMENT;
    }
}
