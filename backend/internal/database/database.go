package db

import (
	"context"
	"fmt"

	"github.com/jackc/pgx/v5/pgxpool"
)

// Takes a context and the connection string. Returns the pool, or an error. Callers always check the error first.
func New(ctx context.Context, url string) (*pgxpool.Pool, error) {
	config, err := pgxpool.ParseConfig(url)
	// Step 1: ParseConfig(url)
	// Turns the URL string into a config struct (host, port, user, database). No network involved, which is why it takes no ctx. If the URL is malformed, it fails here.
	if err != nil {
		return nil, fmt.Errorf("parse config: %w", err)
	}
	// Step 2: config.MaxConns = 10
	// The pool will open at most 10 connections at once. Without a limit, a traffic spike could open too many connections and overwhelm Postgres.
	config.MaxConns = 10

	// Step 3: NewWithConfig(ctx, config)
	// Creates the pool from that config. Note it doesn't guarantee the database is reachable, since connections can be opened lazily.
	pool, err := pgxpool.NewWithConfig(ctx, config)
	if err != nil {
		return nil, fmt.Errorf("create pool: %w", err)
	}
	// Step 4: pool.Ping(ctx)
	// Sends a real request to Postgres. If it fails (database down, wrong password), you find out at startup, not on the first user request. pool.Close() cleans up before returning the error, so you don't leak the pool.
	if err := pool.Ping(ctx); err != nil {
		pool.Close()
		return nil, fmt.Errorf("ping db: %w", err)
	}

	return pool, nil
}
