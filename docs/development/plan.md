# Zadání a plán

Vytváříme výukovou aplikaci o tvorbě REST API rozhraní v spring boot 4.2.

Implementovat jednoduchý model, ve kterém budou uživatelé a jejich oblíbené odkazy. Uživatel má v základu pouze přihlašovací email, hash hesla. Uživatel má seznam svých oblíbených odkazů. U odkazů je uveden titulek, URL odkaz, počet pro kliknutí.  Hash hesla je přes bcrypt.

Administrátor může vidět všechny ostatní uživatele a jejich odkazy. Běžný uživatel vidí pouze svoje odkazy.

Přihlašování uživatelů je řešeno přes access and refresh token. Refresh token se ukládá do databáze pro následné ověřování. Access token se posílá v autorizační hlavičce. Oba jsou JWT.

Data se ukládají do mariadb databáze pomocí JPA a repository. Při vracení odkazů v endpointu prosím používej stránkování. Umožní také vyhledávání podle "contains" v titulku i url najednou.

Architektonických chci, aby backend bylo postaven jako VSA. Požadavek přijde na "Controller" objekt, který má jeden endpointy, který zpraocvává danou metodu. Parametry přijdou jako Request objekt - vždy z request-body jako JSON. Controller zavola svůj "UseCase" objekt, který slouží jako aplikační logika spravující daný požadavek. Výsledek se z Controlleru vrací jako "Result" - zase jako JSON. Tedy:

``` 
AppUserLoginController.login(AppUserLoginRequest data) 
-> 
AppUserLoginUseCase.processLogin(...) 
-> vrací se AppUserLoginResponse obsahující info o uživateli 
```
. 

Pro zachytávání chyb používej global exception handling. Vracej unifikovaný objekt. Při všech chybách vracej smysluplné HTTP stavy. 

Pro ověřování funkčnosti používej "Bruno" skripty; celou bruno kolekci dej do složky ".bruno" v projektu. 

Konfigurace v application.properties, citlivé věci do .env + přidat .env.example.

Postup implementace: 

1) základní jádro aplikace + jednoduchý /health endpoint, swagger + Bruno skript na spuštění.
   - [x] Úprava `pom.xml`: Java 25, závislosti web, validation, springdoc-openapi
   - [x] Struktura balíčků (`common`, `api/health/live`) a `application.properties`
   - [x] `GET /health` (HealthController, HealthUseCase, HealthResponse)
   - [x] Swagger UI dostupné na `/swagger-ui.html`
   - [x] Základ global exception handlingu (jednotný chybový objekt)
   - [x] Bruno kolekce `.bruno/` + prostředí `local` + request `health`
   - [x] Přejmenování větve na `main`, `./mvnw verify`, commit
2) Vytvoření kontejneru pro databázi + .env souboru, úprava application.properties aby zohlednil .env proměnné a stejně tak Springboot aby zohlednil .env proměnné. Udělat endpoint /health-db, který vrací příznak úspěšného připojení do DB + čas odpovědi db v ms.
   - [x] `docker-compose.yml` s MariaDB (volume, healthcheck, hodnoty z `.env`)
   - [x] `.env`, `.env.example`, `.env` v `.gitignore`
   - [x] `application.properties` s `${...}` proměnnými + `spring.config.import` pro `.env`
   - [x] Závislosti JPA, MariaDB driver
   - [x] `GET /health-db` vrací `connected` a `responseTimeMs`; při nedostupné DB smysluplný stav (`503`)
   - [x] Bruno request `health-db`
   - [x] Ověření, commit
3) Připojení databáze - entita uživatele (AppUser) + repository; endpointy na přidání uživatele a vrácení všech uživatelů. Při přidávání uživatelů zatím neřešit hash hesla - ukládat například prázdné. Správu db dělat přes FlyWay migrační skripty.
   - [x] Závislosti Flyway (+ MariaDB modul), `ddl-auto=validate`, `open-in-view=false`
   - [x] Migrace `V1__create_app_user.sql` (`id`, `email` unique, `password_hash`, `role`, `created_at`)
   - [x] Entita `AppUser`, `AppUserRepository`
   - [x] `POST /api/admin/users` (Request s validací, UseCase, Response), duplicitní email `409`
   - [x] `GET /api/admin/users` vrací všechny uživatele
   - [x] Bruno requesty včetně chyb `400` a `409`
   - [x] Ověření, commit
4) Přidání stránkování při získávání všech uživatelů, vhodná implmeentace dotazu do DB.
   - [x] Parametry `page`, `size`, `sort` s limity (výchozí 20, max 100) a whitelistem řazení
   - [x] Repository dotaz přes `Pageable` (`Page<AppUser>` nebo projekce, bez načítání všeho do paměti)
   - [x] Jednotná stránkovaná odpověď `{ content, page, size, totalElements, totalPages }`
   - [x] Index na sloupec použitý pro řazení/hledání (migrace)
   - [x] Bruno requesty (stránky, neplatný `size`, neplatné `sort`)
   - [x] Ověření, commit
5) Logování: nastavení logování do konfigurace (konzole + rotační soubor ve složce `./.logs`) a logování requestů a response (včetně chyb) přes `HandlerInterceptor` a `OncePerRequestFilter`. Logovat jen endpointy `/api/**`, `/health*`, `/swagger-ui.html` a `/v3/api-docs/**`. Logovat jen metodu, cestu, status, čas zpracování, případně chybový kód. Nepřidávat do logu žádné citlivé informace (hesla, tokeny, emaily). Logovat na úrovni INFO.
   - [x] `application.properties`: logování na konzoli i do souboru `./.logs/app.log`, rotace podle velikosti (10 MB) a dne, historie 14 dní, strop 200 MB; formát záznamu logu
   - [x] Složka `.logs/` v `.gitignore`; cesta souboru přepsatelná přes `.env` (`LOG_FILE`), doplnit do `.env.example`
   - [x] Úroveň INFO (`logging.level.root=INFO`) a vlastní formát řádku (čas, úroveň, logger, zpráva)
   - [x] `RequestLoggingInterceptor` (příchozí request: jen metoda a cesta)
   - [x] `ResponseLoggingFilter` (`OncePerRequestFilter`, nejvyšší priorita, aby zachytil i chyby ze Security: metoda, cesta, status, čas zpracování v ms, chybový kód; čas měří sám)
   - [x] Logovat jen cesty `/api/**`, `/health*`, `/swagger-ui.html`, `/v3/api-docs/**`
   - [x] Chybový kód předává `GlobalExceptionHandler` přes atribut requestu (`ApiError.code`)
   - [x] Do logu nejdou hesla, tokeny, e-maily, query string ani těla requestů/response
   - [x] Ověření logu: řádky pro `/health`, úspěšný i chybový request v `./.logs/app.log` a kontrola, že soubor neobsahuje e-mail ani token (Bruno log číst neumí, existující requesty slouží jako generátor provozu)
   - [x] Ověření, commit
6) Přidání zabezpečení: registrace uživatele s hashem přes b-crypt, přihlášení přes heslo + vracení jednoduchého jednoho tokenu + správné ověření při dalších požadavcích.
   - [x] Závislosti Spring Security a JWT knihovna
   - [x] `BCryptPasswordEncoder`; hash hesla v `AppUser`
   - [x] `POST /api/auth/register` (validace e-mailu a síly hesla, role `USER`)
   - [x] `POST /api/auth/login` vrací jeden token; obecná chyba `401`
   - [x] JWT filtr (`Authorization: Bearer`), `SecurityFilterChain`, veřejné cesty (health, swagger, auth)
   - [x] `AuthenticationEntryPoint` a `AccessDeniedHandler` ve formátu chybového objektu
   - [x] Seed admina z `.env` při startu; `/api/admin/**` jen pro `ADMIN`
   - [x] Swagger s podporou Bearer autorizace
   - [x] Bruno: register, login, uložení tokenu, chráněný request bez tokenu `401`, jako USER `403`
   - [x] Ověření, commit
7) Přidání access+refresh tokenu. Nastavení v .env souboru. Endpoint pro nový access token; rotovat zároveň i refresh token. Ukládat refresh token do db a při žádosti o nový access validovat správnost uživatele.
   - [x] `.env`: `JWT_REFRESH_TTL_DAYS` (+ `.env.example`); `JWT_SECRET` a `JWT_ACCESS_TTL_MINUTES` už existují od kroku 6
   - [x] Migrace `refresh_token`, entita a repository (ukládá se hash tokenu)
   - [x] Login vrací access + refresh token
   - [x] `POST /api/auth/refresh`: validace podpisu, expirace, záznamu v DB a uživatele; rotace refresh tokenu
   - [x] Detekce znovupoužití zneplatněného tokenu (zneplatnění všech tokenů uživatele)
   - [x] `POST /api/auth/logout`
   - [x] JWT filtr akceptuje jen access token (rozlišení typu tokenu)
   - [x] Bruno: login, refresh, opakované použití starého refresh tokenu `401`, logout
   - [x] Ověření, commit
8) přidat end pointy a vůbec všechno, co se týká oblíbených odkazů, každý uživatel může přidat i editovat, smazat a nebo otevřít oblíbený odkaz. Otevřením oblíbeného odkazu se myslí pouze navýšení čítače otevření o 1.
   - [x] Migrace `favorite_link` (FK na `app_user` s `ON DELETE CASCADE`, index na `user_id`), entita a repository
   - [x] `POST /api/links` (validace titulku a URL)
   - [x] `GET /api/links` stránkovaně + hledání `query` (contains v titulku i URL najednou)
   - [x] `PUT /api/links/{id}`, `DELETE /api/links/{id}` jen pro vlastníka, cizí odkaz `404`
   - [x] `POST /api/links/{id}/open` zvýší `clickCount` o 1 atomicky (jeden `UPDATE`)
   - [x] Admin: `GET /api/admin/links` a `GET /api/admin/users/{userId}/links`
   - [x] Bruno requesty včetně vlastnictví (druhý uživatel) a hledání
   - [x] Ověření, commit

9) Správa uživatelů: doplnění chybějících operací nad uživatelem. Přihlášený uživatel může změnit své heslo a smazat sám sebe (e-mail se nemění). Administrátor může smazat jiného uživatele (ne sebe) a změnit mu roli (povýšit na admina nebo roli admina odebrat, ne sobě). Vždy musí zůstat alespoň jeden admin. Jiné úpravy cizího uživatele admin nedělá.
   - [x] `PUT /api/users/me/password` (`api/user/changepassword`): tělo `currentPassword` + `newPassword`, stejná pravidla síly jako při registraci, nové heslo se musí lišit od současného, špatné současné heslo `401`
   - [x] Po změně hesla zneplatnit všechny refresh tokeny uživatele (`RefreshTokenService.revokeAll`), `204`
   - [x] `DELETE /api/users/me` (`api/user/deleteself`): tělo `password`, špatné heslo `401`, admin se takto smazat nemůže (`409 ADMIN_CANNOT_DELETE_SELF`), `204`
   - [x] `DELETE /api/admin/users/{id}` (`api/user/delete`): jen `ADMIN`, nelze smazat sám sebe (`409 CANNOT_DELETE_SELF`), neexistující uživatel `404`, jiný admin smazat lze, `204`
   - [x] `PUT /api/admin/users/{id}/role` (`api/user/changerole`): tělo `role` (`USER` nebo `ADMIN`), jen `ADMIN`, vrací `200` s uživatelem, neexistující uživatel `404`, vlastní roli měnit nelze (`409 CANNOT_CHANGE_OWN_ROLE`), nastavení stejné role je idempotentní `200`
   - [x] Pojistka „vždy alespoň jeden admin": odebrání role poslednímu adminovi i smazání posledního admina vrací `409 LAST_ADMIN_REQUIRED` (kontrola počtu adminů v DB, ve stejné transakci se zámkem proti souběhu)
   - [x] Po změně role zneplatnit refresh tokeny cílového uživatele, aby se nová role projevila co nejdřív
   - [x] Smazání uživatele kaskádově odstraní jeho refresh tokeny a odkazy (FK `ON DELETE CASCADE`), ověřit v DB
   - [x] Přístup po smazání: use case, který potřebuje uživatele z DB, vrací `401`, pokud už neexistuje (access token smazaného uživatele platí do expirace)
   - [x] `AdminSeeder` při startu loguje `WARN`: (a) když seed admina vytvoří (účet z `.env`, změnit heslo, vždy musí existovat alespoň jeden admin, smazaný seedovaný admin se při dalším startu vytvoří znovu), (b) když po seedu v DB není žádný admin (`ADMIN_EMAIL`/`ADMIN_PASSWORD` nejsou nastaveny). Bez e-mailu a hesla v logu
   - [x] Bruno: změna hesla (nové přihlášení, staré heslo `401`, starý refresh token `401`), smazání sebe (špatné heslo `401`, správné `204`, pak login `401`), admin maže uživatele (`204`, `404`, sebe `409`), admin mění roli (povýšení, idempotence, odebrání, sobě `409`, neplatná role `400`, neznámý uživatel `404`), USER na admin endpointu `403`. Scénář „poslední admin" Bruno nepokryje (potřebuje dva adminy a zastaralý token, ověřeno ručně přes `curl`), protože by při přerušení běhu mohl zanechat DB bez admina
   - [x] Ověření, commit

10) Potvrzení registrace e-mailem: při registraci se uživateli pošle potvrzovací e-mail s odkazem, který musí uživatel potvrdit. Přidat odpovídající endpointy (potvrzení, opětovné odeslání). Nastavení SMTP je v .env souboru. Do té doby se uživatel nemůže přihlásit.
   - [x] Mailpit v `docker-compose.yml`; SMTP proměnné v `.env` a `.env.example`
   - [x] Závislost `spring-boot-starter-mail`, konfigurace z `.env`
   - [x] Migrace: `app_user.email_verified`, tabulka `email_verification_token`
   - [x] `EmailSender` + šablona e-mailu s odkazem (`APP_BASE_URL`), odeslání mimo transakci/asynchronně
   - [x] Registrace vytvoří token a pošle e-mail; chyba SMTP neshodí registraci
   - [x] `POST` a `GET /api/auth/verify-email` (chyby `400`, `410`, idempotence)
   - [x] `POST /api/auth/resend-verification` (`202`, limit četnosti)
   - [x] Login a refresh odmítnou neověřeného uživatele (`403 EMAIL_NOT_VERIFIED`)
   - [x] Bruno: celý průběh přes Mailpit API (registrace, přečtení tokenu, potvrzení, login). Expirovaný token (`410`) Bruno nepokryje, protože vyžaduje zásah do DB, ověřeno ručně
   - [x] Stávající Bruno requesty s registrací potvrzují e-mail automaticky pomocným requestem `helper-confirm-email` (čte Mailpit API)
   - [x] Ověření, commit

11) Obnova zapomenutého hesla: uživatel, který zapomene heslo, si ho může nastavit nové pomocí odkazu zaslaného e-mailem. Využívá stejný mechanismus jako potvrzení e-mailu (jednorázový token uložený jako hash, odeslání po commitu, Mailpit, odkaz na frontend).
   - [x] Migrace `V6`: tabulka `password_reset_token` (`id`, `user_id` FK `ON DELETE CASCADE`, `token_hash` unikátní, `expires_at`, `used_at`, `created_at`, index `(user_id, created_at)`), entita a repository
   - [x] `.env`: `FRONTEND_PASSWORD_RESET_URL` (stránka frontendu pro zadání nového hesla) a `PASSWORD_RESET_TTL_MINUTES` (výchozí 30), doplnit do `.env.example`
   - [x] `PasswordResetService` ve `services/` (token 256 bitů, uložen jako SHA-256 hash, nový token zneplatní starší nepoužité, limit jednou za minutu na uživatele, úklid expirovaných) a odeslání e-mailu přes `EmailSender` (událost po commitu, asynchronně, chyba SMTP se jen zaloguje)
   - [x] `POST /api/auth/forgot-password` (`api/auth/forgotpassword`): tělo `email`, odpověď vždy `202` se stejným textem bez ohledu na to, jestli účet existuje; e-mail se pošle jen existujícímu uživateli s potvrzeným e-mailem a bez překročení limitu
   - [x] `POST /api/auth/reset-password` (`api/auth/resetpassword`): tělo `token` a `newPassword` (pravidla síly jako při registraci), neplatný nebo už použitý token `400 INVALID_RESET_TOKEN`, expirovaný `410 RESET_TOKEN_EXPIRED`, úspěch `204`
   - [x] Po úspěšném resetu: nové bcrypt heslo, token se označí jako použitý, ostatní tokeny uživatele se smažou a všechny refresh tokeny se zneplatní (`RefreshTokenService.revokeAll`). Reset uživatele nepřihlašuje
   - [x] `SecurityConfig`: oba endpointy veřejné; v logu nesmí být token ani e-mail
   - [x] Bruno: forgot pro neznámý e-mail (`202`, žádný e-mail), forgot pro existující účet (e-mail v Mailpitu s odkazem na frontend), limit četnosti (jen jeden e-mail), reset s neplatným tokenem `400`, se slabým heslem `400`, úspěšný reset `204`, staré heslo `401`, nové heslo `200`, starý refresh token `401`, opakované použití tokenu `400`. Expirovaný token (`410`) Bruno nepokryje (vyžaduje zásah do DB), ověřeno ručně
   - [x] Ověření, commit

12) Dodělávky: drobná doplnění API a konfigurace, která vyšla najevo po dokončení kroků 1 až 11. Odhlášení ze všech zařízení, detail odkazu, detail uživatele pro admina, ochrana proti duplicitním odkazům, přesměrování na stránku frontendu po potvrzení e-mailu a CORS pro povolené frontendy.
   - [x] `POST /api/auth/logout-all` (`api/auth/logoutall`): přihlášený, bez těla, zneplatní všechny refresh tokeny uživatele (`RefreshTokenService.revokeAll`), `204`, bez tokenu `401`. Access token zůstává platný do expirace
   - [x] `GET /api/links/{id}` (`api/link/detail`): detail vlastního odkazu, cizí nebo neexistující odkaz `404 LINK_NOT_FOUND`
   - [x] `GET /api/admin/users/{id}` (`api/user/detail`): jen `ADMIN`, odpověď `id`, `email`, `role`, `emailVerified`, `createdAt`, neexistující uživatel `404 USER_NOT_FOUND`
   - [x] Duplicitní odkazy: migrace `V7` přidá `favorite_link.url_hash` (SHA-256 normalizované URL), doplní ho existujícím řádkům, odstraní stávající duplicity (zůstane nejstarší odkaz, čítače kliků se sečtou) a vytvoří unikátní index `(user_id, url_hash)`
   - [x] `LinkUrlNormalizer` ve `services/` (trim, celá URL malými písmeny, bez koncového `/`, stejné pravidlo jde zapsat i v SQL, takže ho použije i migrace); `POST /api/links` i `PUT /api/links/{id}` vrací `409 LINK_ALREADY_EXISTS`, když uživatel už má odkaz se stejnou URL (úprava odkazu na jeho vlastní URL je v pořádku, souběh zachytí unikátní index)
   - [x] Přesměrování po potvrzení e-mailu: `.env` proměnná `FRONTEND_EMAIL_VERIFIED_URL`; `GET /api/auth/verify-email?token=...` odpoví `302` na tuto adresu s parametrem `status` (`verified`, `already-verified`, `expired`, `invalid`), `POST` zůstává JSON. Bez nastavené adresy se `GET` chová jako dosud (JSON)
   - [x] CORS: `.env` proměnná `CORS_ALLOWED_ORIGINS` (čárkou oddělený seznam frontendů), `CorsConfigurationSource` v `common/security` napojený na Spring Security, povolené metody `GET, POST, PUT, DELETE, OPTIONS`, hlavičky `Authorization` a `Content-Type`, bez cookies. Preflight (`OPTIONS`) projde bez tokenu. Dosud CORS nastavený nebyl
   - [x] `.env.example`: `FRONTEND_EMAIL_VERIFIED_URL`, `CORS_ALLOWED_ORIGINS`
   - [x] Bruno: logout-all (refresh tokeny po něm `401`), detail odkazu (vlastní `200`, cizí `404`), detail uživatele (`200`, `404`, USER `403`), duplicitní odkaz (`409` při vytvoření i úpravě), přesměrování (`302` s `Location` a bez následování), CORS (povolený a nepovolený `Origin`, preflight)
   - [x] Ověření, commit

13) Kontejner pro backend: samotná aplikace poběží jako kontejner definovaný v `docker-compose.yml` vedle MariaDB a Mailpitu. Platí obecné pravidlo, že kontejnery se tvoří jen přes `docker-compose.yml`.
   - [x] `Dockerfile` (vícestupňový): build stage s JDK 25 a Maven wrapperem (`./mvnw -DskipTests package`, testy potřebují DB), runtime stage jen s JRE 25, aplikace jako nepřivilegovaný uživatel, `-XX:MaxRAMPercentage`, vrstvy cache pro závislosti
   - [x] `.dockerignore` (`target/`, `.git/`, `.env`, `.logs/`, `.bruno/`, `docs/`, IDE soubory), `.env` se do image nikdy nekopíruje
   - [x] Služba `backend` v `docker-compose.yml`: `build: .`, `depends_on` s podmínkou `service_healthy` (MariaDB, Mailpit), seznam proměnných v `environment` (hodnoty z `.env`, nepovinné s výchozími hodnotami, povinné `DB_*` a `JWT_SECRET` s chybou při startu, pokud chybí) a přepsané adresy pro síť compose (`DB_HOST=mariadb`, `DB_PORT=3306`, `SMTP_HOST=mailpit`, `SMTP_PORT=1025`). `env_file` se nepoužívá, aby se do kontejneru nedostalo `DB_ROOT_PASSWORD`, port `${APP_PORT:-8080}:8080`, `restart: unless-stopped`
   - [x] Healthcheck kontejneru přes `GET /health` (v image je `wget` nebo `curl`) a `start_period` pro Flyway migrace
   - [x] Logy do volume (`./.logs` na hostu, `LOG_FILE` uvnitř kontejneru), aplikace loguje i na konzoli (`docker compose logs backend`)
   - [x] `.env.example`: `APP_PORT`; v komentáři vysvětlit, že `DB_PORT` a `SMTP_PORT` jsou porty na hostu a kontejner si v síti compose přepisuje na vnitřní
   - [x] Ověření: `docker compose up -d --build`, `GET /health`, `GET /health-db`, Swagger UI, e-mail s odkazem v Mailpitu a celá Bruno kolekce proti kontejneru
   - [x] Ověření, commit

Po implementaci každého kroku udělat commit do GIT.

**Obecné pravidlo: všechny kontejnery (databáze, testovací SMTP server apod.) se povinně vytvářejí přes `docker-compose.yml`. Žádné ruční `docker run`.**

## Upřesnění a rozhodnutí

### Technologie a konvence
- Java 25, Spring Boot 4.2, Maven (wrapper je již v projektu), MariaDB, Flyway, springdoc-openapi (Swagger UI), JWT přes Nimbus (`spring-security-oauth2-jose`, HS256). jjwt se nepoužívá, protože Spring Boot 4 má Jackson 3 a jjwt-jackson cílí na Jackson 2, BCrypt ze Spring Security.
- Kód (třídy, endpointy, chybové kódy, názvy sloupců) anglicky. Dokumentace (plan, README) česky.
- Základní balíček: `cz.osu.prf.kip.springboot7opr3demo`. Struktura balíčků (závazná):
  - `api/<domena>/<akce>/` (např. `api/health/live`, `api/health/db`, `api/user/create`, `api/user/list`, `api/auth/login`, `api/link/open`): **každý endpoint má vlastní balíček** s `XxxController`, `XxxRequest`, `XxxResponse` a `XxxUseCase` (VSA, jedna funkce = jeden controller + jeho use case). Response se mezi endpointy nesdílí, každý má svůj. Žádné controllery mimo `api/`.
  - `model/`: JPA entity a repository (`AppUser`, `AppUserRepository`, ...).
  - `services/`: univerzální služby bokem, které mohou sloužit různým use casům napříč celou aplikací (např. `EmailSender`, `JwtService`, `PasswordService`). `UseCase` do `services/` nepatří, ten vždy zůstává v `api/<feature>/` u svého controlleru. Službu tedy vytvářím, jen když dává smysl ji sdílet nebo oddělit.
  - `common/`: průřezové věci bez doménové logiky (global exception handling, security konfigurace, obecná konfigurace).
  - Balíček `health` byl po kroku 2 přesunut do `api/health`.
- Větev: hlavní větev je `main` (přejmenováno v kroku 1).

### Role a administrátor
- `AppUser` dostane pole `role` (`USER` / `ADMIN`). Registrace vždy vytváří `USER`.
- První admin se seedne při startu aplikace z `.env` (`ADMIN_EMAIL`, `ADMIN_PASSWORD`, heslo se uloží přes bcrypt). Pokud admin s daným emailem existuje, nic se nedělá.
- Role je součástí access tokenu (claim) a ověřuje se přes Spring Security (`hasRole`).
- Role se dá měnit endpointem `PUT /api/admin/users/{id}/role` (krok 9). Vždy musí zůstat alespoň jeden admin.

### HTTP metody a předávání parametrů
- Čtení (výpisy, hledání, stránkování) jde přes `GET` s query parametry (`page`, `size`, `sort`, `query`). Zvolil to uživatel.
- Zápis (`POST`, `PUT`, `DELETE`) bere parametry jako JSON v těle a výsledek vrací jako JSON.
- Výjimka z pravidla „vždy request-body": u `GET` request body není, proto `XxxRequest` pro čtení nese query parametry (`@ParameterObject`). U ostatních endpointů je `XxxRequest` vždy JSON tělo.
- Identifikátor záznamu u `PUT`/`DELETE`/`open` je v cestě (`/api/links/{id}`), zbytek v těle.

### Endpointy (návrh)
| Krok | Metoda a cesta | Popis | Přístup |
|---|---|---|---|
| 1 | `GET /health` | stav aplikace | veřejný |
| 2 | `GET /health-db` | `{ "connected": true, "responseTimeMs": 12 }` | veřejný |
| 3-4 | `POST /api/admin/users` | vytvoření uživatele (zatím bez hesla) | admin od kroku 6 |
| 3-4 | `GET /api/admin/users?page&size&query` | stránkovaný výpis uživatelů | admin od kroku 6 |
| 6 | `POST /api/auth/register` | registrace, bcrypt hash | veřejný |
| 6-7 | `POST /api/auth/login` | přihlášení | veřejný |
| 7 | `POST /api/auth/refresh` | nový access token + rotace refresh tokenu | veřejný (refresh token v těle) |
| 7 | `POST /api/auth/logout` | zneplatnění refresh tokenu | přihlášený |
| 8 | `POST /api/links` | přidání odkazu | přihlášený (vlastní) |
| 8 | `GET /api/links?page&size&query` | vlastní odkazy, hledání „contains" v titulku i URL najednou | přihlášený |
| 8 | `PUT /api/links/{id}` | úprava odkazu | vlastník |
| 8 | `DELETE /api/links/{id}` | smazání odkazu | vlastník |
| 8 | `POST /api/links/{id}/open` | zvýší `clickCount` o 1 (nic jiného) | vlastník |
| 8 | `GET /api/admin/users/{userId}/links?page&size&query` | odkazy konkrétního uživatele | admin |
| 8 | `GET /api/admin/links?page&size&query` | odkazy všech uživatelů | admin |
| 9 | `PUT /api/users/me/password` | změna vlastního hesla, tělo `{ "currentPassword": "...", "newPassword": "..." }` | přihlášený |
| 9 | `DELETE /api/users/me` | smazání sebe sama, tělo `{ "password": "..." }` | přihlášený (ne admin) |
| 9 | `DELETE /api/admin/users/{id}` | smazání uživatele | admin |
| 9 | `PUT /api/admin/users/{id}/role` | změna role uživatele, tělo `{ "role": "ADMIN" }` nebo `"USER"` | admin |
| 10 | `POST /api/auth/verify-email` | potvrzení e-mailu, tělo `{ "token": "..." }` | veřejný |
| 10 | `GET /api/auth/verify-email?token=...` | totéž pro klik na odkaz v e-mailu (výjimka z pravidla o `GET`, viz níže), od kroku 12 přesměruje na stránku frontendu | veřejný |
| 10 | `POST /api/auth/resend-verification` | znovu odešle potvrzovací e-mail, tělo `{ "email": "..." }` | veřejný |
| 11 | `POST /api/auth/forgot-password` | pošle e-mail s odkazem pro obnovu hesla, tělo `{ "email": "..." }`, vždy `202` | veřejný |
| 11 | `POST /api/auth/reset-password` | nastaví nové heslo, tělo `{ "token": "...", "newPassword": "..." }`, `204` | veřejný |
| 12 | `POST /api/auth/logout-all` | zneplatnění všech refresh tokenů uživatele (odhlášení ze všech zařízení) | přihlášený |
| 12 | `GET /api/links/{id}` | detail vlastního odkazu | vlastník |
| 12 | `GET /api/admin/users/{id}` | detail uživatele | admin |

- Admin má oddělené `/api/admin/*` endpointy s vlastními controllery a use cases. Běžné `/api/links/*` vždy pracují jen s odkazy přihlášeného uživatele, i pro admina.
- Cizí odkaz (jiný vlastník) vrací `404`, aby se nepotvrzovala jeho existence.
- Implementace kroku 8: balíčky `api/link/create`, `list`, `update`, `delete`, `open` (jen vlastní odkazy přihlášeného uživatele, i pro admina) a `adminlist`, `adminuserlist` (admin). Chyby `404 LINK_NOT_FOUND` (neexistuje nebo patří jinému) a `404 USER_NOT_FOUND` (admin hledá odkazy neexistujícího uživatele). Výpisy mají stejný wrapper a parametry jako seznam uživatelů, řazení `id, title, url, clickCount, createdAt` (výchozí `createdAt,desc`). Společný kód: `common/paging/SearchPattern` (contains vzor) a `SortParser` (whitelist řazení), používá je i seznam uživatelů.
- URL odkazu musí být `http://` nebo `https://` bez mezer (max 2048 znaků), titulek max 255. Nepovolují se tedy schémata jako `javascript:`.
- `open` zvýší `click_count` jedním `UPDATE ... SET click_count = click_count + 1` (bez čtení a zápisu), měnící se jen čítač, ne `updated_at`. Ověřeno 30 souběžnými voláními.
- Vytvoření odkazu ověřuje, že uživatel z access tokenu stále existuje (jinak `401`), viz krok 9.
- Hledání: jeden parametr `query`, SQL `LIKE %query%` nad `title` OR `url` (case-insensitive, escapování `%` a `_`). Bez `query` vrací vše.
- Seznam uživatelů (krok 4) má i filtr `query` (contains v e-mailu, case-insensitive, `%`, `_` a `!` se escapují) a řazení `sort=pole[,asc|desc]` s whitelistem `id, email, role, createdAt`. Při řazení se přidává `id` jako tie-breaker, aby stránky byly stabilní. Obecný wrapper je `common/paging/PageResponse`.
- Stránkování: `page` od 0, `size` výchozí 20 a maximum 100, řazení whitelistem polí. Odpověď `{ content, page, size, totalElements, totalPages }`.

### Datový model
- `app_user`: `id`, `email` (unique), `password_hash`, `role`, `created_at`.
- `favorite_link`: `id`, `user_id` (FK), `title`, `url`, `click_count` (výchozí 0), `created_at`, `updated_at`.
- `refresh_token`: `id`, `user_id` (FK), `token_hash` (ukládá se hash tokenu, ne token), `expires_at`, `revoked`, `created_at`.
- Krok 10: `app_user` dostane `email_verified` (boolean, výchozí `false`). Nová tabulka `email_verification_token`: `id`, `user_id` (FK), `token_hash`, `expires_at`, `used_at`, `created_at`. Migrace nastaví `email_verified = true` stávajícím uživatelům a seedovaný admin je ověřený vždy.
- Krok 11: tabulka `password_reset_token`: `id`, `user_id` (FK), `token_hash`, `expires_at`, `used_at`, `created_at`.
- Schéma spravuje výhradně Flyway (`ddl-auto=validate`). Vypnout `open-in-view`.
- Od kroku 3 aplikace při startu spouští Flyway, takže databáze musí běžet (`docker compose up -d`), jinak start selže. `/health-db` pak hlásí `503` jen při výpadku za běhu. `contextLoads` test také potřebuje běžící DB.
- E-mail se ukládá trimnutý a malými písmeny.
- V kroku 3 je `password_hash` prázdný řetězec, takže sloupec je `NOT NULL`. V kroku 6 se doplní skutečný hash.

### Zabezpečení (kroky 6 a 7)
- Implementace kroku 6: `SecurityConfig` (stateless, CSRF vypnuté, veřejné jsou `/health*`, Swagger, `POST /api/auth/register` a `/login`, `/api/admin/**` jen role `ADMIN`, vše ostatní přihlášený), `JwtAuthenticationFilter` (neplatný token jen ignoruje, `401` pak vrátí entry point), `RestAuthenticationEntryPoint` (`401 UNAUTHORIZED`) a `RestAccessDeniedHandler` (`403 FORBIDDEN`) v jednotném formátu a s kódem pro log, `JwtService` ve `services/`, `AdminSeeder` v `common/security`.
- Token obsahuje jen `sub` (id uživatele), `role`, `iat`, `exp`. Žádný e-mail. Oprávnění se při požadavku neověřuje v DB, platí do expirace tokenu.
- Registrace: heslo 8 až 72 znaků (limit bcryptu je 72 bajtů) s alespoň jedním písmenem a jednou číslicí. Login vrací `accessToken`, `tokenType`, `expiresInSeconds` a `user` (id, e-mail, role). Uživatel vytvořený adminem bez hesla se přihlásit nemůže.
- Login při neznámém e-mailu srovnává s fiktivním hashem, aby se odpověď nelišila časem.
- Krok 6: login vrací jeden token, ověřuje se filtrem v `Authorization: Bearer ...`. V kroku 7 se nahradí dvojicí access + refresh.
- Krok 7: access token je krátký (výchozí 5 min), refresh dlouhý (výchozí 7 dní). Obojí v `.env`: `JWT_SECRET`, `JWT_ACCESS_TTL_MINUTES`, `JWT_REFRESH_TTL_DAYS`.
- Implementace kroku 7: refresh token je JWT s `token_type=refresh` a `jti`, access token má `token_type=access`. Filtr přijímá jen access token, `/refresh` jen refresh token. V tabulce `refresh_token` je SHA-256 hash tokenu. Logika je v `RefreshTokenService` (`services/`), pravidla rotace v `AuthRefreshUseCase`.
- Refresh: `POST /api/auth/refresh` s `{ "refreshToken": "..." }`. Chyby: `401 INVALID_REFRESH_TOKEN` (neplatný podpis, expirovaný, neznámý, špatný typ nebo smazaný uživatel) a `401 REFRESH_TOKEN_REUSED` (už použitý nebo odhlášený token, zneplatní všechny refresh tokeny uživatele). Zneplatnění tokenu je atomické (`UPDATE ... WHERE revoked = false`), takže dva souběžné refreshe stejným tokenem neprojdou oba.
- Logout: `POST /api/auth/logout` s access tokenem a `{ "refreshToken": "..." }`, vrací `204`. Neznámý token nebo token jiného uživatele tiše ignoruje. Access token zůstává platný do expirace (je stateless).
- Expirované tokeny uživatele se mažou při vydání nového refresh tokenu.
- Refresh rotuje: starý token se označí jako `revoked`, vydá se nový. Použití už revokovaného tokenu je podezřelé a zneplatní všechny refresh tokeny uživatele.
- Při refreshu se ověří podpis, expirace, existence tokenu v DB a že uživatel stále existuje.
- Neúspěšné přihlášení vrací obecnou chybu `401` bez rozlišení „špatný email" a „špatné heslo".

### Správa uživatelů (krok 9)
- Co uživatel mění: jen heslo. E-mail je přihlašovací identita a nemění se. Admin cizího uživatele neupravuje, jen ho maže a mění mu roli.
- Změna hesla i smazání sebe sama vyžadují aktuální heslo v těle requestu (ochrana proti zneužití odcizeného access tokenu). Špatné heslo vrací `401 INVALID_CREDENTIALS`, stejně jako login.
- Po změně hesla se zneplatní všechny refresh tokeny uživatele, takže se musí na ostatních zařízeních znovu přihlásit. Již vydaný access token platí do expirace (je stateless).
- Nové heslo podléhá stejným pravidlům jako při registraci (8 až 72 znaků, písmeno i číslice, max 72 bajtů) a musí se lišit od současného (`400 PASSWORD_UNCHANGED`).
- Mazání sebe sama: běžný uživatel ano. Administrátor ne (`409 ADMIN_CANNOT_DELETE_SELF`), aby systém nezůstal bez admina. Pokud jiný admin smaže seedovaného admina, při dalším startu aplikace se znovu vytvoří z `.env` (`AdminSeeder`).
- Mazání adminem: smí smazat kohokoliv kromě sebe (`409 CANNOT_DELETE_SELF`), včetně jiných adminů. Neexistující `id` je `404`.
- Mazání je fyzické (`DELETE`). Odkazy a refresh tokeny se odstraní kaskádově na úrovni DB, ne v kódu.
- Smazaný uživatel může mít ještě platný access token (max 5 minut). Chráněné endpointy, které pracují s uživatelem, proto musí počítat s tím, že v DB už není, a vrátit `401`, ne `500`.
- Změna role (`PUT /api/admin/users/{id}/role`): admin může druhého uživatele povýšit na `ADMIN` nebo mu roli odebrat (`USER`). Sám sobě roli měnit nesmí (`409 CANNOT_CHANGE_OWN_ROLE`), takže se nelze „odadminovat" omylem.
- Vždy alespoň jeden admin: před odebráním role i před smazáním admina se spočítají admini v DB. Pokud by po operaci žádný nezbyl, vrací se `409 LAST_ADMIN_REQUIRED`. Samotná pravidla „ne sobě" nestačí, protože access token odebraného admina platí ještě až 5 minut a ten mohl smazat nebo degradovat posledního zbývajícího admina. Souběžné operace se serializují zámkem na řádcích adminů (`SELECT ... FOR UPDATE`, v JPA `@Lock(PESSIMISTIC_WRITE)`) v jedné transakci.
- Po změně role se zneplatní refresh tokeny cílového uživatele. Nová role se pak projeví po novém přihlášení (access token nese starou roli až do expirace).
- `AdminSeeder` při startu loguje varování (`WARN`): při vytvoření seedovaného admina upozorní, že účet pochází z `.env` (změnit heslo), že musí vždy existovat alespoň jeden admin a že smazaný seedovaný admin se při dalším startu vytvoří znovu. Další `WARN` vznikne, pokud po seedu není v DB žádný admin (není nastaveno `ADMIN_EMAIL`/`ADMIN_PASSWORD`). V logu není e-mail ani heslo.
- Smazání i změna role se logují bez e-mailu, jen s id uživatele.
- Implementace kroku 9: balíčky `api/user/changepassword`, `deleteself`, `delete` (admin) a `changerole` (admin), sdílená logika hesel je v `services/PasswordService` (hash, kontrola 72 bajtů, porovnání), používá ji i registrace. `AppUserRepository.findAllByRole` zamyká řádky adminů (`PESSIMISTIC_WRITE`).
- Pozor na JPA: `@Modifying` dotazy s `clearAutomatically` mažou persistence context a zahodily by neuložené změny entity (např. nový hash hesla), proto mají i `flushAutomatically = true`. Chyba se projevila právě u změny hesla a byla odhalena testem „staré heslo už nefunguje".
- Ověřeno: změna hesla (staré heslo a refresh token `401`, nové heslo funguje), smazání sebe (odkazy, refresh tokeny i uživatel zmizí z DB, zastaralý access token `401`), admin maže a mění role, pravidla „ne sám sobě" a `LAST_ADMIN_REQUIRED` (scénář: admin B degraduje A, zastaralý token A pak nemůže degradovat ani smazat B). Varování seederu při vytvoření admina ověřeno, varování „žádný admin v DB" ověřeno nebylo (vyžaduje prázdnou DB).

### Potvrzení e-mailu (krok 10)
- Registrace uloží uživatele s `email_verified = false`, vygeneruje náhodný token (min. 32 B, kryptograficky silný), uloží jeho hash a pošle e-mail s odkazem `${APP_BASE_URL}/api/auth/verify-email?token=...`. Platnost tokenu výchozí 24 h (`EMAIL_VERIFICATION_TTL_HOURS`).
- Přihlášení neověřeného uživatele vrací `403` s kódem `EMAIL_NOT_VERIFIED`. Refresh a ostatní chráněné endpointy ho také nepustí.
- Potvrzení: token je jednorázový. Neplatný nebo neexistující token `400` (`INVALID_VERIFICATION_TOKEN`), expirovaný `410` (`VERIFICATION_TOKEN_EXPIRED`), opakované potvrzení už ověřeného účtu je idempotentní `200`.
- `resend-verification` zneplatní předchozí nepoužité tokeny a vždy vrací `202` bez ohledu na to, jestli email existuje (nesmí prozradit registrované adresy). Omezit četnost (např. jednou za minutu na uživatele).
- `GET verify-email` je záměrná výjimka z pravidla o `GET` čtení: je to cíl odkazu v e-mailu a nelze z něj poslat JSON tělo. Stejnou logiku sdílí s `POST` stejný use case.
- Odeslání e-mailu nesmí shodit registraci: chyba SMTP se zaloguje a uživatel může použít `resend-verification`. Odesílání může běžet asynchronně (`@Async`).
- Závislost `spring-boot-starter-mail`. Pro vývoj běží testovací SMTP server (Mailpit) jako další služba v `docker-compose.yml` (SMTP `1025`, web UI `8025`).
- Implementace kroku 10: `EmailVerificationService` (token 256 bitů, uložen jako SHA-256 hash, starší nepoužité tokeny se při vydání nového smažou) a `EmailSender` ve `services/`. E-mail se odesílá událostí `VerificationEmailEvent` až po commitu transakce (`@TransactionalEventListener(AFTER_COMMIT)`) a asynchronně (`@Async`). Selhání SMTP se zaloguje jen jako id uživatele a typ chyby (zpráva výjimky by mohla obsahovat adresu) a registraci nezruší. `AuthVerifyEmailUseCase` sdílí `POST` a `GET` controller v `api/auth/verifyemail`.
- Přihlášení neověřeného uživatele vrací `403 EMAIL_NOT_VERIFIED` až po kontrole hesla (špatné heslo je pořád `401`), takže nelze zjišťovat, které e-maily existují. Refresh vrací `403` ještě před spotřebováním tokenu. Uživatelé z doby před migrací `V5`, seedovaný admin a uživatelé vytvoření adminem (`POST /api/admin/users`) jsou ověření rovnou.
- Odkaz v e-mailu obsahuje token v query stringu. Ten se nikdy neloguje (log obsahuje cestu bez query).

### Obnova hesla (krok 11)
- Postup uživatele: na frontendu zadá e-mail (`forgot-password`), dostane e-mail s odkazem na stránku frontendu `FRONTEND_PASSWORD_RESET_URL?token=...`, tam zadá nové heslo a frontend zavolá `reset-password`. Odkaz tedy neukazuje přímo na API, protože k nastavení hesla je potřeba formulář.
- `forgot-password` nesmí prozradit, které e-maily jsou registrované: odpověď je pro každou adresu `202` se stejným textem. Reálně se e-mail pošle jen tehdy, když účet existuje, má potvrzený e-mail a od posledního e-mailu uplynula minuta. Neověřený účet tak e-mail pro obnovu nedostane a má použít `resend-verification`. Účet vytvořený adminem bez hesla se tím dá aktivovat (e-mail už je považován za ověřený), čímž se řeší i dosavadní díra v `POST /api/admin/users`.
- Token: 256 bitů z `SecureRandom`, v databázi jen SHA-256 hash, platnost `PASSWORD_RESET_TTL_MINUTES` (výchozí 30, kratší než u potvrzení e-mailu, protože dává přístup k účtu). Jednorázový. Vydání nového tokenu zneplatní starší nepoužité.
- `reset-password`: neznámý nebo už použitý token `400 INVALID_RESET_TOKEN`, expirovaný `410 RESET_TOKEN_EXPIRED`, slabé heslo `400 VALIDATION_ERROR`, úspěch `204`. Nové heslo smí být shodné se starým, protože staré heslo se nezná.
- Po resetu se zneplatní všechny refresh tokeny uživatele (kdo měl cizí relaci, je z ní odhlášen po vypršení access tokenu, max 5 minut). Samotný reset nevydává tokeny, uživatel se musí přihlásit novým heslem.
- Odeslání e-mailu je asynchronní a až po commitu (`PasswordResetEmailEvent`), selhání SMTP se zaloguje jen jako id uživatele a typ chyby a odpověď `202` to neovlivní. Token se nikdy neloguje (log obsahuje cestu bez query a e-mail se do logu nedostane).
- Pozor na únik tokenu: odkaz obsahuje token v query stringu, který se může objevit v historii prohlížeče a v hlavičce `Referer`. Stránka frontendu proto má token po načtení odstranit z adresy a nesmí načítat cizí skripty. Alternativou je token v části za `#`, kterou prohlížeč neposílá serveru.
- Implementace kroku 11: balíčky `api/auth/forgotpassword` a `resetpassword`, logika tokenů v `PasswordResetService` (`services/`), e-maily v `EmailSender` (společná metoda `send`, takže potvrzení i reset sdílejí zpracování chyb). `markUsed` je jeden podmíněný `UPDATE` a token se tak spotřebuje nejvýš jednou.
- Souběh a izolace transakcí: při prvním testu souběžných resetů jedním tokenem skončily všechny ostatní požadavky `500`. MariaDB 11.6 a novější má při `REPEATABLE READ` zapnutou „snapshot isolation" a podmíněný `UPDATE` řádku, který mezitím změnila jiná transakce, hlásí chybu „Record has changed since last read" místo 0 upravených řádků. Stejný problém měla i rotace refresh tokenů z kroku 7. Řešení je `spring.datasource.hikari.transaction-isolation=TRANSACTION_READ_COMMITTED`. Po změně projde jeden požadavek a ostatní dostanou `400` (reset) resp. `401` (refresh). Čítač otevření odkazu zůstal správný (30 souběžných volání dalo 31).
- Bezpečnostní omezení: bez omezení pokusů (plánované později) lze `forgot-password` zneužít k zahlcení cizí schránky, proto platí limit jednou za minutu na uživatele.

### Dodělávky (krok 12)
- Odhlášení ze všech zařízení: `POST /api/auth/logout-all` je jen tenká vrstva nad `RefreshTokenService.revokeAll`. Už vydané access tokeny platí do expirace (max 5 minut), jako u ostatních operací.
- Detail odkazu používá stejnou kontrolu vlastnictví jako úprava a mazání (`findByIdAndUserId`), takže cizí odkaz je `404`, ne `403`. Detail uživatele je v `/api/admin/**`, tedy jen pro admina.
- Duplicitní odkazy se posuzují podle URL, ne podle titulku, a jen v rámci jednoho uživatele (různí uživatelé si mohou uložit stejnou URL). Sloupec `url` (až 2048 znaků) nelze v MariaDB s `utf8mb4` unikátně indexovat (limit klíče 3072 bajtů), proto se unikátní index staví nad `url_hash`, SHA-256 normalizované URL. Normalizace je záměrně jednoduchá a stejná v Javě i v SQL: `trim`, celá URL malými písmeny, odstranění koncového `/`. Důsledek: cesty lišící se jen velikostí písmen (technicky různé URL) se berou jako duplicita. Pro výukovou aplikaci je to přijatelný kompromis a je potřeba ho zmínit v dokumentaci API.
- Migrace `V7` nejdřív doplní `url_hash` všem existujícím řádkům (`SHA2(...)` se stejnou normalizací), potom odstraní už existující duplicity a teprve nakonec vytvoří unikátní index `(user_id, url_hash)`, jinak by index selhal. Z duplicit zůstane nejstarší záznam a čítače kliků ostatních se k němu přičtou. Migraci ověřit na databázi, do které se duplicity předem vloží.
- Implementace kroku 12: balíčky `api/auth/logoutall`, `api/link/detail`, `api/user/detail`; `LinkUrlNormalizer` je statická pomocná třída ve `services/`; CORS je bean `corsConfigurationSource` v `SecurityConfig`.
- Migrace `V7` byla ověřena na databázi, do které se před spuštěním vložily duplicity (stejná URL psaná jako `https://Dup.Example.com/A/`, `.../a` a `.../a///`): zůstal nejstarší odkaz, jeho čítač je součet všech tří (6), odkaz s jinou URL zůstal a stejná URL jiného uživatele také. Hash vypočtený v Javě se shoduje s hashem z SQL, takže Java po migraci duplicitu migrovaného řádku pozná. Nesrovnalost může vzniknout jen u URL s nelatinskými znaky, kde se `LOWER` v MariaDB a `toLowerCase` v Javě mohou lišit. Pro takové URL by migrovaný řádek a nově vytvořený mohly projít jako různé.
- Souběh při vytváření stejné URL (5 paralelních požadavků) skončil jedním `201` a čtyřmi `409`. O výsledku rozhoduje unikátní index, kód ho jen překládá na `409 LINK_ALREADY_EXISTS`.
- Přesměrování po potvrzení e-mailu: uživatel klikne na odkaz v e-mailu v prohlížeči a JSON mu nic neřekne. `GET /api/auth/verify-email` proto odpoví `302` na `FRONTEND_EMAIL_VERIFIED_URL` s parametrem `status` (`verified`, `already-verified`, `expired`, `invalid`). Token se do adresy nikdy nepřidává a cíl přesměrování je jen hodnota z konfigurace (žádný parametr z requestu), takže nevzniká otevřené přesměrování. Frontend stránka si podle `status` zobrazí hlášku a případně nabídne „poslat e-mail znovu". `POST /api/auth/verify-email` vrací dál JSON. Není-li adresa nastavená, `GET` vrací JSON jako v kroku 10. Při testu v Bruno je nutné přesměrování nenásledovat (`maxRedirects: 0`), aby šlo ověřit hlavičku `Location`.
- Ověřeno: povolený frontend dostane na preflight (`OPTIONS`) `200` s hlavičkami `Access-Control-Allow-*`, cizí původ dostane `403 Invalid CORS request` (preflight i běžný požadavek), požadavek bez hlavičky `Origin` (curl, server-to-server) CORS neovlivní. Po zapnutí přesměrování vrací `GET /api/auth/verify-email` `302` a hlavičku `Location` s `status=verified`, `already-verified`, `expired` (ověřeno ručně) nebo `invalid` (špatný i chybějící token). Token se do adresy ani do logu nedostane.
- CORS: dosud nebyl nastavený (`cors(withDefaults())` bez konfigurace nic nepovolí), takže by prohlížečový frontend na jiném původu nefungoval. Povolené původy jsou jen z konfigurace (`CORS_ALLOWED_ORIGINS`, čárkou oddělené, např. `http://localhost:5173,http://localhost:3000`), žádné `*`. Cookies se nepoužívají, takže `allowCredentials` zůstává vypnuté. Nepovolený původ dostane odpověď Spring `403 Invalid CORS request` (generovanou CORS filtrem před aplikačním handlerem, bez jednotného chybového objektu).

### Kontejner backendu (krok 13)
- Image se staví z `Dockerfile` v kořeni projektu a služba `backend` je v `docker-compose.yml`. Jiný způsob spouštění kontejnerů se nepoužívá.
- Build probíhá uvnitř Dockeru (vícestupňový), aby vývojář nepotřeboval lokální JDK. Testy se v image nespouští (potřebují databázi), spouštějí se zvlášť přes `./mvnw verify`.
- Hodnoty z `.env` dostane kontejner přes výčet proměnných v `environment` (compose je do něj dosadí z `.env`), ne přes `env_file`. Výčet je záměrný: kontejner nedostane `DB_ROOT_PASSWORD` ani nic jiného, co nepotřebuje. U nepovinných proměnných jsou ve výčtu stejné výchozí hodnoty jako v `application.properties`, protože prázdná proměnná prostředí přebije výchozí hodnotu z placeholderu (`${X:výchozí}`) a aplikace by dostala prázdný řetězec. Soubor `.env` se do image nekopíruje (patří do `.dockerignore`), takže v image nejsou žádná tajemství. `spring.config.import=optional:file:.env` proto v kontejneru nic nenajde a vše se čte z proměnných prostředí. Při přidání nové proměnné do `.env` je nutné ji přidat i do výčtu v `docker-compose.yml`.
- Pozor na porty: `DB_PORT` a `SMTP_PORT` v `.env` jsou porty na hostu. Uvnitř sítě compose se služby oslovují jménem a vnitřním portem, proto `environment` u služby `backend` nastaví `DB_HOST=mariadb`, `DB_PORT=3306`, `SMTP_HOST=mailpit`, `SMTP_PORT=1025`. `environment` má přednost před `env_file`.
- Lokálně spuštěná aplikace (IDE, `./mvnw spring-boot:run`) a kontejner `backend` používají stejný port `8080`, nemohou běžet současně. Pro vývoj stačí zastavit kontejner (`docker compose stop backend`).
- Kontejner běží pod nepřivilegovaným uživatelem `app` (uid 10001) a nemá zapisovatelné nic kromě složky s logy. Složka `./.logs` je připojená z hostitele. Na Linuxu musí být zapisovatelná pro uid 10001 (`mkdir -p .logs && sudo chown 10001 .logs`), na Docker Desktop (Windows, macOS) to řeší Docker sám.
- Implementace kroku 13: `Dockerfile` (stage `build` na `eclipse-temurin:25-jdk` s cache závislostí, stage runtime na `eclipse-temurin:25-jre` s `curl` pro healthcheck, výsledný image má asi 635 MB), `.dockerignore`, služba `backend` v `docker-compose.yml` (`depends_on` na zdravou databázi a Mailpit, healthcheck na `/health`, `stop_grace_period` 30 s), `server.shutdown=graceful` v `application.properties`. Build: `docker compose build backend`, start: `docker compose up -d --build`.
- Ověřeno proti kontejneru: `/health`, `/health-db`, Swagger, `docker inspect` (uživatel `app`, v prostředí není `DB_ROOT_PASSWORD`), log se zapisuje do `./.logs/app.log` na hostiteli, řádné ukončení (`docker compose stop`, JVM zavře databázový pool, kód 143 je u Javy po `SIGTERM` normální) a celá Bruno kolekce (149 z 149 requestů). Kontejnery se spouštěly jen přes `docker-compose.yml`.
- Nález při tomto kroku: od kroku 6 Spring Boot vytvářel výchozího uživatele s vygenerovaným heslem a tiskl ho do logu (`Using generated security password`). Přihlásit se jím nešlo (basic ani formulářové přihlášení jsou vypnuté), ale heslo v logu je zbytečné. Opraveno beanem `UserDetailsService`, který nikoho nenajde (`SecurityConfig`), takže se výchozí uživatel nevytváří.

### Chyby (global exception handling)
- `@RestControllerAdvice` vrací jednotný objekt `{ timestamp, status, error, code, message, path, details[] }`.
- Mapování: validace `400`, nevalidní JSON `400`, neautentizovaný `401`, nedostatečná role `403`, nenalezeno `404`, duplicitní email `409`, ostatní `500` bez úniku interních detailů.
- Security filtry (`AuthenticationEntryPoint`, `AccessDeniedHandler`) vracejí stejný formát.

### Konfigurace a prostředí
- `application.properties` čte proměnné přes `${DB_URL}` apod. Spring Boot načítá `.env` přes `spring.config.import=optional:file:.env[.properties]`.
- Image databáze: `mariadb:11.8`. Na vývojovém stroji už běží jiný Mailpit na portech 1025/8025, v kroku 10 je potřeba počítat s kolizí portů (konfigurovatelné přes `.env`).
- Kontejnery se povinně tvoří přes `docker-compose.yml` v kořeni (nyní MariaDB, od kroku 10 i Mailpit). Hodnoty bere z `.env`. `.env` je v `.gitignore`, `.env.example` se commituje.
- Proměnné: `LOG_FILE` (volitelná, výchozí `./.logs/app.log`), `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `DB_ROOT_PASSWORD`, `JWT_SECRET`, `JWT_ACCESS_TTL_MINUTES`, `JWT_REFRESH_TTL_DAYS`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`.
- Krok 10: `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD`, `SMTP_AUTH`, `SMTP_STARTTLS`, `MAIL_FROM`, `APP_BASE_URL`, `EMAIL_VERIFICATION_TTL_HOURS`. Ve `.env.example` výchozí hodnoty míří na Mailpit (`localhost:1025`, bez autentizace). Navíc `MAILPIT_UI_PORT` (výchozí `8025`). `SMTP_PORT` používá docker-compose jako port na hostu i aplikace jako cílový port, takže při kolizi stačí změnit tuto jednu hodnotu (a `MAILPIT_UI_PORT`).
- Krok 11: `FRONTEND_PASSWORD_RESET_URL` (stránka frontendu pro nové heslo, výchozí `http://localhost:5173/reset-password`) a `PASSWORD_RESET_TTL_MINUTES` (výchozí `30`).
- Krok 12: `FRONTEND_EMAIL_VERIFIED_URL` (stránka frontendu po potvrzení e-mailu, volitelná) a `CORS_ALLOWED_ORIGINS` (povolené frontendy, čárkou oddělené).
- Krok 13: `APP_PORT` (port backendu na hostu, výchozí `8080`).

### Logování (krok 5)
- Konfigurace jen v `application.properties` (Spring Boot logging): konzole + soubor `./.logs/app.log` (`logging.file.name=${LOG_FILE:./.logs/app.log}`), rotace `logging.logback.rollingpolicy.*` (`max-file-size=10MB`, `max-history=14`, `total-size-cap=200MB`; archivy se jmenují `app.log.yyyy-MM-dd.N.gz`). Složka `.logs/` je v `.gitignore`.
- Rozdělení práce: `RequestLoggingInterceptor` (`HandlerInterceptor`, registrovaný přes `WebMvcConfigurer`) loguje příchozí request. `ResponseLoggingFilter` (`OncePerRequestFilter` s nejvyšší prioritou, před Spring Security) loguje výsledek: metoda, cesta, status, čas v ms a případně chybový kód. Filtr vidí i odpovědi, které interceptor nezachytí (neexistující cesta `404`, `401`/`403` ze Security).
- Logují se jen cesty `/api/**`, `/health*`, `/swagger-ui.html` a `/v3/api-docs/**`. Ostatní (např. statické soubory Swagger UI) se nelogují.
- Příklad řádků: `--> POST /api/admin/users` a `<-- POST /api/admin/users 409 (34 ms) code=EMAIL_ALREADY_EXISTS`. Požadavky, které nemají handler (neexistující cesta, `401`/`403` ze Security), mají jen řádek `<--` z filtru. Logger `http.request` patří interceptoru, `http.response` filtru.
- Citlivé údaje se nelogují nikdy: žádná hesla, tokeny, e-maily, hlavičky `Authorization`, query string ani těla requestů a response. Z cesty se tedy bere jen `getRequestURI()` bez query. Pozor na cesty obsahující identifikátory: mohou být jen číselné ID, nikdy e-mail.
- Chybový kód se předává přes atribut requestu, který nastaví `GlobalExceptionHandler` (a později i security handlery). Úroveň všech těchto řádků je INFO.

### Bruno
- Spuštění z terminálu: `cd .bruno` a `npx @usebruno/cli run --env local` (spustí všechny requesty podle `seq`, vyžaduje běžící aplikaci, DB a Mailpit). Pokud jsou porty Mailpitu jiné než výchozí, přidat `--env-var mailpitUrl=http://localhost:<MAILPIT_UI_PORT>`. Stav k poslednímu kroku: 149 requestů, všechny projdou. Requesty, které ověřují přesměrování, volají `req.setMaxRedirects(0)`, aby viděly `302` a hlavičku `Location`.
- Kolekce ve složce `.bruno/` v kořeni projektu. Každý endpoint má request se skripty/testy (`assert`, `tests`). Prostředí `local` s `baseUrl`. Z loginu se tokeny ukládají do proměnných pro další requesty.
- Každý krok doplní do kolekce své requesty, včetně negativních případů (401, 403, 404, 409, 400).

### Testy
- Plán testy výslovně nevyžaduje. Ověřování jede přes Bruno. Doplním jen minimální testy tam, kde jsou levné (např. kontext se načte), a jednotkové testy use casů jen když o ně požádáš.

### Postup a commity
- Každý z 13 kroků je jeden commit s popisem kroku. Před commitem ověřit build (`./mvnw verify`) a spustit relevantní Bruno requesty.











