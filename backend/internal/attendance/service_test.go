package attendance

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

func TestValidation(t *testing.T) {
	svc := NewService(nil)
	admin := &auth.Claims{Role: "admin", Subject: "01a284cc-d506-7dea-9fc9-728a4d8ce4f0"}
	teacher := &auth.Claims{Role: "teacher", Subject: "01a284cc-d506-7dea-9fc9-728a4d8ce4f0"}
	valid := &auth.Claims{Role: "admin", Subject: "01a284cc-d506-7dea-9fc9-728a4d8ce4f0"}

	tests := []struct {
		name string
		call func() error
		want int
	}{
		{"roster no claims", func() error {
			_, err := svc.Roster(context.Background(), nil, "id", "2026-12-18")
			return err
		}, http.StatusUnauthorized},
		{"roster bad role", func() error {
			_, err := svc.Roster(context.Background(), &auth.Claims{Role: "student"}, "id", "2026-12-18")
			return err
		}, http.StatusForbidden},
		{"roster bad class id", func() error {
			_, err := svc.Roster(context.Background(), valid, "bad", "2026-12-18")
			return err
		}, http.StatusBadRequest},
		{"save no claims", func() error {
			_, err := svc.Save(context.Background(), nil, "id", SaveRequest{})
			return err
		}, http.StatusUnauthorized},
		{"save bad class id", func() error {
			_, err := svc.Save(context.Background(), admin, "bad", SaveRequest{Date: "2026-12-18"})
			return err
		}, http.StatusBadRequest},
		{"save teacher bad class id", func() error {
			_, err := svc.Save(context.Background(), teacher, "bad", SaveRequest{Date: "2026-12-18"})
			return err
		}, http.StatusBadRequest},
	}

	for _, tc := range tests {
		t.Run(tc.name, func(t *testing.T) {
			if got := status(tc.call()); got != tc.want {
				t.Fatalf("got status %d, want %d", got, tc.want)
			}
		})
	}
}

func TestParseHelpers(t *testing.T) {
	if _, err := parseDate("2026-12-18"); err != nil {
		t.Fatalf("valid date rejected: %v", err)
	}
	if got := status(parseDateErr("12/18/2026")); got != http.StatusBadRequest {
		t.Fatalf("bad date status %d, want 400", got)
	}
	for _, s := range []string{"present", "absent", "late"} {
		if _, ok := parseStatus(s); !ok {
			t.Fatalf("valid status %q rejected", s)
		}
	}
	if _, ok := parseStatus("excused"); ok {
		t.Fatal("invalid status accepted")
	}
}

func parseDateErr(raw string) error {
	_, err := parseDate(raw)
	return err
}
