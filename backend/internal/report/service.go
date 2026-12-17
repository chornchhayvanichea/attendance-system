package report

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

func (s *Service) Attendance(ctx context.Context, claims *auth.Claims, rawClassID, rawFrom, rawTo string) (AttendanceReportResponse, error) {
	if claims == nil {
		return AttendanceReportResponse{}, apperr.Unauthorized("unauthorized")
	}
	if claims.Role != string(sqlc.UserRoleAdmin) && claims.Role != string(sqlc.UserRoleTeacher) {
		return AttendanceReportResponse{}, apperr.Forbidden("forbidden")
	}
	classUUID, err := uuid.Parse(strings.TrimSpace(rawClassID))
	if err != nil {
		return AttendanceReportResponse{}, apperr.BadRequest("invalid class_id")
	}
	classID := pgtype.UUID{Bytes: [16]byte(classUUID), Valid: true}

	from, err := parseDate(rawFrom)
	if err != nil {
		return AttendanceReportResponse{}, err
	}
	to, err := parseDate(rawTo)
	if err != nil {
		return AttendanceReportResponse{}, err
	}
	if to.Time.Before(from.Time) {
		return AttendanceReportResponse{}, apperr.BadRequest("to must be on or after from")
	}

	c, err := s.queries.GetClass(ctx, classID)
	if errors.Is(err, pgx.ErrNoRows) {
		return AttendanceReportResponse{}, apperr.NotFound("class not found")
	}
	if err != nil {
		return AttendanceReportResponse{}, internalErr(err)
	}
	if claims.Role == string(sqlc.UserRoleTeacher) {
		uid, parseErr := uuid.Parse(claims.Subject)
		if parseErr != nil {
			return AttendanceReportResponse{}, apperr.Unauthorized("invalid token")
		}
		if !c.TeacherID.Valid || c.TeacherID.Bytes != [16]byte(uid) {
			return AttendanceReportResponse{}, apperr.Forbidden("you can only view reports for your own classes")
		}
	}

	rows, err := s.queries.ListStudentAttendanceSummary(ctx, sqlc.ListStudentAttendanceSummaryParams{
		ClassID:   classID,
		StartDate: from,
		EndDate:   to,
	})
	if err != nil {
		return AttendanceReportResponse{}, internalErr(err)
	}

	students := make([]StudentSummary, 0, len(rows))
	for _, r := range rows {
		total := r.Present + r.Absent + r.Late
		var percent int32
		if total > 0 {
			percent = (r.Present + r.Late) * 100 / total
		}
		students = append(students, StudentSummary{
			ID:       uuid.UUID(r.ID.Bytes).String(),
			FullName: r.FullName,
			Present:  r.Present,
			Absent:   r.Absent,
			Late:     r.Late,
			Percent:  percent,
		})
	}
	return AttendanceReportResponse{
		ClassID:   classUUID.String(),
		ClassName: c.Name,
		From:      from.Time.Format("2006-01-02"),
		To:        to.Time.Format("2006-01-02"),
		Students:  students,
	}, nil
}

func parseDate(raw string) (pgtype.Date, error) {
	t, err := time.Parse("2006-01-02", strings.TrimSpace(raw))
	if err != nil {
		return pgtype.Date{}, apperr.BadRequest("invalid date, use YYYY-MM-DD")
	}
	return pgtype.Date{Time: t, Valid: true}, nil
}

func internalErr(err error) error {
	return &apperr.AppError{Status: http.StatusInternalServerError, Message: "server error", Err: err}
}
