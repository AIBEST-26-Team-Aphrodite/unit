.PHONY: all run build docker-up docker-down migrate test lint tidy deps clean

all: build

# run the server locally (requires postgres + redis running)
run:
	go run ./cmd/server

# build the binary
build:
	go build -o bin/server ./cmd/server

# start infrastructure services
docker-up:
	docker compose up -d

# stop infrastructure services
docker-down:
	docker compose down

# apply migrations manually (if not running via the server)
migrate:
	go run ./cmd/server

# run tests
test:
	go test ./... -v -count=1

# run linter (requires golangci-lint)
lint:
	golangci-lint run ./...

# tidy go modules
tidy:
	go mod tidy
	go mod verify

# download dependencies
deps:
	go mod download

# clean build artifacts
clean:
	rm -rf bin/ tmp/
