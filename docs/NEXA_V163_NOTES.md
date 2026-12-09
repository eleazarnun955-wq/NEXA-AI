# NEXA AI v163

Build line: `nexa-v163-natural-speech-mouth`.

This version keeps the v162 app installed separately (`com.eleazarcompany.nexaai.v163`, versionCode 163) and refines the mouth cavity rendering so it follows the detected lip contours instead of drawing a detached oval. The original portrait bitmap remains the source for the face mesh; the TTS range/audio callbacks continue to drive viseme and opening motion locally.
