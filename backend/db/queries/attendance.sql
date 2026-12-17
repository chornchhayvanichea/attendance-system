-- name: ListAttendanceByClassAndDate :many
SELECT a.*
FROM attendance_records a
JOIN students s ON s.id = a.student_id
WHERE s.class_id = $1 AND a.date = $2;

-- name: UpsertAttendance :one
INSERT INTO attendance_records (student_id, date, status, marked_by)
VALUES ($1, $2, $3, $4)
ON CONFLICT (student_id, date)
DO UPDATE SET
    status = EXCLUDED.status,
    marked_by = EXCLUDED.marked_by,
    updated_at = now()
RETURNING *;
