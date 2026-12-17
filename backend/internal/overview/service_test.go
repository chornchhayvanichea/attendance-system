package overview

import (
	"context"
	"net/http"
	"testing"

	"github.com/chornchhayvanichea/attendance-system/internal/auth"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
)

func status(err error) int {
	if appErr, ok := err.(*apperr.AppError); ok {
		return appErr.Status
	}
	return 0
}

func TestListValidation(t *testing.T) {
	svc := NewService(nil)
	admin := &auth.Claims{Role: "admin", Subject: "01a284cc-d506-7dea-9fc9-728a4d8ce4f0"}
	other := &auth.Claims{Role: "student"}

	tests := []struct {
		name   string
		claims *auth.Claims
		date   string
		want   int
	}{
		{"no claims", nil, "2026-12-18", http.StatusUnauthorized},
		{"bad role", other, "2026-12-18", http.StatusForbidden},
		{"bad date", admin, "12/18/2026", http.StatusBadRequest},
	}
	for _, tc := range tests {
		t.Run(tc.name, func(t *testing.T) {
			_, err := svc.List(context.Background(), tc.claims, tc.date)
			if got := status(err); got != tc.want {
				t.Fatalf("got status %d, want %d (%v)", got, tc.want, err)
			}
		})
	}
}
