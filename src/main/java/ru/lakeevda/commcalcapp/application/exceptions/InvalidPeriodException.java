package ru.lakeevda.commcalcapp.application.exceptions;

/**
 * Исключение, возникающее при попытке рассчитать начисления за недопустимый период.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public class InvalidPeriodException extends RuntimeException {
    public InvalidPeriodException(String message) {
        super(message);
    }
}
