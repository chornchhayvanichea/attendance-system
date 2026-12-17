package server

import (
	"log"
	"net/http"

	"github.com/chornchhayvanichea/attendance-system/internal/attendance"
	"github.com/chornchhayvanichea/attendance-system/internal/auth"
	"github.com/chornchhayvanichea/attendance-system/internal/class"
	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/chornchhayvanichea/attendance-system/internal/overview"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/config"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/httpx"
	"github.com/chornchhayvanichea/attendance-system/internal/report"
	"github.com/chornchhayvanichea/attendance-system/internal/student"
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
	authSvc := auth.NewAuthService(queries, cfg.JWTSecret)
	classSvc := class.NewService(queries)
	studentSvc := student.NewService(queries)
	attendanceSvc := attendance.NewService(queries)
	overviewSvc := overview.NewService(queries)
	reportSvc := report.NewService(queries)

	userH := user.NewHandler(userSvc)
	authH := auth.NewHandler(authSvc)
	classH := class.NewHandler(classSvc)
	studentH := student.NewHandler(studentSvc)
	attendanceH := attendance.NewHandler(attendanceSvc)
	overviewH := overview.NewHandler(overviewSvc)
	reportH := report.NewHandler(reportSvc)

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

	r.Post("/auth/login", authH.Login)

	r.Group(func(r chi.Router) {
		r.Use(auth.RequireAuth(cfg.JWTSecret))
		//admin + teacher
		r.Group(func(r chi.Router) {
			r.Use(auth.RequireRole("admin", "teacher"))
			r.Get("/classes", classH.List)
			r.Get("/classes/{id}", classH.Get)
			r.Get("/classes/{id}/students", attendanceH.Roster)
			r.Post("/classes/{id}/attendance", attendanceH.Save)
			r.Get("/overview", overviewH.List)
			r.Get("/reports/attendance", reportH.Attendance)
		})

		// admin only
		r.Group(func(r chi.Router) {
			r.Use(auth.RequireRole("admin"))
			r.Post("/users", authH.Register)
			r.Get("/users", userH.GetAll)
			r.Put("/users/{id}", userH.Update)
			r.Delete("/users/{id}", userH.Delete)
			r.Post("/classes", classH.Create)
			r.Put("/classes/{id}", classH.Update)
			r.Delete("/classes/{id}", classH.Delete)
			r.Post("/students", studentH.Create)
			r.Put("/students/{id}", studentH.Update)
			r.Delete("/students/{id}", studentH.Delete)
		})
	})
	return r
}
