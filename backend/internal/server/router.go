package server

import (
	"fmt"
	"net/http"

	"github.com/go-chi/chi/v5"
	"github.com/go-chi/chi/v5/middleware"
	"github.com/jackc/pgx/v5/pgxpool"
)

func Router(pool *pgxpool.Pool) chi.Router {
	r := chi.NewRouter()
	r.Use(middleware.Logger)
	r.Get("/", testhello)
	return r
}

func testhello(w http.ResponseWriter, req *http.Request) {
	fmt.Fprintln(w, "hello world")
}
