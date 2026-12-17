-- name: ListStudentAttendanceSummary :many
SELECT s.id, s.full_name,
       count(a.id) FILTER (WHERE a.status = 'present')::int AS present,
       count(a.id) FILTER (WHERE a.status = 'absent')::int AS absent,
       count(a.id) FILTER (WHERE a.status = 'late')::int AS late
FROM students s
LEFT JOIN attendance_records a
  ON a.student_id = s.id AND a.date >= sqlc.arg(start_date) AND a.date <= sqlc.arg(end_date)
WHERE s.class_id = $1
GROUP BY s.id, s.full_name
ORDER BY s.full_name;
