.PHONY: install migrate-up migrate-down migrate-force migrate-status mod migrate-create

install:
	go get github.com/go-chi/chi/v5 github.com/jackc/pgx/v5 github.com/go-playground/validator/v10

migrate-up:
	migrate -database "$$DATABASE_URL" -path db/migrations up

migrate-force:
	migrate -database "$$DATABASE_URL" -path db/migrations force $(n)

migrate-down:
	migrate -database "$$DATABASE_URL" -path db/migrations down $(or $(n),1)

migrate-status:
	migrate -database "$$DATABASE_URL" -path db/migrations version

migrate-create:
	@test -n "$(name)" || (echo "usage: make migrate-create name=create_students" && exit 1)
	migrate create -ext sql -dir db/migrations -seq $(name)

OLD := $(shell go list -m)

mod:
	@test -n "$(NEW)" || (echo "usage: make mod NEW=github.com/you/newname" && exit 1)
	go mod edit -module $(NEW)
	grep -rIl --include='*.go' '"$(OLD)/' . | xargs sed -i 's#"$(OLD)/#"$(NEW)/#g'
	sqlc generate
	go mod tidy
	go build ./...
