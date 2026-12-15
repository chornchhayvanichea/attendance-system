package auth

import (
	"context"

	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
)

// Repository is the auth feature's data access layer.
type Repository interface {
	CreateUser(ctx context.Context, arg sqlc.CreateUserParams) (sqlc.User, error)
	GetUserByLogin(ctx context.Context, login string) (sqlc.User, error)
}

type repository struct {
	queries *sqlc.Queries
}

func NewRepository(q *sqlc.Queries) Repository {
	return &repository{queries: q}
}

func (r *repository) CreateUser(ctx context.Context, arg sqlc.CreateUserParams) (sqlc.User, error) {
	return r.queries.CreateUser(ctx, arg)
}

func (r *repository) GetUserByLogin(ctx context.Context, login string) (sqlc.User, error) {
	return r.queries.GetUserByLogin(ctx, login)
}
