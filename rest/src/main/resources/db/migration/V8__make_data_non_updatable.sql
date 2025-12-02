-- Base trigger function: completely forbid any update
CREATE OR REPLACE FUNCTION no_update()
    RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    RAISE EXCEPTION 'Updates are not allowed on this table';
END;
$$;


-- Transactions: allow NO updates
CREATE OR REPLACE FUNCTION no_update_transactions()
    RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    IF (
        NEW.id <> OLD.id OR
        NEW.user_id <> OLD.user_id OR
        NEW.amount <> OLD.amount OR
        NEW.transaction_timestamp <> OLD.transaction_timestamp OR
        NEW.country_code <> OLD.country_code OR
        NEW.latitude <> OLD.latitude OR
        NEW.longitude <> OLD.longitude OR
        NEW.creation_timestamp <> OLD.creation_timestamp
        ) THEN
        RAISE EXCEPTION 'Updates are not allowed on transactions';
    END IF;

    RETURN NEW;
END;
$$;

DO
$$
    BEGIN
        IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'no_update_transactions') THEN
            CREATE TRIGGER no_update_transactions
                BEFORE UPDATE
                ON transactions
                FOR EACH ROW
            EXECUTE PROCEDURE no_update_transactions();
        END IF;
    END
$$;



-- Fraud Results: allow NO updates
CREATE OR REPLACE FUNCTION no_update_fraud_results()
    RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    IF (
        NEW.id <> OLD.id OR
        NEW.transaction_id <> OLD.transaction_id OR
        NEW.is_fraud <> OLD.is_fraud OR
        NEW.creation_timestamp <> OLD.creation_timestamp
        ) THEN
        RAISE EXCEPTION 'Updates are not allowed on fraud_results';
    END IF;

    RETURN NEW;
END;
$$;

DO
$$
    BEGIN
        IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'no_update_fraud_results') THEN
            CREATE TRIGGER no_update_fraud_results
                BEFORE UPDATE
                ON fraud_results
                FOR EACH ROW
            EXECUTE PROCEDURE no_update_fraud_results();
        END IF;
    END
$$;


-- Fraud Reasons: allow NO updates
CREATE OR REPLACE FUNCTION no_update_fraud_result_reasons()
    RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    IF (
        NEW.fraud_result_id <> OLD.fraud_result_id OR
        NEW.reason <> OLD.reason
        ) THEN
        RAISE EXCEPTION 'Updates are not allowed on fraud_result_reasons';
    END IF;

    RETURN NEW;
END;
$$;

DO
$$
    BEGIN
        IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'no_update_fraud_result_reasons') THEN
            CREATE TRIGGER no_update_fraud_result_reasons
                BEFORE UPDATE
                ON fraud_result_reasons
                FOR EACH ROW
            EXECUTE PROCEDURE no_update_fraud_result_reasons();
        END IF;
    END
$$;


-- Blacklisted countries: allow NO updates
CREATE OR REPLACE FUNCTION no_update_blacklisted_countries()
    RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    IF (
        NEW.id <> OLD.id OR
        NEW.country_code <> OLD.country_code OR
        NEW.country_name <> OLD.country_name OR
        NEW.creation_timestamp <> OLD.creation_timestamp
        ) THEN
        RAISE EXCEPTION 'Updates are not allowed on blacklisted_countries';
    END IF;

    RETURN NEW;
END;
$$;

DO
$$
    BEGIN
        IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'no_update_blacklisted_countries') THEN
            CREATE TRIGGER no_update_blacklisted_countries
                BEFORE UPDATE
                ON blacklisted_countries
                FOR EACH ROW
            EXECUTE PROCEDURE no_update_blacklisted_countries();
        END IF;
    END
$$;


-- Users: allow ONLY email to be updated
CREATE OR REPLACE FUNCTION no_update_users_except_email()
    RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    IF (
        NEW.id <> OLD.id OR
        NEW.creation_timestamp <> OLD.creation_timestamp OR
        NEW.last_modification_timestamp <> OLD.last_modification_timestamp
        ) THEN
        RAISE EXCEPTION 'Only email may be updated in users';
    END IF;

    -- NEW.email is allowed to change
    RETURN NEW;
END;
$$;

DO
$$
    BEGIN
        IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'users')
            AND NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'no_update_users_except_email') THEN
            CREATE TRIGGER no_update_users_except_email
                BEFORE UPDATE
                ON users
                FOR EACH ROW
            EXECUTE PROCEDURE no_update_users_except_email();
        END IF;
    END
$$;

