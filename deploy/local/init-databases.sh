#!/bin/sh
set -eu
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
  --set=user_password="$USER_DB_PASSWORD" --set=posting_password="$POSTING_DB_PASSWORD" --set=application_password="$APPLICATION_DB_PASSWORD" <<'SQL'
SELECT format('CREATE ROLE user_service LOGIN PASSWORD %L', :'user_password') \gexec
SELECT format('CREATE ROLE posting_service LOGIN PASSWORD %L', :'posting_password') \gexec
SELECT format('CREATE ROLE application_service LOGIN PASSWORD %L', :'application_password') \gexec
CREATE DATABASE users OWNER user_service;
CREATE DATABASE postings OWNER posting_service;
CREATE DATABASE applications OWNER application_service;
SQL
