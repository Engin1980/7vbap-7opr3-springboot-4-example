# Favorite links API

Výuková aplikace o tvorbě REST API v Spring Boot 4.2. Uživatelé se registrují, přihlašují a spravují své oblíbené
odkazy (titulek, URL, počet otevření). Administrátor vidí všechny uživatele a jejich odkazy.

## Co aplikace umí

- **Uživatelé:** registrace s potvrzením e-mailu, přihlášení (access + refresh token, oba JWT), odhlášení (i ze všech
  zařízení), změna a obnova zapomenutého hesla, smazání vlastního účtu.
- **Oblíbené odkazy:** přidání, detail, úprava, smazání, „otevření" (zvýší čítač o 1), stránkovaný výpis s
  vyhledáváním (obsahuje text v titulku nebo v URL) a řazením. Stejnou URL si uživatel nemůže uložit dvakrát.
- **Administrátor:** výpis uživatelů a jejich odkazů, detail a smazání uživatele, povýšení na admina a odebrání role.
  Vždy musí zůstat alespoň jeden admin.
- **Provoz:** jednotný formát chyb, logování požadavků do konzole i rotačního souboru, CORS pro frontend, běh v Dockeru.

## Technologie

Java 25, Spring Boot 4.2 (Web MVC, Data JPA, Security, Validation, Mail), MariaDB 11.8, Flyway, JWT (Nimbus,
HS256), bcrypt, springdoc-openapi (Swagger UI), Maven, Docker Compose, Mailpit (testovací SMTP), Bruno (testy API).

## Rychlý start

Potřebuješ Docker s Docker Compose. Pro vývoj mimo Docker navíc JDK 25 (Maven stahuje wrapper `./mvnw`).

### 1. Konfigurace

```bash
cp .env.example .env
```

Pak v `.env` **změň alespoň** `JWT_SECRET` (min. 32 znaků, třeba `openssl rand -base64 48`), hesla k databázi a
`ADMIN_PASSWORD`. Soubor `.env` je v `.gitignore` a nikdy se nekomituje. Úplný přehled proměnných je níže.

### 2a. Všechno v Dockeru (nejjednodušší)

```bash
docker compose up -d --build
```

Spustí MariaDB, Mailpit a backend. První build trvá několik minut (stahují se image a závislosti).

| Co | Kde |
|---|---|
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Mailpit (zachycené e-maily) | http://localhost:8025 |

### 2b. Vývoj z IDE nebo z příkazové řádky

Databáze a Mailpit poběží v Dockeru, aplikaci spustíš lokálně:

```bash
docker compose up -d mariadb mailpit
./mvnw spring-boot:run
```

Aplikace při startu načte `.env` z aktuální složky a Flyway sám vytvoří tabulky. Lokální aplikace a kontejner
`backend` používají stejný port 8080, nemohou běžet současně (`docker compose stop backend`).

### 3. První přihlášení

Při prvním startu se z `ADMIN_EMAIL` a `ADMIN_PASSWORD` vytvoří administrátor (výchozí hodnoty z `.env.example` jsou
`admin@example.com` / `ChangeMe123`, **změň je**). Jiný uživatel se zaregistruje přes `POST /api/auth/register`,
potvrzovací e-mail najdeš v Mailpitu.

```bash
curl -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"admin@example.com","password":"ChangeMe123"}'
```

Vrácený `accessToken` posílej v hlavičce `Authorization: Bearer <token>`. V Swagger UI ho zadáš přes tlačítko
**Authorize**.

### Užitečné příkazy

```bash
docker compose logs -f backend     # log aplikace
docker compose stop                # zastaví vše, data zůstanou
docker compose down -v             # smaže kontejnery I DATA databáze (volume)
docker compose build backend       # přestaví image po změně kódu
```

## Konfigurace (`.env`)

Citlivé a prostředí-specifické hodnoty jsou v `.env`, ostatní nastavení v `application.properties`. Hodnoty z
`.env` čte docker-compose i Spring Boot.

| Proměnná | Význam | Výchozí v `.env.example` |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME` | Připojení k databázi (port na hostiteli) | `localhost`, `3306`, `appdb` |
| `DB_USER`, `DB_PASSWORD`, `DB_ROOT_PASSWORD` | Přístup k databázi | **změnit** |
| `JWT_SECRET` | Klíč pro podpis JWT, min. 32 znaků | **změnit** |
| `JWT_ACCESS_TTL_MINUTES` / `JWT_REFRESH_TTL_DAYS` | Platnost access / refresh tokenu | `5` / `7` |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Admin vytvořený při startu, pokud neexistuje | **změnit heslo** |
| `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD`, `SMTP_AUTH`, `SMTP_STARTTLS`, `MAIL_FROM` | SMTP server (výchozí je Mailpit) | `localhost`, `1025` |
| `MAILPIT_UI_PORT` | Port webu Mailpitu na hostiteli | `8025` |
| `APP_BASE_URL` | Adresa backendu v odkazu z e-mailu | `http://localhost:8080` |
| `EMAIL_VERIFICATION_TTL_HOURS` | Platnost odkazu pro potvrzení e-mailu | `24` |
| `FRONTEND_EMAIL_VERIFIED_URL` | Stránka frontendu, kam odkaz z e-mailu přesměruje (`?status=...`). Prázdné = JSON | `http://localhost:5173/email-verified` |
| `FRONTEND_PASSWORD_RESET_URL` | Stránka frontendu pro nové heslo (odkaz v e-mailu) | `http://localhost:5173/reset-password` |
| `PASSWORD_RESET_TTL_MINUTES` | Platnost odkazu pro obnovu hesla | `30` |
| `CORS_ALLOWED_ORIGINS` | Povolené frontendy, oddělené čárkou (nikdy `*`) | `http://localhost:5173,http://localhost:3000` |
| `APP_PORT` | Port backendu v Dockeru na hostiteli | `8080` |
| `LOG_FILE` | Cesta k logu | `./.logs/app.log` |

Pokud jsou porty 1025 nebo 8025 na tvém stroji obsazené (třeba jiným Mailpitem), změň `SMTP_PORT` a
`MAILPIT_UI_PORT`. Uvnitř Dockeru se kontejnery oslovují jménem (`mariadb:3306`, `mailpit:1025`), `docker-compose.yml`
to přepíše sám. **Pokud do `.env` přidáš novou proměnnou, kterou má znát backend v Dockeru, přidej ji i do výčtu
`environment` služby `backend` v `docker-compose.yml`.**

## API

Plná dokumentace je ve Swagger UI. Zápisy (`POST`, `PUT`, `DELETE`) berou JSON v těle, výpisy jsou `GET` s
query parametry.

| Metoda a cesta | Popis | Přístup |
|---|---|---|
| `GET /health`, `GET /health-db` | Stav aplikace, stav a odezva databáze | veřejný |
| `POST /api/auth/register` | Registrace, pošle potvrzovací e-mail | veřejný |
| `POST /api/auth/verify-email`, `GET /api/auth/verify-email?token=` | Potvrzení e-mailu (GET je cíl odkazu v e-mailu) | veřejný |
| `POST /api/auth/resend-verification` | Pošle potvrzovací e-mail znovu | veřejný |
| `POST /api/auth/login` | Přihlášení, vrací access a refresh token | veřejný |
| `POST /api/auth/refresh` | Nový access token, refresh token se rotuje | veřejný |
| `POST /api/auth/forgot-password`, `POST /api/auth/reset-password` | Obnova zapomenutého hesla | veřejný |
| `POST /api/auth/logout`, `POST /api/auth/logout-all` | Odhlášení, odhlášení ze všech zařízení | přihlášený |
| `PUT /api/users/me/password`, `DELETE /api/users/me` | Změna hesla, smazání vlastního účtu (vyžaduje heslo) | přihlášený |
| `POST /api/links`, `GET /api/links`, `GET /api/links/{id}` | Přidání, výpis, detail vlastního odkazu | přihlášený |
| `PUT /api/links/{id}`, `DELETE /api/links/{id}` | Úprava, smazání vlastního odkazu | vlastník |
| `POST /api/links/{id}/open` | Zvýší čítač otevření o 1 | vlastník |
| `GET /api/admin/users`, `GET /api/admin/users/{id}` | Výpis a detail uživatelů | admin |
| `POST /api/admin/users`, `DELETE /api/admin/users/{id}` | Vytvoření uživatele bez hesla, smazání uživatele | admin |
| `PUT /api/admin/users/{id}/role` | Povýšení na admina / odebrání role | admin |
| `GET /api/admin/links`, `GET /api/admin/users/{userId}/links` | Odkazy všech uživatelů, odkazy jednoho uživatele | admin |

**Stránkování a hledání** (všechny výpisy): `page` (od 0), `size` (výchozí 20, max 100), `sort=pole[,asc|desc]`,
`query` (hledá „obsahuje" bez ohledu na velikost písmen v titulku nebo URL u odkazů, v e-mailu u uživatelů).
Odpověď: `{ content, page, size, totalElements, totalPages }`.

**Chyby** mají vždy stejný tvar a odpovídající HTTP stav:

```json
{ "timestamp": "...", "status": 409, "error": "Conflict", "code": "LINK_ALREADY_EXISTS",
  "message": "You already have a link with this URL", "path": "/api/links" }
```

U chyb validace je navíc pole `details` se seznamem problémů. Heslo musí mít 8 až 72 znaků, alespoň jedno písmeno a
jednu číslici.

## Jak funguje přihlášení

1. `POST /api/auth/login` vrátí **access token** (krátká platnost) a **refresh token** (dlouhá platnost).
2. Access token se posílá v hlavičce `Authorization: Bearer ...`. Obsahuje jen id uživatele a roli.
3. Po vypršení access tokenu `POST /api/auth/refresh` vymění refresh token za nový pár. Použitý refresh token se
   zneplatní. Pokud ho někdo použije podruhé, zneplatní se všechny refresh tokeny uživatele (podezření na krádež).
4. Refresh tokeny jsou v databázi uložené jen jako hash. Přihlášení vyžaduje potvrzený e-mail.

## Architektura

Aplikace je postavená jako **vertical slice**: každý endpoint má vlastní balíček s kontrolerem, požadavkem,
aplikační logikou (use case) a odpovědí.

```
api/<oblast>/<akce>/   XxxController -> XxxUseCase, XxxRequest, XxxResponse (např. api/link/create)
model/                 JPA entity a repository
services/              sdílené služby (JWT, hesla, e-maily, tokeny)
common/                chyby, bezpečnost, logování, konfigurace
```

Příklad: `POST /api/auth/login` -> `AuthLoginController.login(AuthLoginRequest)` ->
`AuthLoginUseCase.processLogin(...)` -> `AuthLoginResponse`.

Schéma databáze spravuje výhradně Flyway (`src/main/resources/db/migration`), Hibernate jen validuje.

## Testy API (Bruno)

Kolekce je ve složce `.bruno` (149 requestů včetně negativních případů). Otevři ji v aplikaci Bruno, nebo ji spusť
z terminálu při běžící aplikaci, databázi a Mailpitu:

```bash
cd .bruno
npx @usebruno/cli run --env local
```

Pokud Mailpit neběží na výchozím portu, přidej `--env-var mailpitUrl=http://localhost:<MAILPIT_UI_PORT>`. Prostředí
`local` je v `.bruno/environments/local.bru` (adresa API, přihlašovací údaje admina, adresa Mailpitu). Požadavky
používají Mailpit, aby si samy přečetly token z e-mailu.

Bruno nepokrývá expirované potvrzovací a resetovací odkazy a situaci „poslední admin" (vyžadují zásah do databáze
nebo dva adminy), ty se ověřovaly ručně.

## Sestavení a unit testy

```bash
./mvnw verify
```

Test načtení kontextu potřebuje běžící databázi (`docker compose up -d mariadb mailpit`).

## Logy

Aplikace loguje do konzole i do rotačního souboru `./.logs/app.log` (10 MB, 14 dní historie). Loguje se metoda, cesta,
status, doba zpracování a kód chyby, nikdy hesla, tokeny, e-maily ani query string. V Dockeru je `./.logs`
připojená z hostitele. Na Linuxu musí být zapisovatelná pro uid 10001 (`mkdir -p .logs && sudo chown 10001 .logs`).

## Známá omezení

- Access token platí až do vypršení (výchozí 5 minut) i po odhlášení, smazání uživatele nebo změně role.
- Není omezení počtu pokusů o přihlášení ani registraci.
- Duplicitní odkazy se porovnávají bez ohledu na velikost písmen celé URL a bez koncových lomítek.
- Automatické testy jsou zatím jen test načtení kontextu, funkčnost se ověřuje Bruno kolekcí.
- Před produkčním nasazením vypnout Swagger a změnit všechna výchozí hesla a `JWT_SECRET`, provozovat za HTTPS.

## Další dokumentace

Zadání, postup implementace po krocích a rozhodnutí jsou v [docs/development/plan.md](docs/development/plan.md).
