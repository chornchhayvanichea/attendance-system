package class

import (
	"errors"
	"net/http"
	"testing"
	"uuid"

	"github.com/chornchhayvanichea/attendance-system/internal/auth"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
	"github.com/golang-jwt/jwt/v5"
	"github.com/jackc/pgx/v5/pgconn"
	"github.com/jackc/pgx/v5/pgtype"
)

func pgUUID(id uuid.UUID) pgtype.UUID {
	return pgtype.UUID{Bytes: [16]byte(id), Valid: true}
}

func status(err error) int {
	if appErr, ok := err.(*apperr.AppError); ok {
		return appErr.Status
	}
	return 0
}

func TestHelpers(t *testing.T) {
	id := uuid.New()
	parsed, err := parseUUID(" "+id.String()+" ", "class id")
	if err != nil || parsed != pgUUID(id) {
		t.Fatalf("parseUUID got %v, %v", parsed, err)
	}
	if _, err := parseUUID("bad", "class id"); status(err) != http.StatusBadRequest {
		t.Fatalf("expected 400 for bad uuid, got %v", err)
	}
	if _, _, err := normalize(ClassRequest{Name: " ", Grade: "5"}); status(err) != http.StatusBadRequest {
		t.Fatalf("expected 400 for blank name, got %v", err)
	}

	admin := &auth.Claims{Role: "admin", RegisteredClaims: jwt.RegisteredClaims{Subject: id.String()}}
	teacher := &auth.Claims{Role: "teacher", RegisteredClaims: jwt.RegisteredClaims{Subject: id.String()}}
	if status(requireAdmin(teacher)) != http.StatusForbidden {
		t.Fatal("teacher allowed admin action")
	}
	if err := requireAdmin(admin); err != nil {
		t.Fatal(err)
	}
	if got, err := actorID(teacher); err != nil || got != id {
		t.Fatalf("actorID got %v, %v", got, err)
	}
	if _, err := actorID(&auth.Claims{Role: "teacher", RegisteredClaims: jwt.RegisteredClaims{Subject: "bad"}}); status(err) != http.StatusUnauthorized {
		t.Fatalf("expected 401 for bad subject, got %v", err)
	}

	if status(mapDBError(&pgconn.PgError{Code: "23505"})) != http.StatusConflict {
		t.Fatal("unique violation should be 409")
	}
	if status(mapDBError(&pgconn.PgError{Code: "23503"})) != http.StatusBadRequest {
		t.Fatal("foreign key violation should be 400")
	}
	if status(mapDBError(errors.New("boom"))) != http.StatusInternalServerError {
		t.Fatal("other error should be 500")
	}
}
