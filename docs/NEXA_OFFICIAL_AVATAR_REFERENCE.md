# NEXA AI — Official avatar identity references

The approved V123 visual reference is the user-provided composite image showing:
- Male avatar: young adult appearance, dark wavy hair, short trimmed beard, light eyes, black futuristic jacket with electric-blue luminous trim.
- Female avatar: young adult appearance, long wavy brown hair with lighter highlights, light eyes, earrings, black futuristic jacket with electric-blue luminous trim.
- Shared visual language: realistic human proportions and skin detail, dark navy/black technology setting, electric-blue/cyan edge lighting.

## Non-negotiable continuity rules
1. Male and female identities are selectable independently.
2. Keep the same face identity when changing profession, outfit, scene, or conversation state.
3. Profession changes affect outfit and scene only (doctor, scientist, engineer, teacher, business, sports, travel, mechanic, etc.).
4. Listening, thinking, and speaking are UI/animation states, not new faces.
5. Never present an emoji placeholder as a completed photorealistic avatar.

## Android drawable contract
- `app/src/main/res/drawable/avatar_male_primary.webp`
- `app/src/main/res/drawable/avatar_female_primary.webp`

The code resolves these stable keys as `avatar_male_primary` and `avatar_female_primary`.
Profession outfit layers use `outfit_<gender>_<persona-key>`; scene layers use `avatar_scene_<persona-key>`.

## Asset status
The user has also supplied separate portrait reference files in this conversation workspace:
- `NEXA_Avatar_Masculino_Referencia.png` (315 × 760)
- `NEXA_Avatar_Femenino_Referencia.png` (385 × 760)
- `NEXA_AI_V123_Referencia_Maestra.png` (1536 × 1024 composite)

Both individual portraits have been visually inspected and match the official male/female identities in the master reference. These originals are available to the current build workspace, but they have not yet been committed as Android drawable binaries. Do not replace them with generated lookalikes. The app must continue to show an explicit placeholder until the original portrait binaries are included in the Android resource tree. Do not claim photorealistic portraits or lip-sync are complete.
