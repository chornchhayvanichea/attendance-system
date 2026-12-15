INSERT INTO users (username, password_hash, role, email, full_name)
VALUES (
    'admin',
    '$2a$10$t7C8kEZBN4j3nRqfCY93V.9tYNHkWWtqeuFPw6poA4vWpjoxLGdWC',
    'admin',
    'admin@school.edu',
    'Administrator'
)
ON CONFLICT (username) DO NOTHING;
