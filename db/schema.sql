-- Физическая модель данных студии озвучивания компьютерных игр (PostgreSQL 14+)
-- Запуск: psql -U postgres -d voiceover -f schema.sql

CREATE EXTENSION IF NOT EXISTS btree_gist;  -- нужно для EXCLUDE по актёру и периоду

DROP TABLE IF EXISTS revisions, audio_files, assignments, lines, characters,
                     orders, actors, employees, customers CASCADE;
DROP TYPE IF EXISTS order_status, line_status, assignment_status, revision_status;

-- Перечисления статусов (аналог enum в Java: недопустимое значение записать нельзя)
CREATE TYPE order_status      AS ENUM ('new', 'in_progress', 'review', 'done');
CREATE TYPE line_status       AS ENUM ('new', 'recorded', 'processed', 'accepted', 'revision');
CREATE TYPE assignment_status AS ENUM ('active', 'cancelled', 'finished');
CREATE TYPE revision_status   AS ENUM ('open', 'closed');

-- Заказчик
CREATE TABLE customers (
    id      integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name    varchar(100) NOT NULL,
    contact varchar(100) NOT NULL,
    email   varchar(100) NOT NULL UNIQUE CHECK (email LIKE '%_@_%')
);

-- Сотрудник студии
CREATE TABLE employees (
    id        integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name varchar(100) NOT NULL,
    role      varchar(50)  NOT NULL
);

-- Актёр озвучивания
CREATE TABLE actors (
    id        integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name varchar(100) NOT NULL,
    gender    char(1)      NOT NULL CHECK (gender IN ('М', 'Ж')),
    voice_age varchar(10)  NOT NULL,
    rate      numeric(10,2) NOT NULL CHECK (rate >= 0),   -- ставка за одну реплику, руб.
    contact   varchar(100) NOT NULL
);

-- Заказ
CREATE TABLE orders (
    id           integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id  integer NOT NULL REFERENCES customers(id),
    producer_id  integer NOT NULL REFERENCES employees(id),
    game_title   varchar(150) NOT NULL,
    request_date date    NOT NULL,
    deadline     date    NOT NULL,
    budget       numeric(12,2) NOT NULL CHECK (budget >= 0),
    status       order_status NOT NULL DEFAULT 'new',
    CHECK (deadline >= request_date)
);

-- Персонаж (принадлежит одному заказу)
CREATE TABLE characters (
    id          integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id    integer NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    name        varchar(100) NOT NULL,
    description text NOT NULL DEFAULT ''
);

-- Реплика
CREATE TABLE lines (
    id           integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    character_id integer NOT NULL REFERENCES characters(id) ON DELETE CASCADE,
    text         text    NOT NULL CHECK (length(btrim(text)) > 0),
    timecode     time    NOT NULL,
    status       line_status NOT NULL DEFAULT 'new'
);

-- Назначение актёра на персонажа на период
CREATE TABLE assignments (
    id           integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    character_id integer NOT NULL REFERENCES characters(id) ON DELETE CASCADE,
    actor_id     integer NOT NULL REFERENCES actors(id),
    start_date   date    NOT NULL,
    end_date     date    NOT NULL,
    status       assignment_status NOT NULL DEFAULT 'active',
    CHECK (end_date >= start_date),
    -- один и тот же актёр не может быть занят двумя активными назначениями
    -- в пересекающиеся периоды: проверка конфликта на уровне СУБД
    EXCLUDE USING gist (
        actor_id WITH =,
        daterange(start_date, end_date, '[]') WITH &&
    ) WHERE (status = 'active')
);

-- Аудиофайл (версия записи реплики)
CREATE TABLE audio_files (
    id       integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    line_id  integer NOT NULL REFERENCES lines(id) ON DELETE CASCADE,
    actor_id integer NOT NULL REFERENCES actors(id),
    path     varchar(255) NOT NULL,
    version  integer NOT NULL CHECK (version >= 1),
    created  date NOT NULL,
    UNIQUE (line_id, version)
);

-- Правка заказчика
CREATE TABLE revisions (
    id      integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    line_id integer NOT NULL REFERENCES lines(id) ON DELETE CASCADE,
    comment text    NOT NULL,
    created date    NOT NULL,
    status  revision_status NOT NULL DEFAULT 'open'
);

-- Индексы по внешним ключам и по полям, на которых строятся отбор и сортировка
CREATE INDEX idx_orders_deadline      ON orders(deadline) WHERE status <> 'done';
CREATE INDEX idx_orders_customer      ON orders(customer_id);
CREATE INDEX idx_characters_order     ON characters(order_id);
CREATE INDEX idx_lines_character      ON lines(character_id);
CREATE INDEX idx_lines_status         ON lines(status);
CREATE INDEX idx_assignments_character ON assignments(character_id);
CREATE INDEX idx_audio_line           ON audio_files(line_id);
CREATE INDEX idx_revisions_line       ON revisions(line_id);
