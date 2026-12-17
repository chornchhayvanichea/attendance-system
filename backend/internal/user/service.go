package user

import (
	"context"
	"errors"
	"net/http"
	"strings"
	"uuid"

	"github.com/chornchhayvanichea/attendance-system/internal/auth"
	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
	"github.com/jackc/pgx/v5"
	"github.com/jackc/pgx/v5/pgconn"
	"github.com/jackc/pgx/v5/pgtype"
)

type UserService struct {
	queries *sqlc.Queries
}

func NewUserService(q *sqlc.Queries) *UserService {
	return &UserService{
		queries: q,
	}
}

func (us *UserService) GetAll(ctx context.Context) ([]UserResponse, error) {
	rows, err := us.queries.GetAllUsers(ctx)
	if err != nil {
		return nil, &apperr.AppError{Status: 500, Message: "server Error", Err: err}
	}
	users := make([]UserResponse, 0, len(rows))

	for _, u := range rows {
		users = append(users, toResponse(u))
	}
	return users, nil
}

func (us *UserService) Update(ctx context.Context, claims *auth.Claims, rawID string, req UpdateUserRequest) (UserResponse, error) {
	if err := requireAdmin(claims); err != nil {
		return UserResponse{}, err
	}
	id, err := parseUUID(rawID)
	if err != nil {
		return UserResponse{}, err
	}
	username := strings.TrimSpace(req.Username)
	email := strings.ToLower(strings.TrimSpace(req.Email))
	fullName := strings.TrimSpace(req.FullName)
	if username == "" || email == "" || fullName == "" {
		return UserResponse{}, apperr.BadRequest("username, email and full name are required")
	}
	u, err := us.queries.UpdateUser(ctx, sqlc.UpdateUserParams{
		ID:       id,
		Username: username,
		Email:    email,
		FullName: fullName,
	})
	if errors.Is(err, pgx.ErrNoRows) {
		return UserResponse{}, apperr.NotFound("user not found")
	}
	if err != nil {
		var pgErr *pgconn.PgError
		if errors.As(err, &pgErr) && pgErr.Code == "23505" {
			return UserResponse{}, apperr.Conflict("username or email already taken")
		}
		return UserResponse{}, internalErr(err)
	}
	return toResponse(u), nil
}

func (us *UserService) Delete(ctx context.Context, claims *auth.Claims, rawID string) error {
	if err := requireAdmin(claims); err != nil {
		return err
	}
	id, err := parseUUID(rawID)
	if err != nil {
		return err
	}
	if claims.Subject == uuid.UUID(id.Bytes).String() {
		return apperr.BadRequest("cannot delete your own account")
	}
	rows, err := us.queries.DeleteUser(ctx, id)
	if err != nil {
		return internalErr(err)
	}
	if rows == 0 {
		return apperr.NotFound("user not found")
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

func parseUUID(raw string) (pgtype.UUID, error) {
	id, err := uuid.Parse(strings.TrimSpace(raw))
	if err != nil {
		return pgtype.UUID{}, apperr.BadRequest("invalid user id")
	}
	return pgtype.UUID{Bytes: [16]byte(id), Valid: true}, nil
}

func toResponse(u sqlc.User) UserResponse {
	return UserResponse{
		ID:       uuid.UUID(u.ID.Bytes).String(),
		Username: u.Username,
		Email:    u.Email,
		FullName: u.FullName,
		Role:     string(u.Role),
	}
}

func internalErr(err error) error {
	return &apperr.AppError{Status: http.StatusInternalServerError, Message: "server error", Err: err}
}
