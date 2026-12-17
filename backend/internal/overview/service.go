package overview

import (
	"context"
	"net/http"
	"strings"
	"time"
	"uuid"

	"github.com/chornchhayvanichea/attendance-system/internal/auth"
	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
	"github.com/jackc/pgx/v5/pgtype"
)

type Service struct {
	queries *sqlc.Queries
}

func NewService(queries *sqlc.Queries) *Service {
	return &Service{queries: queries}
}

func (s *Service) List(ctx context.Context, claims *auth.Claims, rawDate string) ([]ClassOverviewResponse, error) {
	if claims == nil {
		return nil, apperr.Unauthorized("unauthorized")
	}
	if claims.Role != string(sqlc.UserRoleAdmin) && claims.Role != string(sqlc.UserRoleTeacher) {
		return nil, apperr.Forbidden("forbidden")
	}
	if strings.TrimSpace(rawDate) == "" {
		rawDate = time.Now().UTC().Format("2006-01-02")
	}
	t, err := time.Parse("2006-01-02", strings.TrimSpace(rawDate))
	if err != nil {
		return nil, apperr.BadRequest("invalid date, use YYYY-MM-DD")
	}
	date := pgtype.Date{Time: t, Valid: true}

	if claims.Role == string(sqlc.UserRoleAdmin) {
		rows, queryErr := s.queries.ListClassOverview(ctx, date)
		if queryErr != nil {
			return nil, internalErr(queryErr)
		}
		res := make([]ClassOverviewResponse, 0, len(rows))
		for _, r := range rows {
			res = append(res, ClassOverviewResponse{
				ID:           uuid.UUID(r.ID.Bytes).String(),
				Name:         r.Name,
				Grade:        r.Grade,
				StudentCount: r.StudentCount,
				Marked:       r.Marked,
			})
		}
		return res, nil
	}

	uid, parseErr := uuid.Parse(claims.Subject)
	if parseErr != nil {
		return nil, apperr.Unauthorized("invalid token")
	}
	rows, err := s.queries.ListClassOverviewByTeacher(ctx, sqlc.ListClassOverviewByTeacherParams{
		Date:      date,
		TeacherID: pgtype.UUID{Bytes: [16]byte(uid), Valid: true},
	})
	if err != nil {
		return nil, internalErr(err)
	}
	res := make([]ClassOverviewResponse, 0, len(rows))
	for _, r := range rows {
		res = append(res, ClassOverviewResponse{
			ID:           uuid.UUID(r.ID.Bytes).String(),
			Name:         r.Name,
			Grade:        r.Grade,
			StudentCount: r.StudentCount,
			Marked:       r.Marked,
		})
	}
	return res, nil
}

func internalErr(err error) error {
	return &apperr.AppError{Status: http.StatusInternalServerError, Message: "server error", Err: err}
}
