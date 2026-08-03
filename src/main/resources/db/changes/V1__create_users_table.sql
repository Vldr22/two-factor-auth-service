CREATE SEQUENCE user_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE users
(
    id              BIGINT PRIMARY KEY    DEFAULT nextval('user_sequence'),
    auth_identifier VARCHAR(255) NOT NULL UNIQUE,
    identifier_type VARCHAR(20)  NOT NULL CHECK (identifier_type IN ('EMAIL', 'PHONE')),
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE users IS 'Пользователи';
COMMENT ON COLUMN users.id IS 'Внутренний идентификатор';
COMMENT ON COLUMN users.auth_identifier IS 'Способ входа';
COMMENT ON COLUMN users.identifier_type IS 'Тип идентификатора: EMAIL или PHONE';
COMMENT ON COLUMN users.created_at IS 'Дата и время регистрации пользователя';