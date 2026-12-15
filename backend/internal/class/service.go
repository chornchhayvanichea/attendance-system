package class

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

func (s *Service) List(ctx context.Context, claims *auth.Claims) ([]ClassResponse, error) {
	if claims == nil {
		return nil, apperr.Unauthorized("unauthorized")
	}

	var rows []sqlc.Class
	var err error
	switch claims.Role {
	case string(sqlc.UserRoleAdmin):
		rows, err = s.queries.ListClasses(ctx)
	case string(sqlc.UserRoleTeacher):
		id, parseErr := actorID(claims)
		if parseErr != nil {
			return nil, parseErr
		}
		rows, err = s.queries.ListClassesByTeacher(ctx, toPgUUID(id))
	default:
		return nil, apperr.Forbidden("forbidden")
	}
	if err != nil {
		return nil, internalErr(err)
	}

	res := make([]ClassResponse, 0, len(rows))
	for _, c := range rows {
		res = append(res, toResponse(c))
	}
	return res, nil
}

func (s *Service) Get(ctx context.Context, claims *auth.Claims, rawID string) (ClassResponse, error) {
	if err := requireReadRole(claims); err != nil {
		return ClassResponse{}, err
	}
	id, err := parseUUID(rawID, "class id")
	if err != nil {
		return ClassResponse{}, err
	}
	c, err := s.queries.GetClass(ctx, id)
	if errors.Is(err, pgx.ErrNoRows) {
		return ClassResponse{}, apperr.NotFound("class not found")
	}
	if err != nil {
		return ClassResponse{}, internalErr(err)
	}

	if claims.Role == string(sqlc.UserRoleTeacher) {
		uid, err := actorID(claims)
		if err != nil {
			return ClassResponse{}, err
		}
		if !c.TeacherID.Valid || c.TeacherID.Bytes != [16]byte(uid) {
			return ClassResponse{}, apperr.Forbidden("you can only view your own classes")
		}
	}
	return toResponse(c), nil
}

func (s *Service) Create(ctx context.Context, claims *auth.Claims, req ClassRequest) (ClassResponse, error) {
	if err := requireAdmin(claims); err != nil {
		return ClassResponse{}, err
	}
	name, grade, err := normalize(req)
	if err != nil {
		return ClassResponse{}, err
	}
	teacherID, err := s.resolveTeacher(ctx, req.TeacherID)
	if err != nil {
		return ClassResponse{}, err
	}
	c, err := s.queries.CreateClass(ctx, sqlc.CreateClassParams{
		Name:      name,
		Grade:     grade,
		TeacherID: teacherID,
	})
	if err != nil {
		return ClassResponse{}, mapDBError(err)
	}
	return toResponse(c), nil
}

func (s *Service) Update(ctx context.Context, claims *auth.Claims, rawID string, req ClassRequest) (ClassResponse, error) {
	if err := requireAdmin(claims); err != nil {
		return ClassResponse{}, err
	}
	id, err := parseUUID(rawID, "class id")
	if err != nil {
		return ClassResponse{}, err
	}
	name, grade, err := normalize(req)
	if err != nil {
		return ClassResponse{}, err
	}
	teacherID, err := s.resolveTeacher(ctx, req.TeacherID)
	if err != nil {
		return ClassResponse{}, err
	}
	c, err := s.queries.UpdateClass(ctx, sqlc.UpdateClassParams{
		ID:        id,
		Name:      name,
		Grade:     grade,
		TeacherID: teacherID,
	})
	if errors.Is(err, pgx.ErrNoRows) {
		return ClassResponse{}, apperr.NotFound("class not found")
	}
	if err != nil {
		return ClassResponse{}, mapDBError(err)
	}
	return toResponse(c), nil
}

func (s *Service) Delete(ctx context.Context, claims *auth.Claims, rawID string) error {
	if err := requireAdmin(claims); err != nil {
		return err
	}
	id, err := parseUUID(rawID, "class id")
	if err != nil {
		return err
	}
	rows, err := s.queries.DeleteClass(ctx, id)
	if err != nil {
		return mapDBError(err)
	}
	if rows == 0 {
		return apperr.NotFound("class not found")
	}
	return nil
}

func (s *Service) resolveTeacher(ctx context.Context, raw *string) (pgtype.UUID, error) {
	if raw == nil || strings.TrimSpace(*raw) == "" {
		return pgtype.UUID{}, nil
	}
	id, err := parseUUID(*raw, "teacher_id")
	if err != nil {
		return pgtype.UUID{}, err
	}
	user, err := s.queries.GetOneUser(ctx, id)
	if errors.Is(err, pgx.ErrNoRows) {
		return pgtype.UUID{}, apperr.BadRequest("teacher not found")
	}
	if err != nil {
		return pgtype.UUID{}, internalErr(err)
	}
	if user.Role != sqlc.UserRoleTeacher {
		return pgtype.UUID{}, apperr.BadRequest("teacher_id must be a teacher")
	}
	return id, nil
}

func normalize(req ClassRequest) (string, string, error) {
	name := strings.TrimSpace(req.Name)
	grade := strings.TrimSpace(req.Grade)
	if name == "" || grade == "" {
		return "", "", apperr.BadRequest("name and grade are required")
	}
	return name, grade, nil
}

func requireReadRole(claims *auth.Claims) error {
	if claims == nil {
		return apperr.Unauthorized("unauthorized")
	}
	if claims.Role != string(sqlc.UserRoleAdmin) && claims.Role != string(sqlc.UserRoleTeacher) {
		return apperr.Forbidden("forbidden")
	}
	return nil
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

func actorID(claims *auth.Claims) (uuid.UUID, error) {
	if claims == nil {
		return uuid.UUID{}, apperr.Unauthorized("unauthorized")
	}
	id, err := uuid.Parse(claims.Subject)
	if err != nil {
		return uuid.UUID{}, apperr.Unauthorized("invalid token")
	}
	return id, nil
}

func parseUUID(raw, field string) (pgtype.UUID, error) {
	id, err := uuid.Parse(strings.TrimSpace(raw))
	if err != nil {
		return pgtype.UUID{}, apperr.BadRequest("invalid " + field)
	}
	return toPgUUID(id), nil
}

func toPgUUID(id uuid.UUID) pgtype.UUID {
	return pgtype.UUID{Bytes: [16]byte(id), Valid: true}
}

func toResponse(c sqlc.Class) ClassResponse {
	res := ClassResponse{
		ID:        uuid.UUID(c.ID.Bytes).String(),
		Name:      c.Name,
		Grade:     c.Grade,
		CreatedAt: formatTime(c.CreatedAt),
		UpdatedAt: formatTime(c.UpdatedAt),
	}
	if c.TeacherID.Valid {
		tid := uuid.UUID(c.TeacherID.Bytes).String()
		res.TeacherID = &tid
	}
	return res
}

func formatTime(t pgtype.Timestamptz) string {
	if !t.Valid {
		return ""
	}
	return t.Time.UTC().Format(time.RFC3339)
}

func mapDBError(err error) error {
	var pgErr *pgconn.PgError
	if errors.As(err, &pgErr) {
		switch pgErr.Code {
		case "23505":
			return apperr.Conflict("class name already exists")
		case "23503":
			return apperr.BadRequest("teacher not found")
		}
	}
	return internalErr(err)
}

func internalErr(err error) error {
	return &apperr.AppError{Status: http.StatusInternalServerError, Message: "server error", Err: err}
}
