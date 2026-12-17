-- name: ListClassOverview :many
SELECT c.id, c.name, c.grade,
       (SELECT count(*) FROM students s WHERE s.class_id = c.id)::int AS student_count,
       EXISTS (
           SELECT 1 FROM attendance_records a
           JOIN students s ON s.id = a.student_id
           WHERE s.class_id = c.id AND a.date = $1
       ) AS marked
FROM classes c
ORDER BY c.grade, c.name;

-- name: ListClassOverviewByTeacher :many
SELECT c.id, c.name, c.grade,
       (SELECT count(*) FROM students s WHERE s.class_id = c.id)::int AS student_count,
       EXISTS (
           SELECT 1 FROM attendance_records a
           JOIN students s ON s.id = a.student_id
           WHERE s.class_id = c.id AND a.date = $1
       ) AS marked
FROM classes c
WHERE c.teacher_id = $2
ORDER BY c.grade, c.name;
