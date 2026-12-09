package auth

import (
	"context"
	"errors"
	"strings"

	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
	"github.com/jackc/pgx/v5"
	"github.com/jackc/pgx/v5/pgconn"
)

// Di from sqlc or repository
type AuthService struct {
	queries *sqlc.Queries
	secret  []byte
}

func NewAuthService(q *sqlc.Queries, secret []byte) *AuthService {
	return &AuthService{
		queries: q,
		secret:  secret,
	}
}

func (s *AuthService) Register(ctx context.Context, req RegisterRequest) (UserResponse, error) {
	// create hash
	hash, err := HashPassword(req.Password)
	if err != nil {
		return UserResponse{}, &apperr.AppError{Status: 500, Message: "Server error"}
	}
	// create user
	user, err := s.queries.CreateUser(ctx, sqlc.CreateUserParams{
		Username:     strings.TrimSpace(req.Username),
		PasswordHash: hash,
		Role:         sqlc.UserRoleTeacher,
		Email:        strings.ToLower(strings.TrimSpace(req.Email)),
		FullName:     strings.TrimSpace(req.FullName),
	})
	// handle error
	if err != nil {
		var pgErr *pgconn.PgError
		if errors.As(err, &pgErr) && pgErr.Code == "23505" {
			return UserResponse{}, apperr.Conflict("Username or email already taken.")
		}
		return UserResponse{}, &apperr.AppError{Status: 500, Message: "Server Error"}
	}
	// return
	return UserResponse{
		ID:       user.ID.String(),
		Username: user.Username,
		Email:    user.Email,
		FullName: user.FullName,
		Role:     string(user.Role),
	}, nil
}

func (s *AuthService) Login(ctx context.Context, req LoginRequest) (TokenResponse, error) {
	// query the user to compare
	user, err := s.queries.GetUserByLogin(ctx, strings.TrimSpace(req.Login))
	if errors.Is(err, pgx.ErrNoRows) {
		return TokenResponse{}, apperr.NotFound("this email does not exist.")
	}
	if err != nil {
		return TokenResponse{}, &apperr.AppError{Status: 500, Message: "Server error", Err: err}
	}
	// compare password
	if err != nil || !CheckPassword(user.PasswordHash, req.Password) {
		return TokenResponse{}, apperr.Unauthorized("invalid credentials")
	}

	// generate new token
	token, err := NewToken(s.secret, user.ID.Bytes, string(user.Role))
	if err != nil {
		return TokenResponse{}, &apperr.AppError{Status: 500, Message: "Server error"}
	}

	return TokenResponse{Token: token}, nil
}
