CREATE SEQUENCE login_codes_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE login_codes
(
    id                  BIGINT PRIMARY KEY    DEFAULT nextval('login_codes_sequence'),
    user_id             BIGINT       NOT NULL REFERENCES users (id),
    code_hash           VARCHAR(255) NOT NULL,
    status              VARCHAR(20)  NOT NULL CHECK (status IN ('ACTIVE', 'USED', 'FAILED')),
    attempts_call_count INTEGER      NOT NULL,
    expires_at          TIMESTAMP    NOT NULL,
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_login_codes_user_id ON login_codes (user_id);

COMMENT ON TABLE login_codes IS 'Одноразовые коды для входа пользователей';
COMMENT ON COLUMN login_codes.id IS 'Внутренний идентификатор';
COMMENT ON COLUMN login_codes.user_id IS 'Ссылка на пользователя, которому принадлежит код';
COMMENT ON COLUMN login_codes.code_hash IS 'Хеш кода';
COMMENT ON COLUMN login_codes.status IS 'Статус кода: ACTIVE, USED, FAILED';
COMMENT ON COLUMN login_codes.attempts_call_count IS 'Количество неуспешных попыток ввода кода';
COMMENT ON COLUMN login_codes.expires_at IS 'Время истечения срока действия кода';
COMMENT ON COLUMN login_codes.created_at IS 'Время создания кода';