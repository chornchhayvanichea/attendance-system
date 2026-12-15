-- name: CreateClass :one
INSERT INTO classes (name, grade, teacher_id)
VALUES ($1, $2, $3)
RETURNING *;

-- name: GetClass :one
SELECT * FROM classes
WHERE id = $1;

-- name: ListClasses :many
SELECT * FROM classes
ORDER BY grade, name;

-- name: ListClassesByTeacher :many
SELECT * FROM classes
WHERE teacher_id = $1
ORDER BY name;

-- name: UpdateClass :one
UPDATE classes
SET
    name = $2,
    grade = $3,
    teacher_id = $4,
    updated_at = now()
WHERE id = $1
RETURNING *;

-- name: DeleteClass :execrows
DELETE FROM classes
WHERE id = $1;
