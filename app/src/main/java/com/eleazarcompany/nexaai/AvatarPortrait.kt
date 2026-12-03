package com.eleazarcompany.nexaai

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign

/** Loads approved portrait drawables by stable identity key; never disguises a fallback as a photo. */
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

    Surface(
        modifier = modifier.clip(CircleShape),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        if (portraitId != 0) {
            Image(
                painter = painterResource(id = portraitId),
                contentDescription = "Avatar ${visual.gender.key}; identidad ${visual.identityKey}; estado ${visual.motionState.name.lowercase()}",
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .semantics {
                        contentDescription = "Retrato hiperrealista ${visual.gender.key} pendiente de integrar; se muestra un símbolo provisional"
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(fallback, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            }
        }
    }
}
