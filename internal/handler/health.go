package handler

import (
	"database/sql"
	"encoding/json"
	"log/slog"
	"net/http"

	goredis "github.com/redis/go-redis/v9"
)

type HealthHandler struct {
	DB  *sql.DB
	RDB *goredis.Client
}

func NewHealthHandler(db *sql.DB, rdb *goredis.Client) *HealthHandler {
	return &HealthHandler{DB: db, RDB: rdb}
}

type healthResponse struct {
	Status   string `json:"status"`
	Database string `json:"database"`
	Redis    string `json:"redis"`
}

func (h *HealthHandler) Health(w http.ResponseWriter, r *http.Request) {
	resp := healthResponse{Status: "ok", Database: "ok", Redis: "ok"}
	statusCode := http.StatusOK

	if err := h.DB.PingContext(r.Context()); err != nil {
		resp.Database = "unavailable"
		statusCode = http.StatusServiceUnavailable
		slog.Warn("database health check failed", "error", err)
	}

	if err := h.RDB.Ping(r.Context()).Err(); err != nil {
		resp.Redis = "unavailable"
		statusCode = http.StatusServiceUnavailable
		slog.Warn("redis health check failed", "error", err)
	}

	if resp.Database != "ok" || resp.Redis != "ok" {
		resp.Status = "degraded"
	}

	writeJSON(w, statusCode, resp)
}

func (h *HealthHandler) Ready(w http.ResponseWriter, r *http.Request) {
	resp := healthResponse{Status: "ok", Database: "ok", Redis: "ok"}

	if err := h.DB.PingContext(r.Context()); err != nil {
		resp.Database = "unavailable"
		resp.Status = "unavailable"
		slog.Warn("readiness check: database failed", "error", err)
		writeJSON(w, http.StatusServiceUnavailable, resp)
		return
	}

	if err := h.RDB.Ping(r.Context()).Err(); err != nil {
		resp.Redis = "unavailable"
		resp.Status = "unavailable"
		slog.Warn("readiness check: redis failed", "error", err)
		writeJSON(w, http.StatusServiceUnavailable, resp)
		return
	}

	writeJSON(w, http.StatusOK, resp)
}

func writeJSON(w http.ResponseWriter, status int, v any) {
	w.Header().Set("Content-Type", "application/json")
	w.WriteHeader(status)
	if err := json.NewEncoder(w).Encode(v); err != nil {
		slog.Error("failed to encode json response", "error", err)
	}
}
