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
 * Layered portrait renderer. Optional transparent PNG resources are resolved
 * independently, so missing outfit/scene assets never hide the primary face.
 *
 * Resource keys:
 * - avatar_<gender>_primary: approved, stable face portrait
 * - avatar_scene_<profession>: background scene
 * - outfit_<gender>_<profession>: transparent clothing/accessory overlay
 *
 * Profession changes must never replace the selected face identity.
 */
@Composable
internal fun AvatarPortrait(
    visual: AvatarVisualSpec,
    fallback: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = context.resources
    val packageName = context.packageName
    val portraitId = remember(visual.portraitResourceName) {
        resources.getIdentifier(visual.portraitResourceName, "drawable", packageName)
    }
    val outfitId = remember(visual.outfitResourceName) {
        resources.getIdentifier(visual.outfitResourceName, "drawable", packageName)
    }
    val sceneId = remember(visual.backgroundResourceName) {
        resources.getIdentifier(visual.backgroundResourceName, "drawable", packageName)
    }
    val shape = RoundedCornerShape(24.dp)

    Surface(
        modifier = modifier.clip(shape).border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f), shape),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (sceneId != 0) {
                Image(
                    painter = painterResource(id = sceneId),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            if (portraitId != 0) {
                Image(
                    painter = painterResource(id = portraitId),
                    contentDescription = "Retrato oficial ${visual.gender.key} de NEXA; identidad ${visual.identityKey}; estado ${visual.motionState.name.lowercase()}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = fallback,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics {
                        contentDescription = "Falta integrar el retrato oficial ${visual.gender.key}; identidad reservada ${visual.identityKey}"
                    }
                )
            }
            if (outfitId != 0) {
                Image(
                    painter = painterResource(id = outfitId),
                    contentDescription = "Vestuario contextual: ${visual.professionKey}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}
