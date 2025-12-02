CREATE TABLE IF NOT EXISTS users
(
    id         UUID PRIMARY KEY,
    email      VARCHAR(255) NOT NULL UNIQUE,
    creation_timestamp TIMESTAMPTZ  NOT NULL,
    last_modification_timestamp TIMESTAMPTZ
);