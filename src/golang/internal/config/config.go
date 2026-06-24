package config

import (
	"os"
	"strconv"
)

type Config struct {
	ServerPort  int
	DatabaseURL string
	RedisURL    string

	SQLXOffline           bool
	RustLog               string
	UnitAuthPort          int
	UnitAuthBindAddress   string
	UnitAuthDNS           string
	PostgresUser          string
	PostgresPassword      string
	PostgresDB            string
	DBBindAddress         string
	DBDns                 string
	DBPort                int
	PoolMaxConn           int
	KafkaBindAddress      string
	KafkaPort             int
	KafkaDNS              string
	KafkaMessageTimeoutMs int
}

func Load() (*Config, error) {
	cfg := &Config{
		ServerPort:            8080,
		DatabaseURL:           "postgresql://unit:unit@localhost:5432/unit?sslmode=disable",
		RedisURL:              "redis://localhost:6379/0",
		SQLXOffline:           false,
		RustLog:               "debug",
		UnitAuthPort:          6565,
		UnitAuthBindAddress:   "0.0.0.0",
		UnitAuthDNS:           "localhost",
		PostgresUser:          "unit",
		PostgresPassword:      "unit",
		PostgresDB:            "unit",
		DBBindAddress:         "0.0.0.0",
		DBDns:                 "localhost",
		DBPort:                5432,
		PoolMaxConn:           25,
		KafkaBindAddress:      "0.0.0.0",
		KafkaPort:             9092,
		KafkaDNS:              "localhost",
		KafkaMessageTimeoutMs: 5000,
	}

	var err error

	// Parse original fields
	cfg.ServerPort, err = getEnvInt("SERVER_PORT", cfg.ServerPort)
	if err != nil {
		return nil, err
	}
	cfg.DatabaseURL = getEnvString("DATABASE_URL", cfg.DatabaseURL)
	cfg.RedisURL = getEnvString("REDIS_URL", cfg.RedisURL)

	// Parse new fields
	cfg.SQLXOffline, err = getEnvBool("SQLX_OFFLINE", cfg.SQLXOffline)
	if err != nil {
		return nil, err
	}

	cfg.RustLog = getEnvString("RUST_LOG", cfg.RustLog)

	cfg.UnitAuthPort, err = getEnvInt("UNIT_AUTH_PORT", cfg.UnitAuthPort)
	if err != nil {
		return nil, err
	}
	cfg.UnitAuthBindAddress = getEnvString("UNIT_AUTH_BIND_ADDRESS", cfg.UnitAuthBindAddress)
	cfg.UnitAuthDNS = getEnvString("UNIT_AUTH_DNS", cfg.UnitAuthDNS)

	cfg.PostgresUser = getEnvString("POSTGRES_USER", cfg.PostgresUser)
	cfg.PostgresPassword = getEnvString("POSTGRES_PASSWORD", cfg.PostgresPassword)
	cfg.PostgresDB = getEnvString("POSTGRES_DB", cfg.PostgresDB)

	cfg.DBBindAddress = getEnvString("DB_BIND_ADDRESS", cfg.DBBindAddress)
	cfg.DBDns = getEnvString("DB_DNS", cfg.DBDns)
	cfg.DBPort, err = getEnvInt("DB_PORT", cfg.DBPort)
	if err != nil {
		return nil, err
	}

	cfg.PoolMaxConn, err = getEnvInt("POOL_MAX_CONN", cfg.PoolMaxConn)
	if err != nil {
		return nil, err
	}

	cfg.KafkaBindAddress = getEnvString("KAFKA_BIND_ADDRESS", cfg.KafkaBindAddress)
	cfg.KafkaPort, err = getEnvInt("KAFKA_PORT", cfg.KafkaPort)
	if err != nil {
		return nil, err
	}
	cfg.KafkaDNS = getEnvString("KAFKA_DNS", cfg.KafkaDNS)
	cfg.KafkaMessageTimeoutMs, err = getEnvInt("KAFKA_MESSAGE_TIMEOUT_MS", cfg.KafkaMessageTimeoutMs)
	if err != nil {
		return nil, err
	}

	return cfg, nil
}

func getEnvString(key, defaultVal string) string {
	if value := os.Getenv(key); value != "" {
		return value
	}
	return defaultVal
}

func getEnvInt(key string, defaultVal int) (int, error) {
	value := os.Getenv(key)
	if value == "" {
		return defaultVal, nil
	}
	parsed, err := strconv.Atoi(value)
	if err != nil {
		return 0, err
	}
	return parsed, nil
}

func getEnvBool(key string, defaultVal bool) (bool, error) {
	value := os.Getenv(key)
	if value == "" {
		return defaultVal, nil
	}
	parsed, err := strconv.ParseBool(value)
	if err != nil {
		return false, err
	}
	return parsed, nil
}
