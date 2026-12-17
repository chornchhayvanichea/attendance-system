-- name: CreateStudent :one
INSERT INTO students (full_name, class_id)
VALUES ($1, $2)
RETURNING *;

-- name: ListStudentsByClass :many
SELECT * FROM students
WHERE class_id = $1
ORDER BY full_name;

-- name: UpdateStudent :one
UPDATE students
SET full_name = $2,
    class_id = $3,
    updated_at = now()
WHERE id = $1
RETURNING *;

-- name: DeleteStudent :execrows
DELETE FROM students
WHERE id = $1;
