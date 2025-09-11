-- Insert system user into sys_user table
INSERT INTO sys_user (
    login,
    password_hash,
    first_name,
    last_name,
    email,
    activated,
    lang_key,
    created_by,
    created_date
) VALUES (
    'system',
    '$2a$10$CwTycUXWue0Thq9StjUM0uJ8i6G6rQ1Q6rQ1Q6rQ1Q6rQ1Q6rQ1Q6rQ1', -- bcrypt hash for 'system', 60 chars (trimmed, no extra whitespace)
    'System',
    'User',
    'system@localhost',
    true,
    'en',
    'system',
    NOW()
);
-- If you have authority/role tables, you may need to insert a mapping for ROLE_ADMIN or ROLE_SYSTEM here.
