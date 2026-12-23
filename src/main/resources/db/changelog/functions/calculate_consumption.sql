-- liquibase formatted sql

-- changeset lakeev-da:calculate_consumption runOnChange:true splitStatements:false
-- comment: Общий расчёт стоимости потребления по лицевому счёту за период (квартира или дом).
--          Читает показания на начало/конец периода и тариф, возвращает потребление × тариф.
--          Период полуинтервальный: [p_start_date, p_end_date), где p_end_date — 1-е число
--          месяца, следующего за периодом (эксклюзивная граница, сравнение строгое "<").
--          Используется функцией sum_private_consumption_in_building и Java-адаптером для Слиц/Собщ.
CREATE OR REPLACE FUNCTION testrsch.calculate_consumption(
    p_account_number TEXT,             -- Номер Лицевого (UUID) квартиры или дома
    p_start_date TIMESTAMP,            -- начало периода (включительно)
    p_end_date TIMESTAMP               -- начало месяца, следующего за периодом (эксклюзивно, строго "<")
) RETURNS NUMERIC(15, 4)
LANGUAGE plpgsql AS $$
DECLARE
    account_id    INTEGER;             -- Ид Лицевого
    start_reading NUMERIC(15, 4);
    end_reading   NUMERIC(15, 4);
    consumption   NUMERIC(15, 4);
    tariff_rate   NUMERIC(12, 2);
    charge        NUMERIC(15, 4);
BEGIN
    -- Найти внутренний id лицевого счёта по UUID
    SELECT ls."Ид Лицевого" INTO account_id
    FROM testrsch."Лицевые Счета" ls
    WHERE ls."Номер Лицевого" = p_account_number;

    IF account_id IS NULL THEN
        RAISE EXCEPTION 'Лицевой счёт не найден: %', p_account_number;
    END IF;

    -- Найти последнее показание на начало периода (включительно, "<=")
    SELECT "Показания" INTO start_reading
    FROM testrsch."Показания" p
    WHERE p."Ид Лицевого" = account_id
      AND p."Дата" <= p_start_date
    ORDER BY p."Дата" DESC
    LIMIT 1;

    -- Найти последнее показание до начала следующего месяца (строго "<")
    SELECT "Показания" INTO end_reading
    FROM testrsch."Показания" p
    WHERE p."Ид Лицевого" = account_id
      AND p."Дата" < p_end_date
    ORDER BY p."Дата" DESC
    LIMIT 1;

    -- Если нет начального показания (до начала периода) - ошибка
    IF start_reading IS NULL THEN
        RAISE EXCEPTION 'Отсутствуют начальные показания до или в дату %', p_start_date;
    END IF;

    -- Если нет конечного показания (за период) - ошибка
    IF end_reading IS NULL THEN
        RAISE EXCEPTION 'Отсутствуют конечные показания ранее %', p_end_date;
    END IF;

    -- Потребление = разница показаний
    consumption := end_reading - start_reading;

    -- Получить тариф из таблицы "Тарифы"
    SELECT t."Ставка" INTO tariff_rate
    FROM testrsch."Лицевые Счета" ls
    JOIN testrsch."Тарифы" t ON t."Ид Тарифа" = ls."Ид Тарифа"
    WHERE ls."Ид Лицевого" = account_id;

    -- Стоимость = потребление × тариф
    charge := consumption * tariff_rate;

    RETURN charge;
END;
$$;

COMMENT ON FUNCTION testrsch.calculate_consumption(TEXT, TIMESTAMP, TIMESTAMP) IS
'Расчёт стоимости потребления по лицевому счёту (квартира или дом) за период';
