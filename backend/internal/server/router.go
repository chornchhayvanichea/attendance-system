package server

import (
	"log"
	"net/http"

	"github.com/chornchhayvanichea/attendance-system/internal/auth"
	"github.com/chornchhayvanichea/attendance-system/internal/class"
	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/config"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/httpx"
	"github.com/chornchhayvanichea/attendance-system/internal/user"
	"github.com/go-chi/chi/v5"
	"github.com/go-chi/chi/v5/middleware"
	"github.com/jackc/pgx/v5/pgxpool"
)

func Router(pool *pgxpool.Pool) chi.Router {
	r := chi.NewRouter()
	cfg, err := config.Load()
	if err != nil {
		log.Fatal(err)
	}

	queries := sqlc.New(pool)
	userSvc := user.NewUserService(queries)
	authRepo := auth.NewRepository(queries)
	authSvc := auth.NewAuthService(authRepo, cfg.JWTSecret)
	classRepo := class.NewRepository(queries)
	classSvc := class.NewService(classRepo)

	userH := user.NewHandler(userSvc)
	authH := auth.NewHandler(authSvc)
	classH := class.NewHandler(classSvc)

	r.Use(middleware.Logger)
	r.Use(middleware.Recoverer)
	r.NotFound(func(w http.ResponseWriter, r *http.Request) {
		httpx.WriteError(w, apperr.NotFound("route not found"))
	})
	r.MethodNotAllowed(func(w http.ResponseWriter, r *http.Request) {
		httpx.WriteError(w, &apperr.AppError{
			Status:  http.StatusMethodNotAllowed,
			Message: "method not allowed",
		})
	})

	// dev only, not in MVP
	r.Post("/register", authH.Register)

	r.Post("/auth/login", authH.Login)

	r.Group(func(r chi.Router) {
		r.Use(auth.RequireAuth(cfg.JWTSecret))
		// dev only, not in MVP
		r.Get("/users", userH.GetAll)

		r.Get("/classes", classH.List)
		r.Post("/classes", classH.Create)
		r.Get("/classes/{id}", classH.Get)
		r.Put("/classes/{id}", classH.Update)
		r.Delete("/classes/{id}", classH.Delete)
	})
	return r
}
