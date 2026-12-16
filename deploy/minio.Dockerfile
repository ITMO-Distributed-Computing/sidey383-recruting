FROM debian:bookworm-slim AS minio
COPY --chmod=0755 minio /usr/local/bin/minio
ENTRYPOINT ["/usr/local/bin/minio"]

FROM debian:bookworm-slim AS mc
COPY --chmod=0755 mc /usr/local/bin/mc
ENTRYPOINT ["/usr/local/bin/mc"]
