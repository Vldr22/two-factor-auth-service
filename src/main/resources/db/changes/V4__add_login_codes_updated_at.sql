ALTER TABLE login_codes ADD COLUMN updated_at TIMESTAMP;

COMMENT ON COLUMN login_codes.updated_at IS 'Время последнего изменения статуса кода: вход или провал';