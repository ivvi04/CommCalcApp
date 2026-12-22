-- liquibase formatted sql

-- changeset lakeev-da:calculate_common_consumption runOnChange:true splitStatements:false
-- comment: Расчет общего потребления дома по общедомовому счетчику (Собщ). Собщ = (Показание_конца ОД - Показание_начала ОД) × Тариф_ОД.
--          start_reading — последнее показание до/в начало периода; end_reading — первое после конца периода (или последнее до конца с fallback)
CREATE OR REPLACE FUNCTION testrsch.calculate_common_consumption(
    p_building_uuid TEXT,              -- UUID дома (Номер Лицевого общедомового счета)
    p_start_date TIMESTAMP,            -- начало периода
    p_end_date TIMESTAMP               -- конец периода
) RETURNS NUMERIC(15, 4)
LANGUAGE plpgsql AS $$
DECLARE
    common_account_id INTEGER;         -- Ид Лицевого общедомового счетчика
    start_reading     NUMERIC(15, 4);
    end_reading       NUMERIC(15, 4);
    consumption       NUMERIC(15, 4);
    tariff_rate       NUMERIC(12, 2);
    charge            NUMERIC(15, 4);
BEGIN
    -- Найти общедомовой счетчик (тип=0) для этого дома по Номер Лицевого (UUID)
    SELECT ls."Ид Лицевого" INTO common_account_id
    FROM testrsch."Лицевые Счета" ls
    WHERE ls."Номер Лицевого" = p_building_uuid::TEXT;
    
    IF common_account_id IS NULL THEN
        RAISE EXCEPTION 'Общедомовой счетчик не найден для дома %', p_building_uuid;
    END IF;
    
    -- Найти последнее показание до или в дату начала периода (на начало расчётного периода)
    SELECT "Показания" INTO start_reading
    FROM testrsch."Показания" p
    WHERE p."Ид Лицевого" = common_account_id 
      AND p."Дата" <= p_start_date
    ORDER BY p."Дата" DESC
    LIMIT 1;

    -- Найти первое показание после или в дату конца периода (конец текущего показания)
    SELECT "Показания" INTO end_reading
    FROM testrsch."Показания" p
    WHERE p."Ид Лицевого" = common_account_id 
      AND p."Дата" >= p_end_date
    ORDER BY p."Дата" ASC
    LIMIT 1;

    -- Если нет начального показания (до начала периода) — ошибка
    IF start_reading IS NULL THEN
        RAISE EXCEPTION 'Отсутствуют начальные показания общедомового счетчика до или в дату %', p_start_date;
    END IF;

    -- Если нет конечного показания (после конца периода), используем последнее доступное до конца периода
    IF end_reading IS NULL THEN
        SELECT "Показания" INTO end_reading
        FROM testrsch."Показания" p
        WHERE p."Ид Лицевого" = common_account_id 
          AND p."Дата" <= p_end_date
        ORDER BY p."Дата" DESC
        LIMIT 1;
        
        IF end_reading IS NULL THEN
            RAISE EXCEPTION 'Отсутствуют конечные показания общедомового счетчика после или в дату %', p_end_date;
        END IF;
    END IF;
    
    -- Потребление = разница показаний
    consumption := end_reading - start_reading;
    
    -- Получить тариф (у дома тоже есть тариф)
    SELECT t."Ставка" INTO tariff_rate
    FROM testrsch."Лицевые Счета" ls
    JOIN testrsch."Тарифы" t ON t."Ид Тарифа" = ls."Ид Тарифа"
    WHERE ls."Ид Лицевого" = common_account_id;
    
    charge := consumption * tariff_rate;
    
    RETURN charge;
END;
$$;

COMMENT ON FUNCTION testrsch.calculate_common_consumption(TEXT, TIMESTAMP, TIMESTAMP) IS 
'Расчет потребления общедомового счетчика за период (Собщ)';
