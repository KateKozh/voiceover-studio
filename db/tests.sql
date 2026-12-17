-- Тесты физической модели и SQL-алгоритмов. Запуск: psql -d voiceover -f tests.sql
\set ON_ERROR_STOP off
BEGIN;
CREATE TEMP TABLE results (name text, ok boolean);

-- Алгоритмы
INSERT INTO results SELECT 'ТС-1 смета заказа 1 = 2990.00', total = 2990.00 FROM calculate_estimate(1);
INSERT INTO results SELECT 'ТС-2 заказ 2: персонаж без актёра', unassigned = ARRAY['Неизвестная'] AND total = 0 FROM calculate_estimate(2);
INSERT INTO results SELECT 'ТС-3 несуществующий заказ даёт пустой результат', count(*) = 0 FROM calculate_estimate(99);
INSERT INTO results SELECT 'ТС-4 конфликт: актёр 1 занят 10-20 октября', has_conflict(1, '2026-10-10', '2026-10-20');
INSERT INTO results SELECT 'ТС-5 нет конфликта после окончания назначения', NOT has_conflict(1, '2026-10-16', '2026-10-20');
INSERT INTO results SELECT 'ТС-6 просрочен только заказ 1 на 01.12.2026', array_agg(id) = ARRAY[1] FROM overdue_orders('2026-12-01');
INSERT INTO results SELECT 'ТС-7 готовность заказа 1 = 33.3%', accepted_percent = 33.3 AND total = 6 FROM readiness_report(1);
INSERT INTO results SELECT 'ТС-8 заказ без реплик: готовность 0%', accepted_percent = 0 FROM readiness_report(99);

-- каждая некорректная операция должна быть отклонена
DO $$
DECLARE ok boolean;
BEGIN
    ok := false;
    BEGIN INSERT INTO orders (customer_id, producer_id, game_title, request_date, deadline, budget)
          VALUES (1, 1, 'X', '2026-10-01', '2026-11-01', -5); EXCEPTION WHEN check_violation THEN ok := true; END;
    INSERT INTO results VALUES ('ТС-9 отрицательный бюджет отклонён', ok);

    ok := false;
    BEGIN INSERT INTO orders (customer_id, producer_id, game_title, request_date, deadline, budget)
          VALUES (1, 1, 'X', '2026-10-10', '2026-10-01', 1); EXCEPTION WHEN check_violation THEN ok := true; END;
    INSERT INTO results VALUES ('ТС-10 срок раньше даты заявки отклонён', ok);

    ok := false;
    BEGIN INSERT INTO orders (customer_id, producer_id, game_title, request_date, deadline, budget)
          VALUES (99, 1, 'X', '2026-10-01', '2026-11-01', 1); EXCEPTION WHEN foreign_key_violation THEN ok := true; END;
    INSERT INTO results VALUES ('ТС-11 несуществующий заказчик отклонён', ok);

    ok := false;
    BEGIN INSERT INTO lines (character_id, text, timecode) VALUES (1, '   ', '00:00:01'); EXCEPTION WHEN check_violation THEN ok := true; END;
    INSERT INTO results VALUES ('ТС-12 пустой текст реплики отклонён', ok);

    ok := false;
    BEGIN UPDATE lines SET status = 'done' WHERE id = 1; EXCEPTION WHEN invalid_text_representation THEN ok := true; END;
    INSERT INTO results VALUES ('ТС-13 недопустимый статус реплики отклонён', ok);

    ok := false;
    BEGIN INSERT INTO assignments (character_id, actor_id, start_date, end_date) VALUES (3, 1, '2026-10-10', '2026-10-12');
    EXCEPTION WHEN exclusion_violation THEN ok := true; END;
    INSERT INTO results VALUES ('ТС-14 назначение при конфликте отклонено', ok);

    ok := true;
    BEGIN INSERT INTO assignments (character_id, actor_id, start_date, end_date) VALUES (3, 1, '2026-11-01', '2026-11-10');
    EXCEPTION WHEN OTHERS THEN ok := false; END;
    INSERT INTO results VALUES ('ТС-15 назначение в свободный период принято', ok);

    ok := false;
    BEGIN INSERT INTO audio_files (line_id, actor_id, path, version, created) VALUES (1, 1, 'a.wav', 1, '2026-10-30');
    EXCEPTION WHEN unique_violation THEN ok := true; END;
    INSERT INTO results VALUES ('ТС-16 повтор версии файла реплики отклонён', ok);
END $$;

-- Каскадное удаление
DELETE FROM orders WHERE id = 2;
INSERT INTO results SELECT 'ТС-17 удаление заказа удаляет персонажей и реплики',
    NOT EXISTS (SELECT 1 FROM characters WHERE id = 3) AND NOT EXISTS (SELECT 1 FROM lines WHERE id = 7);

SELECT CASE WHEN ok THEN 'OK   ' ELSE 'FAIL ' END || name AS result FROM results ORDER BY substring(name from 'ТС-(\d+)')::int;
SELECT CASE WHEN bool_and(ok) THEN 'Все проверки пройдены' ELSE 'Есть ошибки' END AS summary FROM results;
ROLLBACK;
