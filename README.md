# NEXA AI (ELEAZAR COMPANY)

**Inteligencia sin fronteras. Un universo de conocimiento.**

Android app scaffold targeting the Motorola Moto G24 (Android 14). This first build stage establishes the native Android project, onboarding/profile configuration, and navigation. The offline model/runtime and knowledge packs are not yet integrated.

## Build
GitHub Actions builds a debug APK on pushes and manual runs. See Actions artifacts.

## Planned modules
- Customizable assistant profile (male/female presentation, name/nickname, user name)
- Chat interface and local conversation storage
- Offline model runtime and downloadable knowledge packs
- DJ learning and sexual health education sections
- Optional free internet research mode

## Privacy
No API keys or paid AI services are included. The current chat UI is a scaffold and does not yet run an AI model.

## Rama de trabajo v34

- Paquete Android independiente: `com.eleazarcompany.nexaai.v34`.
- Compilación CI: `gradle assembleDebug` mediante GitHub Actions.
- Esta rama conserva `main` sin modificaciones.
