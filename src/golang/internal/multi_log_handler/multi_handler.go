package multi_log_handler

import (
	"context"
	"log/slog"
)

type MultiHandler struct {
	handlers []slog.Handler
}

func NewMultiHandler(handlers ...slog.Handler) *MultiHandler {
	return &MultiHandler{handlers: handlers}
}

func (m *MultiHandler) Enabled(ctx context.Context, level slog.Level) bool {
	for _, h := range m.handlers {
		if h.Enabled(ctx, level) {
			return true
		}
	}
	return false
}

func (m *MultiHandler) Handle(ctx context.Context, r slog.Record) error {
	for _, h := range m.handlers {
		if h.Enabled(ctx, r.Level) {
			_ = h.Handle(ctx, r) // Clone/Handle errors internally if you wish
		}
	}
	return nil
}

func (m *MultiHandler) WithAttrs(attrs []slog.Attr) slog.Handler {
	nextHandlers := make([]slog.Handler, len(m.handlers))
	for i, h := range m.handlers {
		nextHandlers[i] = h.WithAttrs(attrs)
	}
	return &MultiHandler{handlers: nextHandlers}
}

func (m *MultiHandler) WithGroup(name string) slog.Handler {
	nextHandlers := make([]slog.Handler, len(m.handlers))
	for i, h := range m.handlers {
		nextHandlers[i] = h.WithGroup(name)
	}
	return &MultiHandler{handlers: nextHandlers}
}
