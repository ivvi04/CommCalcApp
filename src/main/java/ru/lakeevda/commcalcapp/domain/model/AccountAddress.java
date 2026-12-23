package ru.lakeevda.commcalcapp.domain.model;

/**
 * "Адрес" - адрес квартиры или общедомового счётчика.
 *
 * @author lakeev-da
 * @since 2026-12-23
 */
public final class AccountAddress {
    private final String value;

    private AccountAddress(String value) {
        this.value = value;
    }

    public static AccountAddress of(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Адрес не может быть null");
        }
        return new AccountAddress(value);
    }

    public String getValue() {
        return this.value;
    }
}
