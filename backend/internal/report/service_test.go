package report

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

func TestAttendanceValidation(t *testing.T) {
	svc := NewService(nil)
	admin := &auth.Claims{Role: "admin", Subject: "01a284cc-d506-7dea-9fc9-728a4d8ce4f0"}
	other := &auth.Claims{Role: "student"}
	classID := "01a27a83-9667-7e96-9dbf-ade24f839820"

	tests := []struct {
		name    string
		claims  *auth.Claims
		classID string
		from    string
		to      string
		want    int
	}{
		{"no claims", nil, classID, "2026-12-01", "2026-12-18", http.StatusUnauthorized},
		{"bad role", other, classID, "2026-12-01", "2026-12-18", http.StatusForbidden},
		{"bad class id", admin, "nope", "2026-12-01", "2026-12-18", http.StatusBadRequest},
		{"bad from", admin, classID, "12/01/2026", "2026-12-18", http.StatusBadRequest},
		{"bad to", admin, classID, "2026-12-01", "bad", http.StatusBadRequest},
		{"to before from", admin, classID, "2026-12-18", "2026-12-01", http.StatusBadRequest},
	}
	for _, tc := range tests {
		t.Run(tc.name, func(t *testing.T) {
			_, err := svc.Attendance(context.Background(), tc.claims, tc.classID, tc.from, tc.to)
			if got := status(err); got != tc.want {
				t.Fatalf("got status %d, want %d (%v)", got, tc.want, err)
			}
		})
	}
}
