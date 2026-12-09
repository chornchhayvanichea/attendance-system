package main

import (
	"context"
	"fmt"
	"log"
	"net/http"

	"github.com/chornchhayvanichea/attendance-system/internal/database"
	"github.com/chornchhayvanichea/attendance-system/internal/platform/config"
	"github.com/chornchhayvanichea/attendance-system/internal/server"
)

func main() {
	// register configs
	cfg, err := config.Load()
	if err != nil {
		log.Fatal(err)
	}
	ctx := context.Background()

	// define context for pool
	pool, err := db.New(ctx, cfg.DatabaseURL)
	if err != nil {
		log.Fatal(err)
	}
	defer pool.Close()

	// register routes
	router := server.Router(pool)
	fmt.Println("Server running at Port :" + cfg.Port)

	// serve the http server
	if err := http.ListenAndServe(":"+cfg.Port, router); err != nil {
		log.Fatal(err)
	}
}
