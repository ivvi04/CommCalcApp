package ru.lakeevda.commcalcapp.domain.model;

/**
 * "Номер Лицевого" — уникальный идентификатор лицевого счёта (UUID).
 *
 * @author lakeev-da
 * @since 2026-12-23
 */
public final class AccountNumber {
    private final String value;

    private AccountNumber(String value) {
        this.value = value;
    }

    public static AccountNumber of(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Номер Лицевого не может быть null");
        }
        return new AccountNumber(value);
    }

    public String getValue() {
        return this.value;
    }
}
