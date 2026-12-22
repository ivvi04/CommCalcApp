package ru.lakeevda.commcalcapp.application.exceptions;

/**
 * Исключение, возникающее при попытке найти общедомовой счётчик по UUID квартиры, для которого дом не найден.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public class BuildingNotFoundException extends RuntimeException {
    public BuildingNotFoundException(String accountNumber) {
        super("Дом не найден для лицевого счёта: " + accountNumber);
    }
}
