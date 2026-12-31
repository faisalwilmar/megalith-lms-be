# Infrastructure image: PostgreSQL only — no application code lives here.
# The application itself keeps its own Dockerfiles under src/main/docker.
#
# Version is deliberately PINNED to 19.0 (Debian-based, GA 2026-11-19).
# Bump the tag explicitly after reviewing the release notes; never float on `latest`.
FROM postgres:19.0

# Runtime healthcheck (works standalone and under compose, which overrides it).
# Shell form so POSTGRES_USER / POSTGRES_DB are resolved from the runtime environment.
HEALTHCHECK --interval=10s --timeout=5s --start-period=30s --retries=5 \
  CMD pg_isready -U "${POSTGRES_USER:-postgres}" -d "${POSTGRES_DB:-postgres}"
