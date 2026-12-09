package user

import (
	"context"

	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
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
		users = append(users, UserResponse{
			ID:       u.ID.String(),
			Username: u.Username,
			Email:    u.Email,
			FullName: u.FullName,
			Role:     string(u.Role),
		})
	}
	return users, nil
}
