package student

import (
	"context"
	"errors"
	"strings"
	"time"
	"uuid"

	"github.com/chornchhayvanichea/attendance-system/internal/auth"
	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
	"github.com/jackc/pgx/v5"
	"github.com/jackc/pgx/v5/pgconn"
	"github.com/jackc/pgx/v5/pgtype"
)

type Service struct {
	queries *sqlc.Queries
}

func NewService(queries *sqlc.Queries) *Service {
	return &Service{queries: queries}
}

func (s *Service) Create(ctx context.Context, claims *auth.Claims, req CreateStudentRequest) (StudentResponse, error) {
	if claims == nil {
		return StudentResponse{}, apperr.Unauthorized("unauthorized")
	}
	if claims.Role != string(sqlc.UserRoleAdmin) {
		return StudentResponse{}, apperr.Forbidden("forbidden")
	}

	fullName := strings.TrimSpace(req.FullName)
	if fullName == "" {
		return StudentResponse{}, apperr.BadRequest("full name is required")
	}
	parsedClassID, err := uuid.Parse(strings.TrimSpace(req.ClassID))
	if err != nil {
		return StudentResponse{}, apperr.BadRequest("invalid class_id")
	}
	classID := pgtype.UUID{Bytes: [16]byte(parsedClassID), Valid: true}

	if _, err := s.queries.GetClass(ctx, classID); errors.Is(err, pgx.ErrNoRows) {
		return StudentResponse{}, apperr.BadRequest("class not found")
	} else if err != nil {
		return StudentResponse{}, internalErr(err)
	}

	student, err := s.queries.CreateStudent(ctx, sqlc.CreateStudentParams{
		FullName: fullName,
		ClassID:  classID,
	})
	if err != nil {
		var pgErr *pgconn.PgError
		if errors.As(err, &pgErr) && pgErr.Code == "23503" {
			return StudentResponse{}, apperr.BadRequest("class not found")
		}
		return StudentResponse{}, internalErr(err)
	}

	return StudentResponse{
		ID:        uuid.UUID(student.ID.Bytes).String(),
		FullName:  student.FullName,
		ClassID:   uuid.UUID(student.ClassID.Bytes).String(),
		CreatedAt: student.CreatedAt.Time.UTC().Format(time.RFC3339),
	}, nil
}

func internalErr(err error) error {
	return &apperr.AppError{Status: 500, Message: "server error", Err: err}
}
