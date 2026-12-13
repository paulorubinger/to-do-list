# To-Do List Application

A to-do list application with a React front end and a Java 21 / Spring Boot back end.
The back end uses Spring Data JPA and the PostgreSQL JDBC driver. Prisma is the
managed PostgreSQL provider for the target database; this project does not use
Prisma ORM.

## Features

- Create, read, update, and delete task lists
- Create, read, update, and delete tasks within a task list

## Live Demo

https://lds-8op7.onrender.com

The public demo is deployed on Render and uses Prisma Postgres through the service’s DATABASE_URL setting. It is read-only to protect production data. The Render free tier may take a few seconds to wake up after inactivity.

## Prerequisites

- Node.js 18+
- Java 21 JDK
- A PostgreSQL database, such as Prisma Postgres
- Docker (optional)

Never commit database credentials. Keep local PostgreSQL credentials in the
ignored `.env.local` file and configure the Prisma production URL as a secret
in the production hosting environment.

## Database Configuration

Local development uses PostgreSQL on your computer. Prisma Postgres is only
the production database. Create the local configuration from its example:

```bash
cp .env.local.example .env.local
```

Set `DATABASE_URL` in `.env.local` to your local PostgreSQL role, password,
and database. The root `.env.example` shows the URI format for configuring the
production hosting secret; do not copy it to `.env` for local development.
The deployment environment should receive the production Prisma URL directly
from its secret settings.

The local `.env.local` is ignored by Git. Keep the `postgresql://` or
`postgres://` scheme and URL-encode special characters in usernames or
passwords. The back end converts the URI to JDBC format, requires TLS for
remote databases, and disables SSL for loopback addresses.

## Running Locally

### Back end

Install and start PostgreSQL locally. In pgAdmin, create a database named
`to-do-list` on your local PostgreSQL server (or create it with your usual
PostgreSQL tools). Edit `.env.local` with that server's local username and
password; adjust the host, port, or database name if you used different
settings. For example:

```text
DATABASE_URL="postgresql://postgres:YOUR_LOCAL_PASSWORD@localhost:5432/to-do-list?sslmode=disable"
```

Replace the placeholder with the credentials you configured in PostgreSQL.
Then start the local backend:

```bash
cd code/back-end
./mvnw test
./run-local.sh
```

`run-local.sh` reads only the repository-root `.env.local`; the `local` profile
rejects non-loopback database hosts to prevent accidentally writing to Prisma.
On startup, the app creates the tables from `schema.sql` if they do not
already exist. You can inspect and edit the rows in pgAdmin's Query Tool or
View/Edit Data. The API is available at `http://localhost:8080/api`.

### Production database (Prisma Postgres)

Set `DATABASE_URL` in the production hosting provider's secret/environment
settings to the Prisma production connection URI. Do not run the application
locally against this URL for testing; use the local PostgreSQL database
described above. The root `.env.example` is a placeholder for the hosting
configuration and contains no credentials.

The front end's `VITE_API_URL` only selects which backend it calls; it
does not select the database. For a browser on the same computer, use
`http://localhost:8080/api` in `code/front-end/.env.local`. Restart the React
development server after changing that setting.

### Front end

In another terminal:

```bash
cd code/front-end
cp .env.example .env.local
npm install
npm start
```

Set `VITE_API_URL=http://localhost:8080/api` in `.env.local` if needed.
The front end is available at `http://localhost:3000`.

## Running with Docker

Build from the repository root:

```bash
docker build -t todolist-local .
```

The image starts the Spring Boot API and Nginx. Supply `DATABASE_URL` through
the container platform's secret/environment settings. Avoid running a local
container with the production Prisma URL; connect it only to an intentionally
chosen database.

The Dockerfile's Nginx listens on port `80`; set `PORT=80` in Render so its
router targets that port. Configure `DATABASE_URL` as a secret in the Render
service environment. The backend permits writes only with the `local` Spring
profile; other profiles, including the Docker/public deployment, are read-only.
The front end can be built writable for trusted local use with
`--build-arg VITE_READ_ONLY=false`.

## Verification

With `.env` configured, `./mvnw test` runs the automated back-end tests. To
verify a live database connection, start the back end and call:

```bash
curl -i http://localhost:8080/api/taskList/listAll
curl -i http://localhost:8080/api/task/listAll
```

Both should return a successful HTTP response. Also create, read, update, and
delete a test list/task through the UI or API, and confirm the rows persist
after restarting the back end. Use read-only `SELECT` checks in the managed
database to compare imported counts and check task/list relationships.
