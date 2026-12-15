package auth

import (
	"net/http"
	"net/http/httptest"
	"testing"
	"time"
	"uuid"

	"github.com/golang-jwt/jwt/v5"
)

func TestRequireAuth(t *testing.T) {
	secret := []byte("01234567890123456789012345678901")
	id := uuid.New()
	token, err := NewToken(secret, id, "teacher")
	if err != nil {
		t.Fatal(err)
	}

	next := http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		claims := ClaimsFrom(r.Context())
		if claims == nil || claims.Subject != id.String() || claims.Role != "teacher" {
			t.Fatalf("unexpected claims: %+v", claims)
		}
		w.WriteHeader(http.StatusOK)
	})
	h := RequireAuth(secret)(next)

	for _, tc := range []struct {
		name   string
		header string
		want   int
	}{
		{"no token", "", http.StatusUnauthorized},
		{"bad token", "Bearer nope", http.StatusUnauthorized},
		{"valid token", "Bearer " + token, http.StatusOK},
	} {
		req := httptest.NewRequest(http.MethodGet, "/users", nil)
		if tc.header != "" {
			req.Header.Set("Authorization", tc.header)
		}
		rec := httptest.NewRecorder()
		h.ServeHTTP(rec, req)
		if rec.Code != tc.want {
			t.Errorf("%s: got %d, want %d", tc.name, rec.Code, tc.want)
		}
	}
}

func TestParseTokenRejectsBadTokens(t *testing.T) {
	secret := []byte("01234567890123456789012345678901")
	expired := jwt.NewWithClaims(jwt.SigningMethodHS256, Claims{
		Role: "teacher",
		RegisteredClaims: jwt.RegisteredClaims{
			Subject:   uuid.New().String(),
			ExpiresAt: jwt.NewNumericDate(time.Now().Add(-time.Minute)),
		},
	})
	s, err := expired.SignedString(secret)
	if err != nil {
		t.Fatal(err)
	}
	if _, err := ParseToken(secret, s); err == nil {
		t.Fatal("expired token accepted")
	}

	noExp := jwt.NewWithClaims(jwt.SigningMethodHS256, Claims{
		Role:             "teacher",
		RegisteredClaims: jwt.RegisteredClaims{Subject: uuid.New().String()},
	})
	s, err = noExp.SignedString(secret)
	if err != nil {
		t.Fatal(err)
	}
	if _, err := ParseToken(secret, s); err == nil {
		t.Fatal("token without expiry accepted")
	}

	otherSecret := []byte("another-secret-012345678901234567890123")
	valid, err := NewToken(secret, uuid.New(), "admin")
	if err != nil {
		t.Fatal(err)
	}
	if _, err := ParseToken(otherSecret, valid); err == nil {
		t.Fatal("token with wrong secret accepted")
	}
}
