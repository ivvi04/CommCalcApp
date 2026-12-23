package ru.lakeevda.commcalcapp.domain.model;

/**
 * "Тип Лицевого"
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public enum AccountType {
    BUILDING(0, "Общедомовой счётчик для расчёта общего потребления"),
    APARTMENT(1, "Квартира с индивидуальным прибором учёта (ИПУ)");

    private final Integer code;
    private final String description;

    /** Создаёт тип лицевого счёта с заданным кодом для хранения в БД. */
    AccountType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * Возвращает код типа лицевого счёта для хранения в таблице "Лицевые Счета".
     *
     * @return числовой код типа (0 — дом, 1 — квартира)
     */
    public Integer getCode() {
        return code;
    }

    /**
     * Преобразует код типа из БД в доменный тип.
     *
     * @param code числовой код из базы данных
     * @return соответствующий доменный тип лицевого счёта
     */
    public static AccountType fromCode(Integer code) {
        if (code == null) {
            throw new IllegalArgumentException("Не указан Тип Лицевого");
        }
        for (AccountType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Неизвестный Тип Лицевого: " + code);
    }
}
