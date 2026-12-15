package auth

import (
	"context"
	"testing"
	"uuid"

	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/jackc/pgx/v5/pgtype"
)

type fakeRepo struct {
	user sqlc.User
	err  error
}

func (f fakeRepo) CreateUser(context.Context, sqlc.CreateUserParams) (sqlc.User, error) {
	return f.user, f.err
}

func (f fakeRepo) GetUserByLogin(context.Context, string) (sqlc.User, error) {
	return f.user, f.err
}

func TestLogin(t *testing.T) {
	id := uuid.New()
	hash, err := HashPassword("secret123")
	if err != nil {
		t.Fatal(err)
	}
	secret := []byte("01234567890123456789012345678901")
	svc := NewAuthService(fakeRepo{user: sqlc.User{
		ID:           pgtype.UUID{Bytes: id, Valid: true},
		PasswordHash: hash,
		Role:         sqlc.UserRoleTeacher,
	}}, secret)

	res, err := svc.Login(context.Background(), LoginRequest{Login: "teacher", Password: "secret123"})
	if err != nil {
		t.Fatal(err)
	}
	claims, err := ParseToken(secret, res.Token)
	if err != nil {
		t.Fatal(err)
	}
	if claims.Subject != id.String() || claims.Role != "teacher" {
		t.Fatalf("got subject=%q role=%q", claims.Subject, claims.Role)
	}

	res, err = svc.Login(context.Background(), LoginRequest{Login: "teacher", Password: "wrong"})
	if err == nil {
		t.Fatal("wrong password accepted")
	}
	if res.Token != "" {
		t.Fatal("token returned for wrong password")
	}
}
