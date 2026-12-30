# Draft NEXUS API contract

All routes below are examples for the future NEXUS backend. They are not implemented or reachable in this APK yet. Use HTTPS and authenticated sessions.

## Auth and profile
- `POST /v1/profile/bootstrap`
- `GET /v1/profile/me`
- `PATCH /v1/profile/me`

## Feedback
- `POST /v1/feedback` — category, message, app_version
- `GET /v1/feedback/{id}` — status and owner response
- `POST /v1/feedback/{id}/appeal`

## Social
- `POST /v1/friends/requests`
- `POST /v1/friends/requests/{id}/accept`
- `GET /v1/friends`
- `POST /v1/chats/{id}/messages`
- `POST /v1/groups`
- `POST /v1/channels`

## Wallet and gifts
- `GET /v1/wallet`
- `POST /v1/gifts/premium` — recipient, duration
- `POST /v1/gifts/{id}/accept`
- `POST /v1/gifts/{id}/reject`
- `POST /v1/wallet/transfers`

Every money/token mutation must be authenticated, authorized, rate-limited, idempotent, and recorded in a server-side ledger.

## AI
- `POST /v1/ai/chat` — message and optional device context
- The backend checks daily quota and calls the AI provider. Never call the provider with a secret key embedded in the APK.

## Owner and moderation
- `GET /v1/owner/cases`
- `POST /v1/owner/cases/{id}/decision`
- `POST /v1/moderation/cases/{id}/appeal`

Owner routes require server-side role checks and strong authentication. Hiding a button in the Android app is not access control.
