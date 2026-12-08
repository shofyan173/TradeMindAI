# TradeMind AI Pro
Native Android Kotlin + Jetpack Compose. Minimum Android 8.0 (API 26), JDK 17.

## Current repository baseline
- Dashboard with synthetic BTC/USD clearly labelled DEMO (not a live quote).
- Local EMA, RSI, MACD and heuristic signal.
- Local educational chat.
- Optional Accessibility Service; user enables it manually. Password fields are skipped and screen text is not uploaded or persisted.

## Pro foundation added
- Provider-neutral realtime assistant contract for bilingual Indonesian/English sessions, voice, camera and screen channels.
- Explicit barge-in contract through `cancelOutput()`.
- Trading assistant policy requiring evidence, timeframe, uncertainty, invalidation and risk discussion.
- Position-risk calculator (cash risk, estimated units, reward/risk).
- Price alert rule evaluator that rejects stale/future snapshots.

## Not yet live / important limitations
The realtime transport is an interface only: no model provider, backend token service, websocket/WebRTC session, or API credentials are configured.
There is no live market-data provider, background alert worker/notification, camera streaming, or MediaProjection screen capture implementation yet. The risk calculator is a planning aid, not an order-sizing guarantee. Alerts require a trusted market feed and deduplication/persistence.
Never put provider API keys in the Android APK. The next integration step is a backend that issues short-lived session tokens, followed by the Android realtime transport. Camera and screen capture must be explicitly started by the user and stopped visibly; Android MediaProjection requires consent for every session.

## Build
Open in Android Studio with JDK 17, sync Gradle, then run the app on an Android 8+ device or emulator. CI build status must be checked in GitHub Actions; repository commits alone do not mean an APK has been built.

## Disclaimer
TradeMind AI provides educational market analysis, not guaranteed predictions or investment advice.
