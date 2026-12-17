-- SQL-реализации четырёх алгоритмов раздела 2.4 (PostgreSQL)

-- 1. Смета заказа: сумма (число реплик x ставка актёра) + накладные расходы
CREATE OR REPLACE FUNCTION calculate_estimate(p_order_id integer, p_overhead numeric DEFAULT 0.15)
RETURNS TABLE (subtotal numeric, total numeric, unassigned text[])
LANGUAGE sql STABLE AS $$
    WITH per_character AS (
        SELECT c.id, c.name,
               a.rate,
               (SELECT count(*) FROM lines l WHERE l.character_id = c.id) AS cnt
        FROM characters c
        LEFT JOIN assignments s ON s.character_id = c.id AND s.status = 'active'
        LEFT JOIN actors a ON a.id = s.actor_id
        WHERE c.order_id = p_order_id
    )
    SELECT COALESCE(sum(cnt * rate), 0),
           round(COALESCE(sum(cnt * rate), 0) * (1 + p_overhead), 2),
           COALESCE(array_agg(name ORDER BY id) FILTER (WHERE rate IS NULL), '{}')
    FROM per_character
    HAVING EXISTS (SELECT 1 FROM orders WHERE id = p_order_id);
$$;

-- 2. Проверка конфликта занятости актёра: периоды пересекаются, если
--    начало каждого не позже конца другого
CREATE OR REPLACE FUNCTION has_conflict(p_actor_id integer, p_start date, p_end date)
RETURNS boolean
LANGUAGE sql STABLE AS $$
    SELECT EXISTS (
        SELECT 1 FROM assignments
        WHERE actor_id = p_actor_id AND status = 'active'
          AND start_date <= p_end AND p_start <= end_date
    );
$$;

-- 3. Просроченные заказы: не завершены и срок раньше текущей даты, по возрастанию срока
CREATE OR REPLACE FUNCTION overdue_orders(p_today date DEFAULT current_date)
RETURNS SETOF orders
LANGUAGE sql STABLE AS $$
    SELECT * FROM orders
    WHERE status <> 'done' AND deadline < p_today
    ORDER BY deadline;
$$;

-- 4. Отчёт о готовности: число реплик по статусам и доля принятых
CREATE OR REPLACE VIEW line_counts AS
    SELECT c.order_id, l.status, count(*) AS cnt
    FROM lines l JOIN characters c ON c.id = l.character_id
    GROUP BY c.order_id, l.status;

CREATE OR REPLACE FUNCTION readiness_report(p_order_id integer)
RETURNS TABLE (total bigint, accepted bigint, accepted_percent numeric)
LANGUAGE sql STABLE AS $$
    SELECT COALESCE(sum(cnt), 0)::bigint,
           COALESCE(sum(cnt) FILTER (WHERE status = 'accepted'), 0)::bigint,
           CASE WHEN COALESCE(sum(cnt), 0) = 0 THEN 0
                ELSE round(100.0 * COALESCE(sum(cnt) FILTER (WHERE status = 'accepted'), 0) / sum(cnt), 1) END
    FROM line_counts
    WHERE order_id = p_order_id;
$$;
