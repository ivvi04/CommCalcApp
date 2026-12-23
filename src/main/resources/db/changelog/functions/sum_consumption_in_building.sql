-- liquibase formatted sql

-- changeset lakeev-da:sum_consumption_in_building runOnChange:true splitStatements:false
-- comment: Сумма потребления всех квартир в доме (СМКД). Смкд = сумма(Сквартира_i) для всех i-х квартир в доме
CREATE OR REPLACE FUNCTION testrsch.sum_consumption_in_building(
    p_building_number TEXT,            -- Номер Лицевого (UUID) дома
    p_start_date TIMESTAMP,            -- начало периода (включительно)
    p_end_date TIMESTAMP               -- начало следующего месяца (эксклюзивно, строго "<")
) RETURNS NUMERIC(15, 4)
LANGUAGE plpgsql AS $$
DECLARE
    building_id       INTEGER;
    total_consumption NUMERIC(15, 4);
BEGIN
    -- Найти внутренний id дома по UUID
    SELECT ls."Ид Лицевого" INTO building_id
    FROM testrsch."Лицевые Счета" ls
    WHERE ls."Номер Лицевого" = p_building_number;

    IF building_id IS NULL THEN
        RAISE EXCEPTION 'Дом не найден: %', p_building_number;
    END IF;

    -- Суммируем потребление всех квартир в доме за период через общую функцию calculate_consumption
    SELECT COALESCE(SUM(testrsch.calculate_consumption(ls."Номер Лицевого", p_start_date, p_end_date)), 0)
    INTO total_consumption
    FROM testrsch."Лицевые Счета" ls
    WHERE ls."Ид Лицевого Дома" = building_id
      AND ls."Тип Лицевого" = 1;  -- только квартиры (тип=1, 'квартира')

    RETURN COALESCE(total_consumption, 0);
END;
$$;

COMMENT ON FUNCTION testrsch.sum_consumption_in_building(TEXT, TIMESTAMP, TIMESTAMP) IS
'Сумма индивидуального потребления всех квартир в здании за период';
