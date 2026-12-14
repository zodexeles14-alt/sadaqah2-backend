# Sadaqah backend (Spring Boot + Postgres/Neon)

## Setup
1. Run `schema.sql` once in the Neon SQL editor.
2. Copy `.env.example` to `.env` (same folder as `pom.xml`) and fill in real values. `.env` is git-ignored.
3. Run `SadaqahApplication` from IntelliJ (working directory = project root).

## Endpoints
| Method | Path | Access |
|---|---|---|
| POST | /api/donations | public (Flutter app) |
| POST | /api/donations/webhook/complete | needs `verif-hash` header = FLW_WEBHOOK_HASH |
| POST | /api/users/register | needs `X-Admin-Key` header = ADMIN_REGISTER_KEY |
| POST | /api/users/login | public |

Set the same secret hash in Flutterwave dashboard -> Settings -> Webhooks, and point the webhook URL to
`https://YOUR-DOMAIN/api/donations/webhook/complete`.
