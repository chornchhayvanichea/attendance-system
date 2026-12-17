package auth

import (
	"context"
	"net/http"
	"slices"
	"strings"

	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/httpx"
)

type ctxKey struct{}

func RequireAuth(secret []byte) func(http.Handler) http.Handler {
	return func(next http.Handler) http.Handler {
		return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
			tokenStr, ok := strings.CutPrefix(r.Header.Get("Authorization"), "Bearer ")
			if !ok {
				httpx.WriteError(w, apperr.Unauthorized("missing token"))
				return
			}
			claims, err := ParseToken(secret, tokenStr)
			if err != nil {
				httpx.WriteError(w, apperr.Unauthorized("invalid token"))
				return
			}
			ctx := context.WithValue(r.Context(), ctxKey{}, claims)
			next.ServeHTTP(w, r.WithContext(ctx))
		})
	}
}

func RequireRole(roles ...string) func(http.Handler) http.Handler {
	return func(next http.Handler) http.Handler {
		return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
			claims := ClaimsFrom(r.Context())
			if claims == nil {
				httpx.WriteError(w, apperr.Unauthorized("unauthorized"))
				return
			}
			if !slices.Contains(roles, claims.Role) {
				httpx.WriteError(w, apperr.Forbidden("forbidden"))
				return
			}
			next.ServeHTTP(w, r)
		})
	}
}

func ClaimsFrom(ctx context.Context) *Claims {
	c, _ := ctx.Value(ctxKey{}).(*Claims)
	return c
}
