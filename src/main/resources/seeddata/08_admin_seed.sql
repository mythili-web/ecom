-- Admin seed: ensure required admin user conditions
-- Conditions to enforce before any logging/usage:
--  - sys_user: activated = true, login = 'venkateswarlu.koppu@gmail.com', email = 'venkateswarlu.koppu@gmail.com'
--  - sys_user_authority: authority_name = 'ROLE_ADMIN' for that user
--  - user_profile: is_active = true for that user's profile
-- This script is idempotent and written for PostgreSQL (DO block + RETURNING).

-- Ensure authority exists
INSERT INTO sys_authority (name)
SELECT 'ROLE_ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM sys_authority WHERE name = 'ROLE_ADMIN');

-- Create or update the user and related records
-- Ensure pgcrypto is available for password hashing (best-effort)
DO $$
BEGIN
	BEGIN
		CREATE EXTENSION IF NOT EXISTS pgcrypto;
	EXCEPTION WHEN others THEN
		-- ignore if extension cannot be created (managed DBs may disallow it)
		RAISE NOTICE 'pgcrypto extension not available or cannot be created: %', SQLERRM;
	END;
END$$;

DO $$
DECLARE
	existing_user_id BIGINT;
	profile_id BIGINT;
	hashed_password TEXT;
BEGIN
	-- prepare bcrypt hash for the desired password 'Hello@18@'
	BEGIN
		hashed_password := crypt('Hello@18@', gen_salt('bf', 10));
	EXCEPTION WHEN others THEN
		-- If pgcrypto is not available, leave hashed_password NULL and script will use placeholder
		hashed_password := NULL;
		RAISE NOTICE 'Could not create bcrypt hash: %', SQLERRM;
	END;
	-- Find existing user by login or email
	SELECT id INTO existing_user_id FROM sys_user
	WHERE lower(login) = lower('venkateswarlu.koppu@gmail.com') OR lower(email) = lower('venkateswarlu.koppu@gmail.com')
	LIMIT 1;

	IF existing_user_id IS NOT NULL THEN
		-- Update user to meet required conditions; update password_hash if we have a hash
		UPDATE sys_user
		SET activated = TRUE,
			login = 'venkateswarlu.koppu@gmail.com',
			email = 'venkateswarlu.koppu@gmail.com',
			first_name = 'Venki',
			last_name = 'koppu',
			modified_date = NOW(),
			password_hash = COALESCE(hashed_password, password_hash)
		WHERE id = existing_user_id;
	ELSE
		-- Insert a new user. Use hashed_password if available; otherwise use placeholder
		INSERT INTO sys_user (id, login, password_hash, first_name, last_name, email, activated, lang_key, created_by, created_date)
		VALUES (
			nextval('sequence_generator'),
			'venkateswarlu.koppu@gmail.com',
			COALESCE(hashed_password, '$2a$10$012345678901234567890uPq/placeholderhashedpassword'),
			'Venki',
			'koppu',
			'venkateswarlu.koppu@gmail.com',
			TRUE,
			'en',
			'system',
			NOW()
		) RETURNING id INTO existing_user_id;
	END IF;

	-- Ensure sys_user_authority link exists for ROLE_ADMIN
	IF NOT EXISTS (SELECT 1 FROM sys_user_authority WHERE user_id = existing_user_id AND authority_name = 'ROLE_ADMIN') THEN
		INSERT INTO sys_user_authority (user_id, authority_name) VALUES (existing_user_id, 'ROLE_ADMIN');
	END IF;

	-- Ensure user_profile exists and is_active = true
	SELECT up.id INTO profile_id FROM user_profile up WHERE up.user_id = existing_user_id LIMIT 1;
	IF profile_id IS NOT NULL THEN
		UPDATE user_profile SET is_active = TRUE, modified_date = NOW() WHERE id = profile_id;
	ELSE
		INSERT INTO user_profile (id, is_active, created_date, user_id)
		VALUES (nextval('sequence_generator'), TRUE, NOW(), existing_user_id)
		RETURNING id INTO profile_id;
	END IF;

END$$;

-- End of admin seed

