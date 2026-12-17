package attendance

import (
	"context"
	"errors"
	"net/http"
	"strings"
	"time"
	"uuid"

	"github.com/chornchhayvanichea/attendance-system/internal/auth"
	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
	"github.com/jackc/pgx/v5"
	"github.com/jackc/pgx/v5/pgtype"
)

type Service struct {
	queries *sqlc.Queries
}

func NewService(queries *sqlc.Queries) *Service {
	return &Service{queries: queries}
}

func (s *Service) Roster(ctx context.Context, claims *auth.Claims, rawClassID, rawDate string) ([]RosterStudent, error) {
	classID, err := authorizeClass(ctx, s.queries, claims, rawClassID)
	if err != nil {
		return nil, err
	}
	date, err := parseDate(rawDate)
	if err != nil {
		return nil, err
	}

	students, err := s.queries.ListStudentsByClass(ctx, classID)
	if err != nil {
		return nil, internalErr(err)
	}
	records, err := s.queries.ListAttendanceByClassAndDate(ctx, sqlc.ListAttendanceByClassAndDateParams{
		ClassID: classID,
		Date:    date,
	})
	if err != nil {
		return nil, internalErr(err)
	}
	statusByStudent := make(map[[16]byte]string, len(records))
	for _, r := range records {
		statusByStudent[r.StudentID.Bytes] = string(r.Status)
	}

	res := make([]RosterStudent, 0, len(students))
	for _, st := range students {
		item := RosterStudent{
			ID:       uuid.UUID(st.ID.Bytes).String(),
			FullName: st.FullName,
			ClassID:  uuid.UUID(st.ClassID.Bytes).String(),
		}
		if status, ok := statusByStudent[st.ID.Bytes]; ok {
			s := status
			item.Status = &s
		}
		res = append(res, item)
	}
	return res, nil
}

func (s *Service) Save(ctx context.Context, claims *auth.Claims, rawClassID string, req SaveRequest) (SaveResponse, error) {
	classID, err := authorizeClass(ctx, s.queries, claims, rawClassID)
	if err != nil {
		return SaveResponse{}, err
	}
	date, err := parseDate(req.Date)
	if err != nil {
		return SaveResponse{}, err
	}
	if len(req.Records) == 0 {
		return SaveResponse{}, apperr.BadRequest("records are required")
	}
	uid, err := uuid.Parse(claims.Subject)
	if err != nil {
		return SaveResponse{}, apperr.Unauthorized("invalid token")
	}

	students, err := s.queries.ListStudentsByClass(ctx, classID)
	if err != nil {
		return SaveResponse{}, internalErr(err)
	}
	inClass := make(map[[16]byte]bool, len(students))
	for _, st := range students {
		inClass[st.ID.Bytes] = true
	}

	type record struct {
		studentID pgtype.UUID
		status    sqlc.AttendanceStatus
	}
	records := make([]record, 0, len(req.Records))
	for _, r := range req.Records {
		studentUUID, parseErr := uuid.Parse(strings.TrimSpace(r.StudentID))
		if parseErr != nil {
			return SaveResponse{}, apperr.BadRequest("invalid student_id")
		}
		studentID := toPgUUID(studentUUID)
		if !inClass[studentID.Bytes] {
			return SaveResponse{}, apperr.BadRequest("student not in class")
		}
		status, ok := parseStatus(r.Status)
		if !ok {
			return SaveResponse{}, apperr.BadRequest("invalid status")
		}
		records = append(records, record{studentID: studentID, status: status})
	}

	// shortcut: per-row upserts without a transaction; fine for a classroom roster, wrap in tx if batch size grows.
	for _, r := range records {
		if _, err := s.queries.UpsertAttendance(ctx, sqlc.UpsertAttendanceParams{
			StudentID: r.studentID,
			Date:      date,
			Status:    r.status,
			MarkedBy:  toPgUUID(uid),
		}); err != nil {
			return SaveResponse{}, internalErr(err)
		}
	}
	return SaveResponse{Saved: len(records)}, nil
}

func authorizeClass(ctx context.Context, queries *sqlc.Queries, claims *auth.Claims, rawClassID string) (pgtype.UUID, error) {
	if claims == nil {
		return pgtype.UUID{}, apperr.Unauthorized("unauthorized")
	}
	if claims.Role != string(sqlc.UserRoleAdmin) && claims.Role != string(sqlc.UserRoleTeacher) {
		return pgtype.UUID{}, apperr.Forbidden("forbidden")
	}
	classUUID, err := uuid.Parse(strings.TrimSpace(rawClassID))
	if err != nil {
		return pgtype.UUID{}, apperr.BadRequest("invalid class id")
	}
	classID := toPgUUID(classUUID)
	c, err := queries.GetClass(ctx, classID)
	if errors.Is(err, pgx.ErrNoRows) {
		return pgtype.UUID{}, apperr.NotFound("class not found")
	}
	if err != nil {
		return pgtype.UUID{}, internalErr(err)
	}
	if claims.Role == string(sqlc.UserRoleTeacher) {
		uid, parseErr := uuid.Parse(claims.Subject)
		if parseErr != nil {
			return pgtype.UUID{}, apperr.Unauthorized("invalid token")
		}
		if !c.TeacherID.Valid || c.TeacherID.Bytes != [16]byte(uid) {
			return pgtype.UUID{}, apperr.Forbidden("you can only mark your own classes")
		}
	}
	return classID, nil
}

func parseDate(raw string) (pgtype.Date, error) {
	t, err := time.Parse("2006-01-02", strings.TrimSpace(raw))
	if err != nil {
		return pgtype.Date{}, apperr.BadRequest("invalid date, use YYYY-MM-DD")
	}
	return pgtype.Date{Time: t, Valid: true}, nil
}

func parseStatus(raw string) (sqlc.AttendanceStatus, bool) {
	switch strings.TrimSpace(raw) {
	case string(sqlc.AttendanceStatusPresent):
		return sqlc.AttendanceStatusPresent, true
	case string(sqlc.AttendanceStatusAbsent):
		return sqlc.AttendanceStatusAbsent, true
	case string(sqlc.AttendanceStatusLate):
		return sqlc.AttendanceStatusLate, true
	}
	return "", false
}

func toPgUUID(id uuid.UUID) pgtype.UUID {
	return pgtype.UUID{Bytes: [16]byte(id), Valid: true}
}

func internalErr(err error) error {
	return &apperr.AppError{Status: http.StatusInternalServerError, Message: "server error", Err: err}
}
