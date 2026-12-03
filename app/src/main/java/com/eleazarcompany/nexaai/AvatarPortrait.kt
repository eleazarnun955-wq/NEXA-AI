package com.eleazarcompany.nexaai

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Large portrait frame for NEXA's approved male/female identity assets.
 * Drawable keys: avatar_male_primary and avatar_female_primary.
 * Profession changes must never replace this identity portrait.
 */
@Composable
internal fun AvatarPortrait(
    visual: AvatarVisualSpec,
    fallback: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val portraitId = remember(visual.portraitResourceName) {
        context.resources.getIdentifier(visual.portraitResourceName, "drawable", context.packageName)
    }
    val shape = RoundedCornerShape(24.dp)

    Surface(
        modifier = modifier.clip(shape).border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f), shape),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        if (portraitId != 0) {
            Image(
                painter = painterResource(id = portraitId),
                contentDescription = "Retrato oficial \${visual.gender.key} de NEXA; identidad \${visual.identityKey}; estado \${visual.motionState.name.lowercase()}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .semantics {
                        contentDescription = "Falta integrar el retrato oficial \${visual.gender.key}; identidad reservada \${visual.identityKey}"
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = fallback,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
