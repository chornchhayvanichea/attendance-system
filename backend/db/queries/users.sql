-- name: CreateUser :one
INSERT INTO users (
    username, password_hash, role, email, full_name
) VALUES ($1, $2, $3, $4, $5)
RETURNING *;

-- name: GetOneUser :one
SELECT
    id, username, password_hash, role, email, full_name, created_at, updated_at
FROM users
WHERE id = $1;

-- name: GetUserByLogin :one
SELECT * FROM users
WHERE username = sqlc.arg(login) OR email = sqlc.arg(login);

-- name: GetAllUsers :many
SELECT * FROM users;
