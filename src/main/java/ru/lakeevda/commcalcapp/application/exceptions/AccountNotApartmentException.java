package ru.lakeevda.commcalcapp.application.exceptions;

/**
 * Исключение, возникающее при попытке использовать UUID дома вместо UUID квартиры с ИПУ.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public class AccountNotApartmentException extends RuntimeException {
    public AccountNotApartmentException(String accountNumber) {
        super("Лицевой счёт не является квартирой: " + accountNumber);
    }
}
