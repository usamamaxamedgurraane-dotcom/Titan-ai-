# TITAN AI for Android

TITAN AI is a native Android business intelligence app with five built-in areas:

- **Executive Intelligence** — on-demand Gemini leadership briefings.
- **Specialized AI Agents** — strategy, risk, operations, and people guidance.
- **Finance & Forecasting** — an on-device 12-month revenue and operating-profit estimate with locally saved scenarios.
- **Global Communication** — Gemini translation to Somali, English, Arabic, French, Swahili, and Spanish.
- **Security & Governance** — encrypted Gemini API-key storage and local forecast management.

## Build

Use JDK 17 or newer and Android SDK Platform 35:

```sh
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Gemini setup

Install the app, open **Security & Governance**, and save a Gemini API key. The key is encrypted at rest using an AES-GCM key held by Android Keystore; it is sent to Google in the `x-goog-api-key` HTTPS request header only when an AI action is run. Forecast calculations and saved scenarios stay in the app's private local database.

For production distribution, use a backend to broker Gemini requests and apply usage controls. A key embedded in or entered into a client app cannot be made secret from a determined device owner; Android Keystore protects stored data at rest, not the key from the app user or a compromised device.
