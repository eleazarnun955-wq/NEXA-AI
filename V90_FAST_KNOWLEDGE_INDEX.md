# NEXA AI v90 — Fast Knowledge Index

- Preserves the v89 question planner and conversation context.
- Adds a cached lexical index for the built-in and user-learned knowledge base.
- Reuses tokenized titles, keywords and article bodies across successive searches.
- Rebuilds the index when the knowledge corpus changes.
- Keeps the existing evidence acceptance policy, synonym expansion, negation checks and ranking rules.
- Removes duplicated recent-chat text from the model prompt because the LiteRT conversation already retains its own turn history; follow-up turns still receive explicit contextualization.
- Reduces redundant prompt payload while retaining grounded local evidence.
- Uses independent Android package `com.eleazarcompany.nexaai.v90`, versionCode 90, versionName `1.0.0-v90`.
