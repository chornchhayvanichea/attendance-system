ALTER TABLE attendance_records
    DROP CONSTRAINT attendance_records_marked_by_fkey,
    ADD CONSTRAINT attendance_records_marked_by_fkey
        FOREIGN KEY (marked_by) REFERENCES users(id) ON DELETE RESTRICT,
    ALTER COLUMN marked_by SET NOT NULL;

ALTER TABLE attendance_records
    DROP CONSTRAINT attendance_records_student_id_fkey,
    ADD CONSTRAINT attendance_records_student_id_fkey
        FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE RESTRICT;
