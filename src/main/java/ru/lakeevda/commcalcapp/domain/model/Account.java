package ru.lakeevda.commcalcapp.domain.model;

/**
 * Доменная модель лицевого счёта.
 * Содержит UUID лицевого, адрес и тип счёта (квартира/дом) без привязки к реализации БД.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public class Account {

    private final AccountNumber number;
    private final AccountAddress address;
    private final AccountType type;

    private Account(AccountNumber number, AccountAddress address, AccountType type) {
        this.number = number;
        this.address = address;
        this.type = type;
    }

    public static Account create(AccountNumber number, AccountAddress address, AccountType type) {
        if (number == null || address == null || type == null) {
            throw new IllegalArgumentException("Номер Лицевого, адресс и тип Лицевого не могут быть null");
        }
        return new Account(number, address, type);
    }

    /**
     * Проверяет, является ли лицевой счёт квартирой с ИПУ.
     *
     * @return true если тип лицевого — квартира (APARTMENT), false если дом (BUILDING)
     */
    public boolean isApartment() {
        return type == AccountType.APARTMENT;
    }

    public AccountNumber getNumber() {
        return this.number;
    }

    public AccountAddress getAddress() {
        return this.address;
    }

    public AccountType getType() {
        return this.type;
    }
}
