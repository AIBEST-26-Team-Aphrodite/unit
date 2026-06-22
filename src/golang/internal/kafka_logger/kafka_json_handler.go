package kafka_logger

import (
	"bytes"
	"context"
	"fmt"
	"log/slog"
	"os"
	"runtime"
	"sync"

	"github.com/segmentio/kafka-go"
)

type KafkaJSONHandler struct {
	innerHandler slog.Handler
	kafkaWriter  *kafka.Writer
	bufferPool   *sync.Pool
}

func NewKafkaJSONHandler(brokers []string, topic string) *KafkaJSONHandler {
	writer := &kafka.Writer{
		Addr:                   kafka.TCP(brokers...),
		Topic:                  topic,
		Async:                  true,
		Balancer:               &kafka.LeastBytes{},
		AllowAutoTopicCreation: true,
	}

	pool := &sync.Pool{
		New: func() any {
			return new(bytes.Buffer)
		},
	}

	opts := &slog.HandlerOptions{
		Level:     slog.LevelDebug,
		AddSource: true,
	}

	return &KafkaJSONHandler{
		kafkaWriter:  writer,
		bufferPool:   pool,
		innerHandler: slog.NewJSONHandler(os.Stdout, opts),
	}
}

func (h *KafkaJSONHandler) Enabled(ctx context.Context, level slog.Level) bool {
	return h.innerHandler.Enabled(ctx, level)
}

func (handler *KafkaJSONHandler) Handle(ctx context.Context, record slog.Record) error {
	buffer := handler.bufferPool.Get().(*bytes.Buffer)
	buffer.Reset()
	defer handler.bufferPool.Put(buffer)

	frames := runtime.CallersFrames([]uintptr{record.PC})
	frame, _ := frames.Next()

	record.AddAttrs(
		slog.String("file", frame.File),
		slog.Int("line", frame.Line),
	)
	opts := &slog.HandlerOptions{
		Level: record.Level,
		ReplaceAttr: func(groups []string, attr slog.Attr) slog.Attr {
			if attr.Key == slog.TimeKey {
				// Convert Go's Time object to a Unix millisecond integer
				return slog.Int64("timestamp", attr.Value.Time().UnixMilli())
			}
			return attr
		},
	}

	jsonHandler := slog.NewJSONHandler(buffer, opts)

	if err := jsonHandler.Handle(ctx, record); err != nil {
		return fmt.Errorf("failed to format log: %w", err)
	}

	err := handler.kafkaWriter.WriteMessages(ctx, kafka.Message{Value: buffer.Bytes()})
	if err != nil {
		fmt.Fprintf(os.Stderr, "KAFKA LOG DROP ERROR: %v | Log: %s", err, buffer.String())
		return err
	}

	return nil
}

func (h *KafkaJSONHandler) WithAttrs(attrs []slog.Attr) slog.Handler {
	return &KafkaJSONHandler{
		innerHandler: h.innerHandler.WithAttrs(attrs),
		kafkaWriter:  h.kafkaWriter,
		bufferPool:   h.bufferPool,
	}
}

func (h *KafkaJSONHandler) WithGroup(name string) slog.Handler {
	return &KafkaJSONHandler{
		innerHandler: h.innerHandler.WithGroup(name),
		kafkaWriter:  h.kafkaWriter,
		bufferPool:   h.bufferPool,
	}
}

func (h *KafkaJSONHandler) Close() error {
	return h.kafkaWriter.Close()
}
