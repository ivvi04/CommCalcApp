package ru.lakeevda.commcalcapp.application.exceptions;

/**
 * Исключение, возникающее при попытке найти лицевой счёт по UUID, который не существует в базе данных.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String accountNumber) {
        super("Лицевой счёт не найден: " + accountNumber);
    }
}
