package ru.lakeevda.commcalcapp.domain.model;

/**
 * Доменная модель лицевого счёта.
 * Представляет квартиру (ИПУ) или общедомовой счётчик без привязки к инфраструктуре БД.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public enum AccountType {

    /** Общедомовой счётчик для расчёта общего потребления. */
    BUILDING(0),

    /** Квартира с индивидуальным прибором учёта (ИПУ). */
    APARTMENT(1);

    private final int code;

    /** Создаёт тип лицевого счёта с заданным кодом для хранения в БД. */
    AccountType(int code) {
        this.code = code;
    }

    /**
     * Возвращает код типа лицевого счёта для хранения в таблице "Лицевые Счета".
     *
     * @return числовой код типа (0 — дом, 1 — квартира)
     */
    public int getCode() {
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
