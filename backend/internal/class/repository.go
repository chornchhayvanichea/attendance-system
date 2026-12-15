package class

import (
	"context"

	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/jackc/pgx/v5/pgtype"
)

type Repository interface {
	CreateClass(ctx context.Context, arg sqlc.CreateClassParams) (sqlc.Class, error)
	GetClass(ctx context.Context, id pgtype.UUID) (sqlc.Class, error)
	ListClasses(ctx context.Context) ([]sqlc.Class, error)
	ListClassesByTeacher(ctx context.Context, teacherID pgtype.UUID) ([]sqlc.Class, error)
	UpdateClass(ctx context.Context, arg sqlc.UpdateClassParams) (sqlc.Class, error)
	DeleteClass(ctx context.Context, id pgtype.UUID) (int64, error)
	GetUser(ctx context.Context, id pgtype.UUID) (sqlc.User, error)
}

type repository struct {
	queries *sqlc.Queries
}

func NewRepository(q *sqlc.Queries) Repository {
	return &repository{queries: q}
}

func (r *repository) CreateClass(ctx context.Context, arg sqlc.CreateClassParams) (sqlc.Class, error) {
	return r.queries.CreateClass(ctx, arg)
}

func (r *repository) GetClass(ctx context.Context, id pgtype.UUID) (sqlc.Class, error) {
	return r.queries.GetClass(ctx, id)
}

func (r *repository) ListClasses(ctx context.Context) ([]sqlc.Class, error) {
	return r.queries.ListClasses(ctx)
}

func (r *repository) ListClassesByTeacher(ctx context.Context, teacherID pgtype.UUID) ([]sqlc.Class, error) {
	return r.queries.ListClassesByTeacher(ctx, teacherID)
}

func (r *repository) UpdateClass(ctx context.Context, arg sqlc.UpdateClassParams) (sqlc.Class, error) {
	return r.queries.UpdateClass(ctx, arg)
}

func (r *repository) DeleteClass(ctx context.Context, id pgtype.UUID) (int64, error) {
	return r.queries.DeleteClass(ctx, id)
}

func (r *repository) GetUser(ctx context.Context, id pgtype.UUID) (sqlc.User, error) {
	return r.queries.GetOneUser(ctx, id)
}
