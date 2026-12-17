-- name: CreateStudent :one
INSERT INTO students (full_name, class_id)
VALUES ($1, $2)
RETURNING *;

-- name: ListStudentsByClass :many
SELECT * FROM students
WHERE class_id = $1
ORDER BY full_name;
