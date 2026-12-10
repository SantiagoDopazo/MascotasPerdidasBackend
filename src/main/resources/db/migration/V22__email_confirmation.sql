ALTER TABLE users
    ADD COLUMN confirmed boolean NOT NULL DEFAULT true,
    ADD COLUMN confirmation_hash varchar(64) UNIQUE,
    ADD COLUMN confirmation_expires_at timestamptz;

-- Las cuentas anteriores conservan su acceso. Los registros públicos nuevos requieren confirmación.
ALTER TABLE users ALTER COLUMN confirmed SET DEFAULT false;

