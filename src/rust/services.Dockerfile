FROM rust:alpine AS chef
RUN apk update && apk add --no-cache cmake curl-dev g++ make musl-dev openssl-dev perl pkgconfig zlib-static
RUN cargo install cargo-chef --locked

FROM chef AS planner
WORKDIR /app
COPY . .
RUN cargo chef prepare --recipe-path recipe.json

FROM chef AS cacher
WORKDIR /app
COPY --from=planner /app/recipe.json recipe.json
RUN cargo chef cook --release --recipe-path recipe.json

FROM chef AS builder
WORKDIR /app
COPY . .
COPY --from=cacher /app/target target
COPY --from=cacher /usr/local/cargo /usr/local/cargo
ENV SQLX_OFFLINE=true
RUN cargo build --release --bin auth --bin notificater --bin crud

FROM alpine:3.24 AS runtime
WORKDIR /app
RUN apk add --no-cache ca-certificates libgcc libssl3 libcurl

FROM runtime AS runtime-auth
WORKDIR /app
COPY --from=builder /app/target/release/auth /app/auth
CMD ["./auth"]

FROM runtime AS runtime-notificater
WORKDIR /app
COPY --from=builder /app/target/release/notificater /app/notificater
CMD ["./notificater"]

FROM runtime AS runtime-crud
WORKDIR /app
COPY --from=builder /app/target/release/crud /app/crud
CMD [ "./crud" ]