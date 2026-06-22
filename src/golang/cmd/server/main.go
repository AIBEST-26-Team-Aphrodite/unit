package main

import (
	"context"
	"fmt"
	"log"
	"log/slog"
	"net/http"
	"os"
	"os/signal"
	"strconv"
	"syscall"
	"time"

	"github.com/joho/godotenv"
	"github.com/trephy/unit/internal/config"
	"github.com/trephy/unit/internal/database"
	"github.com/trephy/unit/internal/handler"
	"github.com/trephy/unit/internal/kafka_logger"
	"github.com/trephy/unit/internal/multi_log_handler"
	"github.com/trephy/unit/internal/redis"
)

func main() {
	err := godotenv.Load()
	if err != nil {
		log.Println("Notice: No .env file found. Using system environment variables.")
	}

	cfg, err := config.Load()
	if err != nil {
		slog.Error("failed to load config", "error", err)
		os.Exit(1)
	}

	brokers := []string{cfg.KafkaDNS + ":" + strconv.Itoa(cfg.KafkaPort)}
	kafkaHandler := kafka_logger.NewKafkaJSONHandler(brokers, "golang")
	defer kafkaHandler.Close()
	termHandler := slog.NewTextHandler(os.Stdout, &slog.HandlerOptions{
		Level:     slog.LevelInfo,
		AddSource: true,
	})
	combinedHandler := multi_log_handler.NewMultiHandler(kafkaHandler, termHandler)
	logger := slog.New(combinedHandler)
	slog.SetDefault(logger)

	// postgres
	db, err := database.NewPostgresDB(cfg.DatabaseURL)
	if err != nil {
		slog.Error("failed to connect to postgres", "error", err)
		os.Exit(1)
	}
	defer db.Close()

	// redis
	rdb, err := redis.NewRedisClient(cfg.RedisURL)
	if err != nil {
		slog.Error("failed to connect to redis", "error", err)
		os.Exit(1)
	}
	defer rdb.Close()

	// handler & router
	healthHandler := handler.NewHealthHandler(db, rdb)
	router := handler.NewRouter(healthHandler)

	addr := fmt.Sprintf(":%d", cfg.ServerPort)
	srv := &http.Server{
		Addr:              addr,
		Handler:           router,
		ReadHeaderTimeout: 10 * time.Second,
		ReadTimeout:       30 * time.Second,
		WriteTimeout:      30 * time.Second,
		IdleTimeout:       120 * time.Second,
	}

	// graceful shutdown
	quit := make(chan os.Signal, 1)
	signal.Notify(quit, syscall.SIGINT, syscall.SIGTERM)

	go func() {
		slog.Info("starting server", "addr", addr)
		if err := srv.ListenAndServe(); err != nil && err != http.ErrServerClosed {
			slog.Error("server error", "error", err)
			os.Exit(1)
		}
	}()

	sig := <-quit
	slog.Info("shutting down server", "signal", sig.String())

	ctx, cancel := context.WithTimeout(context.Background(), 15*time.Second)
	defer cancel()

	if err := srv.Shutdown(ctx); err != nil {
		slog.Error("forced shutdown", "error", err)
		os.Exit(1)
	}

	slog.Info("server stopped gracefully")
}
