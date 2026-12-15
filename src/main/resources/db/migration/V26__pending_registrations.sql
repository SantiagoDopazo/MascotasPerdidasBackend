CREATE TABLE pending_registrations (
    email VARCHAR(150) PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX pending_registrations_expiry ON pending_registrations (expires_at);

-- Conservar los enlaces de V22. No trasladar cuentas con actividad asociada.
WITH pending AS (
    DELETE FROM users u
    WHERE NOT confirmed AND role = 'USER'
      AND confirmation_hash IS NOT NULL AND confirmation_expires_at IS NOT NULL
      AND NOT EXISTS (SELECT FROM publications WHERE user_id = u.id)
      AND NOT EXISTS (SELECT FROM reports WHERE user_id = u.id OR resolved_by = u.id)
      AND NOT EXISTS (SELECT FROM comments WHERE user_id = u.id)
      AND NOT EXISTS (SELECT FROM notifications WHERE recipient_id = u.id)
      AND NOT EXISTS (SELECT FROM conversations WHERE initiator_id = u.id)
      AND NOT EXISTS (SELECT FROM messages WHERE sender_id = u.id)
      AND NOT EXISTS (SELECT FROM sightings WHERE user_id = u.id)
    RETURNING email, username, password, confirmation_hash, confirmation_expires_at
)
INSERT INTO pending_registrations (email, username, password_hash, token_hash, expires_at)
SELECT * FROM pending;

