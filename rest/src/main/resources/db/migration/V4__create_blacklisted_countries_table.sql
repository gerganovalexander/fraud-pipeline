CREATE TABLE IF NOT EXISTS blacklisted_countries
(
    id                          UUID PRIMARY KEY,
    country_code                VARCHAR(10) NOT NULL UNIQUE,
    country_name                VARCHAR(255) NOT NULL,
    creation_timestamp          TIMESTAMPTZ NOT NULL
);