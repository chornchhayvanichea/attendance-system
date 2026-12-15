package class

import (
	"context"
	"net/http"
	"testing"
	"uuid"

	"github.com/chornchhayvanichea/attendance-system/internal/auth"
	"github.com/chornchhayvanichea/attendance-system/internal/database/sqlc"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/apperr"
	"github.com/golang-jwt/jwt/v5"
	"github.com/jackc/pgx/v5"
	"github.com/jackc/pgx/v5/pgtype"
)

type fakeRepo struct {
	classes       []sqlc.Class
	class         sqlc.Class
	user          sqlc.User
	listByTeacher pgtype.UUID
	deleted       pgtype.UUID
}

func (f *fakeRepo) CreateClass(context.Context, sqlc.CreateClassParams) (sqlc.Class, error) {
	return f.class, nil
}
func (f *fakeRepo) GetClass(context.Context, pgtype.UUID) (sqlc.Class, error) {
	if f.class.ID.Valid {
		return f.class, nil
	}
	return sqlc.Class{}, pgx.ErrNoRows
}
func (f *fakeRepo) ListClasses(context.Context) ([]sqlc.Class, error) {
	return f.classes, nil
}
func (f *fakeRepo) ListClassesByTeacher(_ context.Context, id pgtype.UUID) ([]sqlc.Class, error) {
	f.listByTeacher = id
	return f.classes, nil
}
func (f *fakeRepo) UpdateClass(context.Context, sqlc.UpdateClassParams) (sqlc.Class, error) {
	return f.class, nil
}
func (f *fakeRepo) DeleteClass(_ context.Context, id pgtype.UUID) (int64, error) {
	f.deleted = id
	return 1, nil
}
func (f *fakeRepo) GetUser(context.Context, pgtype.UUID) (sqlc.User, error) {
	return f.user, nil
}

func pgUUID(id uuid.UUID) pgtype.UUID { return pgtype.UUID{Bytes: [16]byte(id), Valid: true} }

func jwtClaims(id uuid.UUID) jwt.RegisteredClaims {
	return jwt.RegisteredClaims{Subject: id.String()}
}

func status(err error) int {
	if appErr, ok := err.(*apperr.AppError); ok {
		return appErr.Status
	}
	return 0
}

func TestClassRolesAndCRUD(t *testing.T) {
	ctx := context.Background()
	teacherID := uuid.New()
	otherID := uuid.New()
	classID := uuid.New()
	repo := &fakeRepo{
		class: sqlc.Class{ID: pgUUID(classID), Name: "Grade 10A", Grade: "10A", TeacherID: pgUUID(teacherID)},
		classes: []sqlc.Class{
			{ID: pgUUID(classID), Name: "Grade 10A", Grade: "10A", TeacherID: pgUUID(teacherID)},
		},
		user: sqlc.User{ID: pgUUID(teacherID), Role: sqlc.UserRoleTeacher},
	}
	svc := NewService(repo)
	admin := &auth.Claims{Role: "admin", RegisteredClaims: jwtClaims(otherID)}
	teacher := &auth.Claims{Role: "teacher", RegisteredClaims: jwtClaims(teacherID)}
	otherTeacher := &auth.Claims{Role: "teacher", RegisteredClaims: jwtClaims(otherID)}

	if _, err := svc.List(ctx, teacher); err != nil {
		t.Fatal(err)
	}
	if repo.listByTeacher != pgUUID(teacherID) {
		t.Fatal("teacher list did not filter by teacher id")
	}
	if _, err := svc.Get(ctx, teacher, classID.String()); err != nil {
		t.Fatal(err)
	}
	if _, err := svc.Get(ctx, otherTeacher, classID.String()); status(err) != http.StatusForbidden {
		t.Fatalf("expected 403 for other teacher's class, got %v", err)
	}
	if err := svc.Delete(ctx, teacher, classID.String()); status(err) != http.StatusForbidden {
		t.Fatalf("expected 403 for teacher delete, got %v", err)
	}
	tid := teacherID.String()
	if res, err := svc.Create(ctx, admin, ClassRequest{Name: " Grade 10A ", Grade: " 10A ", TeacherID: &tid}); err != nil {
		t.Fatal(err)
	} else if res.Name != "Grade 10A" || res.Grade != "10A" || res.TeacherID == nil {
		t.Fatalf("unexpected create response: %+v", res)
	}
	if _, err := svc.Update(ctx, admin, classID.String(), ClassRequest{Name: "Grade 10A", Grade: "10A"}); err != nil {
		t.Fatal(err)
	}
	if err := svc.Delete(ctx, admin, classID.String()); err != nil {
		t.Fatal(err)
	}
	if repo.deleted != pgUUID(classID) {
		t.Fatal("delete did not use class id")
	}
	if _, err := svc.Get(ctx, admin, "not-a-uuid"); status(err) != http.StatusBadRequest {
		t.Fatalf("expected 400 for bad id, got %v", err)
	}
}
