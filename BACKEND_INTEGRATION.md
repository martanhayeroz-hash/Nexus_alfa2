# NEXUS backend integration checklist

## Suggested service layout
- Supabase Auth: user registration and sessions.
- Supabase Postgres: profiles, friendships, groups, channels, feedback, moderation cases, wallet ledger.
- Supabase Realtime: chat and channel updates.
- Supabase Storage: user media with strict bucket policies and signed URLs.
- A small trusted HTTPS backend (for example, Supabase Edge Functions): token transfers, AI proxy, gift acceptance/refusal, referral validation, moderation decisions, payment verification.
- AI provider: called only by the backend. Provider keys stay server-side.
- Store billing: integrate each store's supported billing SDK and verify purchase receipts on the backend.

## Before connecting a service
1. Create development and production projects separately.
2. Enable email/phone verification and sensible session expiry.
3. Write row-level security (RLS) policies before enabling client access.
4. Keep service-role and provider secrets out of Android resources, source code, GitHub Actions logs, and APK.
5. Add rate limits, audit logs, backups, abuse reporting, and account recovery.
6. Test with dummy accounts and no real money first.

## Suggested implementation order
1. Auth + profile + feedback submission.
2. Friends + private text chat + block/report.
3. Groups/channels + media storage + quotas.
4. Server-authoritative wallet ledger + gift workflow.
5. AI proxy + per-user quotas.
6. Owner dashboard + moderation evidence + appeals.
7. Payment integration and store-policy review.

## Safety and fairness
- Do not automatically punish users based only on an AI guess.
- Keep an auditable reason and evidence reference for moderation decisions.
- Let users appeal; redact private information about other users.
- Token balances must be derived from an immutable server-side ledger, never trusted from the app.
- A rejected Premium gift should trigger a server-side idempotent refund to the sender.
- Negative token balances require a carefully designed policy; never use them to block essential safety or appeal functions.
