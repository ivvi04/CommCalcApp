-- liquibase formatted sql

-- changeset lakeev-da:calculate_private_consumption runOnChange:true splitStatements:false
-- comment: Расчет потребления квартиры (СЛИЦ). СЛИЦ = (Показание_конца - Показание_начала) × Тариф.
--          start_reading — последнее показание до/в начало периода; end_reading — первое после конца периода (или последнее до конца с fallback)
CREATE OR REPLACE FUNCTION testrsch.calculate_private_consumption(
    p_account_number TEXT,             -- Номер Лицевого (UUID) квартиры
    p_start_date TIMESTAMP,            -- начало периода
    p_end_date TIMESTAMP               -- конец периода
) RETURNS NUMERIC(15, 4)
LANGUAGE plpgsql AS $$
DECLARE
    account_id    INTEGER;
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

    -- Найти последнее показание до или в дату начала периода (на начало расчётного периода)
    SELECT "Показания" INTO start_reading
    FROM testrsch."Показания" p
    WHERE p."Ид Лицевого" = account_id
      AND p."Дата" <= p_start_date
    ORDER BY p."Дата" DESC
    LIMIT 1;

    -- Найти первое показание после или в дату конца периода (конец текущего показания)
    SELECT "Показания" INTO end_reading
    FROM testrsch."Показания" p
    WHERE p."Ид Лицевого" = account_id
      AND p."Дата" >= p_end_date
    ORDER BY p."Дата" ASC
    LIMIT 1;

    -- Если нет начального показания (до начала периода) — ошибка
    IF start_reading IS NULL THEN
        RAISE EXCEPTION 'Отсутствуют начальные показания до или в дату %', p_start_date;
    END IF;

    -- Если нет конечного показания (после конца периода), используем последнее доступное до конца периода
    IF end_reading IS NULL THEN
        SELECT "Показания" INTO end_reading
        FROM testrsch."Показания" p
        WHERE p."Ид Лицевого" = account_id
          AND p."Дата" <= p_end_date
        ORDER BY p."Дата" DESC
        LIMIT 1;
        
        IF end_reading IS NULL THEN
            RAISE EXCEPTION 'Отсутствуют конечные показания после или в дату %', p_end_date;
        END IF;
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

COMMENT ON FUNCTION testrsch.calculate_private_consumption(TEXT, TIMESTAMP, TIMESTAMP) IS
'Расчет потребления квартиры (СЛИЦ) по UUID лицевого счёта';
