-- liquibase formatted sql

-- changeset lakeev-da:calculate_private_consumption runOnChange:true splitStatements:false
-- comment: Расчет потребления квартиры (СЛИЦ). СЛИЦ = (Показание_конца - Показание_начала) × Тариф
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

    -- Получить первое показание до/в дату начала периода (последнее не более start)
    SELECT "Показания" INTO start_reading
    FROM testrsch."Показания" p
    WHERE p."Ид Лицевого" = account_id
      AND p."Дата" <= p_start_date
    ORDER BY p."Дата" DESC
    LIMIT 1;

    -- Получить первое показание после/в дату конца периода (первое не менее end)
    SELECT "Показания" INTO end_reading
    FROM testrsch."Показания" p
    WHERE p."Ид Лицевого" = account_id
      AND p."Дата" >= p_end_date
    ORDER BY p."Дата" ASC
    LIMIT 1;

    IF start_reading IS NULL OR end_reading IS NULL THEN
        RAISE EXCEPTION 'Показания не найдены для периода % - %', p_start_date, p_end_date;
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
