# Learning Debt

## 2026-12-15 — JWT auth API (auth-backend/feature)

What I built:

- Login endpoint moved to `POST /auth/login`. It checks the password against the bcrypt hash and returns a JWT with the user id (`sub`) and role.
- Auth feature now has handler -> service -> repository layers, all inside `backend/internal/auth/`.
- `RequireAuth` middleware validates a Bearer token and puts the claims (`sub`, `role`) into the request context; `ClaimsFrom(ctx)` reads them.
- Token parsing now requires an expiry and a non-empty user id and role.
- `/register` and `/users` are left in place and marked `dev only, not in MVP`.

Files:

- `backend/internal/auth/repository.go` (new)
- `backend/internal/auth/service.go`
- `backend/internal/auth/token.go`
- `backend/internal/auth/middleware.go` (existing, unchanged logic)
- `backend/internal/auth/middleware_test.go` (new)
- `backend/internal/auth/service_test.go` (new)
- `backend/internal/server/router.go` (route rename, repository wiring, dev-only comments)
- `LEARNING_DEBT.md`

3 concepts to study:

1. **JWT (JSON Web Token):** how the header/payload/signature are built, why HS256 needs a secret on both sides, and why the server must check expiry and signing method when verifying.
2. **Go middleware and `context.Context`:** how `func(http.Handler) http.Handler` wraps a request, how to pass values down the request chain with `context.WithValue`, and why unexported key types avoid collisions.
3. **Repository pattern with interfaces:** why the service depends on the small `Repository` interface instead of `*sqlc.Queries`, and how that lets tests use a fake repository.
