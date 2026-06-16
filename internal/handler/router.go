package handler

import (
	"net/http"

	"github.com/go-chi/chi/v5"
	chimw "github.com/go-chi/chi/v5/middleware"
	"github.com/trephy/unit/internal/middleware"
)

func NewRouter(h *HealthHandler) http.Handler {
	r := chi.NewRouter()

	r.Use(chimw.RequestID)
	r.Use(middleware.Logger)
	r.Use(middleware.Recoverer)
	r.Use(chimw.Heartbeat("/ping"))

	r.Route("/", func(r chi.Router) {
		r.Get("/health", h.Health)
		r.Get("/ready", h.Ready)
	})

	return r
}
