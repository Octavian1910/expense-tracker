-- ============================================================================
-- Expense Tracker — seed script
--
-- Populates realistic expense history for ONE user, from January 1st of the
-- current year through today. Reference data (categories/tags/budgets) is
-- inserted only if missing. Expenses have no natural key to dedupe against,
-- so re-running this script for the same user APPENDS a second batch rather
-- than skipping — only run it once per user, or truncate expenses first.
--
-- The target user must already exist (sign up through the app first) —
-- this script does not create users or passwords.
--
-- USAGE (pgAdmin Query Tool, or any plain SQL client)
--   1. Edit v_target_username in the DECLARE block below.
--   2. Open this file in the Query Tool and hit Execute (F5).
-- ============================================================================

BEGIN;

-- Change this seed to get different-but-repeatable random data across runs.
SELECT setseed(0.42);

-- ── Reference data: categories ──────────────────────────────────────────────
INSERT INTO categories (name, colour)
SELECT v.name, v.colour
FROM (VALUES
    ('Housing',       '#8E44AD'),
    ('Utilities',     '#2980B9'),
    ('Groceries',     '#27AE60'),
    ('Dining Out',    '#E67E22'),
    ('Transport',     '#16A085'),
    ('Entertainment', '#D35400'),
    ('Health',        '#C0392B'),
    ('Shopping',      '#F39C12'),
    ('Other',         '#7F8C8D')
) AS v(name, colour)
WHERE NOT EXISTS (SELECT 1 FROM categories c WHERE c.name = v.name);

-- ── Reference data: tags ─────────────────────────────────────────────────────
INSERT INTO tags (name)
VALUES ('recurring'), ('essential'), ('subscription'), ('personal'), ('family')
ON CONFLICT (name) DO NOTHING;

DO $$
DECLARE
    -- ▼▼▼ EDIT THIS to target a different user ▼▼▼
    v_target_username   TEXT := 'demo_user';
    -- ▲▲▲ EDIT THIS to target a different user ▲▲▲

    v_user_id           BIGINT;
    v_day               DATE;
    v_start_date        DATE := date_trunc('year', CURRENT_DATE)::date;
    v_end_date          DATE := CURRENT_DATE;
    v_expense_id        BIGINT;

    v_cat_housing       BIGINT;
    v_cat_utilities     BIGINT;
    v_cat_groceries     BIGINT;
    v_cat_dining        BIGINT;
    v_cat_transport     BIGINT;
    v_cat_entertainment BIGINT;
    v_cat_health        BIGINT;
    v_cat_shopping      BIGINT;

    v_tag_recurring     BIGINT;
    v_tag_essential     BIGINT;
    v_tag_subscription  BIGINT;
    v_tag_personal      BIGINT;
    v_tag_family        BIGINT;

    v_payment_methods   TEXT[] := ARRAY['CASH', 'CARD', 'BANK_TRANSFER', 'OTHER'];
    v_inserted_count    INT;
BEGIN
    SELECT id INTO v_user_id FROM users WHERE username = v_target_username;
    IF v_user_id IS NULL THEN
        RAISE EXCEPTION 'User "%" not found — create the account in the app first, then re-run this script.', v_target_username;
    END IF;

    SELECT id INTO v_cat_housing       FROM categories WHERE name = 'Housing';
    SELECT id INTO v_cat_utilities     FROM categories WHERE name = 'Utilities';
    SELECT id INTO v_cat_groceries     FROM categories WHERE name = 'Groceries';
    SELECT id INTO v_cat_dining        FROM categories WHERE name = 'Dining Out';
    SELECT id INTO v_cat_transport     FROM categories WHERE name = 'Transport';
    SELECT id INTO v_cat_entertainment FROM categories WHERE name = 'Entertainment';
    SELECT id INTO v_cat_health        FROM categories WHERE name = 'Health';
    SELECT id INTO v_cat_shopping      FROM categories WHERE name = 'Shopping';

    SELECT id INTO v_tag_recurring    FROM tags WHERE name = 'recurring';
    SELECT id INTO v_tag_essential    FROM tags WHERE name = 'essential';
    SELECT id INTO v_tag_subscription FROM tags WHERE name = 'subscription';
    SELECT id INTO v_tag_personal     FROM tags WHERE name = 'personal';
    SELECT id INTO v_tag_family       FROM tags WHERE name = 'family';

    -- A few sample monthly budgets (only if the user doesn't already have one
    -- for that category — Budget has a unique (user_id, category_id) pair).
    INSERT INTO budgets (monthly_limit, category_id, user_id)
    SELECT v.monthly_limit, v.category_id, v_user_id
    FROM (VALUES
        (900.00, v_cat_housing),
        (400.00, v_cat_groceries),
        (200.00, v_cat_dining),
        (150.00, v_cat_transport),
        (150.00, v_cat_entertainment)
    ) AS v(monthly_limit, category_id)
    WHERE NOT EXISTS (
        SELECT 1 FROM budgets b WHERE b.user_id = v_user_id AND b.category_id = v.category_id
    );

    v_day := v_start_date;
    WHILE v_day <= v_end_date LOOP

        -- Fixed monthly costs, on the 1st of each month
        IF EXTRACT(DAY FROM v_day) = 1 THEN
            INSERT INTO expenses (title, amount, date, user_id, category_id, payment_method)
            VALUES ('Rent', (750 + random() * 150)::numeric(10,2), v_day, v_user_id, v_cat_housing, 'BANK_TRANSFER')
            RETURNING id INTO v_expense_id;
            INSERT INTO expense_tags (expense_id, tag_id) VALUES (v_expense_id, v_tag_recurring), (v_expense_id, v_tag_essential);

            INSERT INTO expenses (title, amount, date, user_id, category_id, payment_method)
            VALUES ('Electricity bill', (60 + random() * 40)::numeric(10,2), v_day, v_user_id, v_cat_utilities, 'BANK_TRANSFER')
            RETURNING id INTO v_expense_id;
            INSERT INTO expense_tags (expense_id, tag_id) VALUES (v_expense_id, v_tag_recurring);
        END IF;

        -- Streaming subscription, 5th of each month
        IF EXTRACT(DAY FROM v_day) = 5 THEN
            INSERT INTO expenses (title, amount, date, user_id, category_id, payment_method)
            VALUES ('Streaming subscription', 12.99, v_day, v_user_id, v_cat_entertainment, 'CARD')
            RETURNING id INTO v_expense_id;
            INSERT INTO expense_tags (expense_id, tag_id) VALUES (v_expense_id, v_tag_subscription), (v_expense_id, v_tag_recurring);
        END IF;

        -- Internet bill, 10th of each month
        IF EXTRACT(DAY FROM v_day) = 10 THEN
            INSERT INTO expenses (title, amount, date, user_id, category_id, payment_method)
            VALUES ('Internet bill', (35 + random() * 10)::numeric(10,2), v_day, v_user_id, v_cat_utilities, 'BANK_TRANSFER')
            RETURNING id INTO v_expense_id;
            INSERT INTO expense_tags (expense_id, tag_id) VALUES (v_expense_id, v_tag_recurring);
        END IF;

        -- Groceries: roughly every 3 days
        IF random() < 0.33 THEN
            INSERT INTO expenses (title, amount, date, user_id, category_id, payment_method)
            VALUES ('Grocery shopping', (25 + random() * 90)::numeric(10,2), v_day, v_user_id, v_cat_groceries,
                    v_payment_methods[1 + floor(random() * 4)::int])
            RETURNING id INTO v_expense_id;
            INSERT INTO expense_tags (expense_id, tag_id) VALUES (v_expense_id, v_tag_essential);
        END IF;

        -- Dining out: roughly twice a week
        IF random() < 0.28 THEN
            INSERT INTO expenses (title, amount, date, user_id, category_id, payment_method)
            VALUES ((ARRAY['Lunch out', 'Dinner with friends', 'Coffee shop', 'Takeout'])[1 + floor(random() * 4)::int],
                    (8 + random() * 45)::numeric(10,2), v_day, v_user_id, v_cat_dining,
                    v_payment_methods[1 + floor(random() * 4)::int])
            RETURNING id INTO v_expense_id;
            IF random() < 0.5 THEN
                INSERT INTO expense_tags (expense_id, tag_id) VALUES (v_expense_id, v_tag_personal);
            END IF;
        END IF;

        -- Transport: roughly three times a week
        IF random() < 0.4 THEN
            INSERT INTO expenses (title, amount, date, user_id, category_id, payment_method)
            VALUES ((ARRAY['Fuel', 'Bus pass', 'Ride share', 'Parking'])[1 + floor(random() * 4)::int],
                    (5 + random() * 55)::numeric(10,2), v_day, v_user_id, v_cat_transport,
                    v_payment_methods[1 + floor(random() * 4)::int])
            RETURNING id INTO v_expense_id;
        END IF;

        -- Shopping: occasional
        IF random() < 0.15 THEN
            INSERT INTO expenses (title, amount, date, user_id, category_id, payment_method)
            VALUES ((ARRAY['Clothing', 'Electronics', 'Home goods', 'Online order'])[1 + floor(random() * 4)::int],
                    (15 + random() * 180)::numeric(10,2), v_day, v_user_id, v_cat_shopping,
                    v_payment_methods[1 + floor(random() * 4)::int])
            RETURNING id INTO v_expense_id;
            INSERT INTO expense_tags (expense_id, tag_id) VALUES (v_expense_id, v_tag_personal);
        END IF;

        -- Entertainment: occasional
        IF random() < 0.12 THEN
            INSERT INTO expenses (title, amount, date, user_id, category_id, payment_method)
            VALUES ((ARRAY['Movie night', 'Concert tickets', 'Video game', 'Bowling'])[1 + floor(random() * 4)::int],
                    (10 + random() * 70)::numeric(10,2), v_day, v_user_id, v_cat_entertainment,
                    v_payment_methods[1 + floor(random() * 4)::int])
            RETURNING id INTO v_expense_id;
            INSERT INTO expense_tags (expense_id, tag_id) VALUES (v_expense_id, v_tag_family);
        END IF;

        -- Health: rare
        IF random() < 0.06 THEN
            INSERT INTO expenses (title, amount, date, user_id, category_id, payment_method)
            VALUES ((ARRAY['Pharmacy', 'Doctor visit', 'Gym membership', 'Dental checkup'])[1 + floor(random() * 4)::int],
                    (15 + random() * 120)::numeric(10,2), v_day, v_user_id, v_cat_health,
                    v_payment_methods[1 + floor(random() * 4)::int])
            RETURNING id INTO v_expense_id;
        END IF;

        v_day := (v_day + INTERVAL '1 day')::date;
    END LOOP;

    SELECT count(*) INTO v_inserted_count
    FROM expenses
    WHERE user_id = v_user_id AND date BETWEEN v_start_date AND v_end_date;

    RAISE NOTICE 'Seed complete for user "%": % expenses on record between % and %.',
        v_target_username, v_inserted_count, v_start_date, v_end_date;
END $$;

COMMIT;
