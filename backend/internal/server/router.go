package server

import (
	"github.com/chornchhayvanichea/attendance-system/internal/auth"
	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/chornchhayvanichea/attendance-system/internal/user"
	"github.com/go-chi/chi/v5"
	"github.com/go-chi/chi/v5/middleware"
	"github.com/jackc/pgx/v5/pgxpool"
)

func Router(pool *pgxpool.Pool) chi.Router {
	r := chi.NewRouter()

	queries := sqlc.New(pool)
	userSvc := user.NewUserService(queries)
	authSvc := auth.NewAuthService(queries, nil)

	userH := user.NewHandler(userSvc)
	authH := auth.NewHandler(authSvc)

	r.Use(middleware.Logger)

	r.Post("/register", authH.Register)
	r.Get("/users", userH.GetAll)
	r.Post("/login", authH.Login)
	return r
}
