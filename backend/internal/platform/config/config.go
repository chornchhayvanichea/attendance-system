package config

import (
	"errors"
	"fmt"
	"net/url"
	"os"
)

type Config struct {
	Port        string
	DatabaseURL string
	JWTSecret   []byte
}

func getEnv(key, fallback string) string {
	if v := os.Getenv(key); v != "" {
		return v
	}
	return fallback
}

func Load() (*Config, error) {
	dbURL := os.Getenv("DATABASE_URL")
	if dbURL == "" {
		user := os.Getenv("POSTGRES_USER")
		pass := os.Getenv("POSTGRES_PASSWORD")
		name := os.Getenv("POSTGRES_DB")
		if user == "" || pass == "" || name == "" {
			return nil, fmt.Errorf("POSTGRES_USER, POSTGRES_PASSWORD and POSTGRES_DB are required")
		}

		u := url.URL{
			Scheme:   "postgres",
			User:     url.UserPassword(user, pass),
			Host:     fmt.Sprintf("%s:%s", getEnv("POSTGRES_HOST", "localhost"), getEnv("POSTGRES_PORT", "5432")),
			Path:     name,
			RawQuery: "sslmode=disable",
		}
		dbURL = u.String()
	}

	secret := os.Getenv("JWT_SECRET")
	if len(secret) < 32 {
		return nil, errors.New("JWT_SECRET must be at least 32 characters")
	}
	return &Config{
		Port:        getEnv("APP_PORT", "8080"),
		DatabaseURL: dbURL,
		JWTSecret:   []byte(secret),
	}, nil
}
