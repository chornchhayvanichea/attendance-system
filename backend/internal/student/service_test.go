package student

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

func TestCreateValidation(t *testing.T) {
	svc := NewService(nil)
	admin := &auth.Claims{Role: "admin"}
	teacher := &auth.Claims{Role: "teacher"}

	tests := []struct {
		name   string
		claims *auth.Claims
		req    CreateStudentRequest
		want   int
	}{
		{"no claims", nil, CreateStudentRequest{FullName: "Olivia Parker", ClassID: "id"}, http.StatusUnauthorized},
		{"teacher", teacher, CreateStudentRequest{FullName: "Olivia Parker", ClassID: "id"}, http.StatusForbidden},
		{"blank name", admin, CreateStudentRequest{FullName: "  ", ClassID: "id"}, http.StatusBadRequest},
		{"bad class id", admin, CreateStudentRequest{FullName: "Olivia Parker", ClassID: "bad"}, http.StatusBadRequest},
	}

	for _, tc := range tests {
		t.Run(tc.name, func(t *testing.T) {
			_, err := svc.Create(context.Background(), tc.claims, tc.req)
			if got := status(err); got != tc.want {
				t.Fatalf("got status %d, want %d (%v)", got, tc.want, err)
			}
		})
	}
}
