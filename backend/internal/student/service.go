package student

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
	if err := requireAdmin(claims); err != nil {
		return StudentResponse{}, err
	}
	fullName, classID, err := s.validateInput(ctx, req)
	if err != nil {
		return StudentResponse{}, err
	}

	student, err := s.queries.CreateStudent(ctx, sqlc.CreateStudentParams{
		FullName: fullName,
		ClassID:  classID,
	})
	if err != nil {
		return StudentResponse{}, mapDBError(err, "class not found")
	}
	return toResponse(student), nil
}

func (s *Service) Update(ctx context.Context, claims *auth.Claims, rawID string, req CreateStudentRequest) (StudentResponse, error) {
	if err := requireAdmin(claims); err != nil {
		return StudentResponse{}, err
	}
	id, err := parseUUID(rawID, "student id")
	if err != nil {
		return StudentResponse{}, err
	}
	fullName, classID, err := s.validateInput(ctx, req)
	if err != nil {
		return StudentResponse{}, err
	}

	student, err := s.queries.UpdateStudent(ctx, sqlc.UpdateStudentParams{
		ID:       id,
		FullName: fullName,
		ClassID:  classID,
	})
	if errors.Is(err, pgx.ErrNoRows) {
		return StudentResponse{}, apperr.NotFound("student not found")
	}
	if err != nil {
		return StudentResponse{}, mapDBError(err, "class not found")
	}
	return toResponse(student), nil
}

func (s *Service) Delete(ctx context.Context, claims *auth.Claims, rawID string) error {
	if err := requireAdmin(claims); err != nil {
		return err
	}
	id, err := parseUUID(rawID, "student id")
	if err != nil {
		return err
	}
	rows, err := s.queries.DeleteStudent(ctx, id)
	if err != nil {
		return internalErr(err)
	}
	if rows == 0 {
		return apperr.NotFound("student not found")
	}
	return nil
}

func (s *Service) validateInput(ctx context.Context, req CreateStudentRequest) (string, pgtype.UUID, error) {
	fullName := strings.TrimSpace(req.FullName)
	if fullName == "" {
		return "", pgtype.UUID{}, apperr.BadRequest("full name is required")
	}
	parsedClassID, err := uuid.Parse(strings.TrimSpace(req.ClassID))
	if err != nil {
		return "", pgtype.UUID{}, apperr.BadRequest("invalid class_id")
	}
	classID := pgtype.UUID{Bytes: [16]byte(parsedClassID), Valid: true}

	if _, err := s.queries.GetClass(ctx, classID); errors.Is(err, pgx.ErrNoRows) {
		return "", pgtype.UUID{}, apperr.BadRequest("class not found")
	} else if err != nil {
		return "", pgtype.UUID{}, internalErr(err)
	}
	return fullName, classID, nil
}

func requireAdmin(claims *auth.Claims) error {
	if claims == nil {
		return apperr.Unauthorized("unauthorized")
	}
	if claims.Role != string(sqlc.UserRoleAdmin) {
		return apperr.Forbidden("forbidden")
	}
	return nil
}

func parseUUID(raw, field string) (pgtype.UUID, error) {
	id, err := uuid.Parse(strings.TrimSpace(raw))
	if err != nil {
		return pgtype.UUID{}, apperr.BadRequest("invalid " + field)
	}
	return pgtype.UUID{Bytes: [16]byte(id), Valid: true}, nil
}

func toResponse(student sqlc.Student) StudentResponse {
	return StudentResponse{
		ID:        uuid.UUID(student.ID.Bytes).String(),
		FullName:  student.FullName,
		ClassID:   uuid.UUID(student.ClassID.Bytes).String(),
		CreatedAt: student.CreatedAt.Time.UTC().Format(time.RFC3339),
	}
}

func mapDBError(err error, classMsg string) error {
	var pgErr *pgconn.PgError
	if errors.As(err, &pgErr) && pgErr.Code == "23503" {
		return apperr.BadRequest(classMsg)
	}
	return internalErr(err)
}

func internalErr(err error) error {
	return &apperr.AppError{Status: http.StatusInternalServerError, Message: "server error", Err: err}
}
