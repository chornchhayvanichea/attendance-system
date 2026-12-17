package user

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

func TestUpdateDeleteValidation(t *testing.T) {
	svc := NewUserService(nil)
	adminID := "01a284cc-d506-7dea-9fc9-728a4d8ce4f0"
	admin := &auth.Claims{Role: "admin", Subject: adminID}
	teacher := &auth.Claims{Role: "teacher", Subject: adminID}
	valid := UpdateUserRequest{Username: "dara", Email: "dara@school.edu", FullName: "Ms. Dara"}

	if _, err := svc.Update(context.Background(), teacher, adminID, valid); status(err) != http.StatusForbidden {
		t.Fatalf("teacher update: got %d", status(err))
	}
	if _, err := svc.Update(context.Background(), admin, "bad", valid); status(err) != http.StatusBadRequest {
		t.Fatalf("bad id update: got %d", status(err))
	}
	if _, err := svc.Update(context.Background(), admin, adminID, UpdateUserRequest{Username: "dara", Email: "dara@school.edu", FullName: " "}); status(err) != http.StatusBadRequest {
		t.Fatalf("blank full name update: got %d", status(err))
	}
	if err := svc.Delete(context.Background(), nil, adminID); status(err) != http.StatusUnauthorized {
		t.Fatalf("no claims delete: got %d", status(err))
	}
	if err := svc.Delete(context.Background(), admin, "bad"); status(err) != http.StatusBadRequest {
		t.Fatalf("bad id delete: got %d", status(err))
	}
	if err := svc.Delete(context.Background(), admin, adminID); status(err) != http.StatusBadRequest {
		t.Fatalf("self delete: got %d", status(err))
	}
}
