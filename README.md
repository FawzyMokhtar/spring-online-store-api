# Online Store API

A REST API for an online store, built with Spring Boot. It covers user registration and JWT authentication, a product catalog, shopping carts, orders and Stripe Checkout.

## Tech stack

- Java 25, Spring Boot 3.5, Maven (wrapper included)
- Spring Web, Spring Security, Spring Data JPA, Bean Validation
- MySQL, with Flyway migrations
- JWT (jjwt), Stripe Java SDK
- MapStruct, Lombok
- springdoc-openapi (Swagger UI)

## Getting started

### Prerequisites

- JDK 25
- MySQL running on `localhost:3306`, with a `root` user
- A Stripe test account, and the [Stripe CLI](https://docs.stripe.com/stripe-cli) to receive webhooks locally

### Clone

```bash
git clone https://github.com/FawzyMokhtar/spring-online-store-api.git
cd spring-online-store-api
```

### Configure

Copy `.env.example` to `.env` and fill in the values:

| Variable | Description |
|---|---|
| `DB_PASSWORD` | Password of the MySQL `root` user |
| `JWT_SECRET` | Key used to sign tokens, at least 32 characters (for example `openssl rand -base64 48`) |
| `STRIPE_SECRET_KEY` | Stripe secret API key |
| `STRIPE_WEBHOOK_SECRET_KEY` | Signing secret of the webhook endpoint |

Shared settings, including token lifetimes, are in `src/main/resources/application.yaml`. The database URL and the web app URL are set per profile. The web app URL is where Stripe redirects to and the only origin allowed by CORS (`http://localhost:8081` in `dev`; the web app is not part of this repository). The `dev` profile applies when no profile is set.

### Run

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

The API starts on `http://localhost:8080`. The `onlinestore_api` database is created if it does not exist, and Flyway applies the migrations at startup.

The migrations create the tables only. There is no endpoint for categories, so add at least one to the `categories` table before creating products:

```sql
INSERT INTO categories (name) VALUES ('General');
```

### API documentation

Swagger UI is **off by default** and enabled by the `dev` profile:

- UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI document: `http://localhost:8080/v3/api-docs`

To call protected endpoints, log in through `POST /auth/login`, then paste the returned `token` into **Authorize** (without the `Bearer` prefix).

## Authentication

- `POST /auth/login` returns an access token (valid for 15 minutes) and sets a `refreshToken` cookie (valid for 7 days). The cookie is `HttpOnly` and `Secure`.
- Send the access token as `Authorization: Bearer <token>`.
- `POST /auth/refresh` uses the cookie to issue a new access token. A refresh token cannot be used as an access token.
- After 5 failed logins for an email within 15 minutes, further logins for it get `429` until the window ends. The count is kept in memory by each instance.

New accounts get the `USER` role. To make an administrator, update the database and log in again:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'you@example.com';
```

## Endpoints

Access levels: **Public** (no token), **User** (any signed-in user), **Owner** (the account itself), **Admin**.

| Method | Path | Description | Access |
|---|---|---|---|
| POST | `/users/register` | Register | Public |
| POST | `/auth/login` | Log in | Public |
| POST | `/auth/refresh` | Refresh the access token | Public (needs the cookie) |
| GET | `/auth/me` | Current user | User |
| GET | `/users` | List users (`sortBy`, `sortDirection`) | Admin |
| GET | `/users/{id}` | Get a user | Admin |
| PUT | `/users/{id}` | Update a user | Owner or Admin |
| PUT | `/users/{id}/change-password` | Change password | Owner |
| DELETE | `/users/{id}` | Delete a user | Owner or Admin |
| GET | `/products` | List products (`categoryId`) | User |
| GET | `/products/{id}` | Get a product | User |
| POST | `/products` | Create a product | Admin |
| PUT | `/products/{id}` | Update a product | Admin |
| DELETE | `/products/{id}` | Delete a product | Admin |
| POST | `/carts` | Create a cart | Public |
| GET | `/carts` | List all carts | Admin |
| GET | `/carts/{id}` | Get a cart | Public |
| POST | `/carts/{cartId}/items` | Add a product | Public |
| PUT | `/carts/{cartId}/items/{productId}` | Set the quantity | Public |
| DELETE | `/carts/{cartId}/items/{productId}` | Remove a product | Public |
| DELETE | `/carts/{cartId}` | Empty a cart | Public |
| POST | `/orders` | Create an order from a cart | User |
| GET | `/orders` | List your orders | User |
| GET | `/orders/{orderId}` | Get one of your orders | User |
| POST | `/checkout` | Start Stripe Checkout for a pending order | User |
| POST | `/checkout/webhook/stripe` | Stripe webhook | Public (signature verified) |
| GET | `/admin/hello` | Admin check | Admin |

`GET /` serves a simple welcome page and requires a token.

Errors that carry a message use this shape, with any field errors next to `error`:

```json
{ "error": "Validation failed", "email": "Email must be valid" }
```

## Payments

1. `POST /orders` turns a cart into a `PENDING` order.
2. `POST /checkout` with the `orderId` returns a Stripe `checkoutUrl`.
3. Stripe calls the webhook, which handles `payment_intent.succeeded` and `payment_intent.payment_failed`. A successful retry after a failed attempt marks the order `PAID`.

To forward webhooks to your machine:

```bash
stripe listen --forward-to localhost:8080/checkout/webhook/stripe
```

Put the signing secret it prints into `STRIPE_WEBHOOK_SECRET_KEY`.

The payment provider sits behind the `PaymentGateway` interface; `StripePaymentGatewayService` is its implementation.

## Deployment

### Docker

The image runs with the `prod` profile:

```bash
docker build -t spring-online-store-api .
docker run -p 8080:8080 --env-file prod.env spring-online-store-api
```

| Variable | Description |
|---|---|
| `SPRING_DATASOURCE_URL` | JDBC URL, `jdbc:mysql://<host>:<port>/<database>` |
| `SPRING_DATASOURCE_USERNAME` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | Database password |
| `JWT_SECRET` | Use a different value from development |
| `STRIPE_SECRET_KEY` | Stripe secret API key |
| `STRIPE_WEBHOOK_SECRET_KEY` | Signing secret of the deployed webhook endpoint |
| `WEB_APP_URL` | Optional, defaults to `https://fm-online-store.com` |
| `PORT` | Optional, defaults to `8080` |

### Railway

1. Create a project with a MySQL service, then add a service from this GitHub repository. Railway builds it from the `Dockerfile`.
2. Set the variables above on the app service. For the database, reference the MySQL service (here named `MySQL`):

   ```
   SPRING_DATASOURCE_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}
   SPRING_DATASOURCE_USERNAME=${{MySQL.MYSQLUSER}}
   SPRING_DATASOURCE_PASSWORD=${{MySQL.MYSQLPASSWORD}}
   ```

3. In the service settings, set the healthcheck path to `/actuator/health`.
4. Under Networking, add a domain. The refresh cookie needs the API and web app on the same site, for example `api.fm-online-store.com`.
5. In Stripe, add a webhook endpoint at `https://<domain>/checkout/webhook/stripe` for the two events above, and put its signing secret in `STRIPE_WEBHOOK_SECRET_KEY`.
6. Add a category and an administrator (see above), and enable database backups.

Flyway migrates the database at startup.

## Project structure

Code is organized by feature first, then by layer:

```
com.fm.onlinestore
├── admin       Admin-only endpoints
├── auth        Login, JWT, security configuration
├── carts       Shopping carts
├── common      Error handling, logging, validation, OpenAPI setup
├── home        Welcome page
├── orders      Orders
├── payments    Checkout and payment gateway
├── products    Products and categories
└── users       Accounts, profiles, addresses
```

Within a feature, packages are named by layer, as needed: `controllers`, `services`, `repositories`, `entities`, `dtos`, `mappers`, `exceptions`, `config`, `filters`. Put new code in the feature it belongs to, and use `common` only for code that is not specific to one feature.

## Development

```bash
./mvnw clean test                    # build and run tests (needs MySQL and .env)
./mvnw initialize flyway:info        # show migration status
./mvnw initialize flyway:migrate     # apply migrations manually
```

Add schema changes as new files in `src/main/resources/db/migration`, named `V<number>__<description>.sql`. Do not edit migrations that have already been applied.

The Flyway Maven plugin has `clean` enabled, which **deletes everything in the database**. Use it only on disposable data.
