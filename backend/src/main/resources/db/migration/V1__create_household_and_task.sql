CREATE TABLE household (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE task (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    household_id BIGINT       NOT NULL REFERENCES household (id),
    title        VARCHAR(200) NOT NULL,
    description  VARCHAR(1000),
    done         BOOLEAN      NOT NULL DEFAULT FALSE,
    due_date     DATE,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_task_household_id ON task (household_id);

INSERT INTO household (name) VALUES ('Home');
