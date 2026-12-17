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

func TestUpdateDeleteValidation(t *testing.T) {
	svc := NewService(nil)
	admin := &auth.Claims{Role: "admin"}
	teacher := &auth.Claims{Role: "teacher"}

	if _, err := svc.Update(context.Background(), teacher, "01a284cc-d506-7dea-9fc9-728a4d8ce4f0", CreateStudentRequest{FullName: "A", ClassID: "id"}); status(err) != http.StatusForbidden {
		t.Fatalf("teacher update: got %d", status(err))
	}
	if _, err := svc.Update(context.Background(), admin, "bad", CreateStudentRequest{FullName: "A", ClassID: "id"}); status(err) != http.StatusBadRequest {
		t.Fatalf("bad id update: got %d", status(err))
	}
	if _, err := svc.Update(context.Background(), admin, "01a284cc-d506-7dea-9fc9-728a4d8ce4f0", CreateStudentRequest{FullName: " ", ClassID: "id"}); status(err) != http.StatusBadRequest {
		t.Fatalf("blank name update: got %d", status(err))
	}
	if err := svc.Delete(context.Background(), nil, "01a284cc-d506-7dea-9fc9-728a4d8ce4f0"); status(err) != http.StatusUnauthorized {
		t.Fatalf("no claims delete: got %d", status(err))
	}
	if err := svc.Delete(context.Background(), admin, "bad"); status(err) != http.StatusBadRequest {
		t.Fatalf("bad id delete: got %d", status(err))
	}
}
