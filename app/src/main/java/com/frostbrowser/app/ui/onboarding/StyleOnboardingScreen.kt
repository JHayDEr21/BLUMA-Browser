package com.frostbrowser.app.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.BrowserStyleMode
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.ThemePackManager
import kotlinx.coroutines.launch

/**
 * First-launch style selector ("Tu navegador, tu estilo") with Compose mini-mockups
 * and on-demand GitHub theme pack provisioning.
 */
@Composable
fun StyleOnboardingScreen(
    settings: BrowserSettingsStore,
    themePackManager: ThemePackManager,
    onCompleted: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var selectedStyle by remember { mutableStateOf(settings.browserStyleMode) }
    var installing by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = kiriStr("style_onboarding_title", R.string.style_onboarding_title),
                style = MaterialTheme.typography.displaySmall,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFF4F1EA)
            )
            Text(
                text = kiriStr("style_onboarding_subtitle", R.string.style_onboarding_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFA69E95)
            )

            Spacer(modifier = Modifier.height(4.dp))

            StyleChoiceCard(
                style = BrowserStyleMode.BLUMA_DESIGN,
                title = kiriStr("style_bluma_title", R.string.style_bluma_title),
                badge = kiriStr("style_default_badge", R.string.style_default_badge),
                subtitle = kiriStr("style_bluma_pick_sub", R.string.style_bluma_pick_sub),
                selected = selectedStyle == BrowserStyleMode.BLUMA_DESIGN,
                accentColor = Color(0xFFD97757),
                onClick = { selectedStyle = BrowserStyleMode.BLUMA_DESIGN },
                preview = { BlumaMiniMockup() }
            )

            StyleChoiceCard(
                style = BrowserStyleMode.MATERIAL_CLASSIC,
                title = kiriStr("style_chromium_title", R.string.style_chromium_title),
                badge = null,
                subtitle = kiriStr("style_classic_pick_sub", R.string.style_classic_pick_sub),
                selected = selectedStyle == BrowserStyleMode.MATERIAL_CLASSIC,
                accentColor = Color(0xFF8AB4F8),
                onClick = { selectedStyle = BrowserStyleMode.MATERIAL_CLASSIC },
                preview = { MaterialClassicMiniMockup() }
            )

            StyleChoiceCard(
                style = BrowserStyleMode.SAFERI_GLASS,
                title = kiriStr("style_safari_title", R.string.style_safari_title),
                badge = null,
                subtitle = kiriStr("style_saferi_pick_sub", R.string.style_saferi_pick_sub),
                selected = selectedStyle == BrowserStyleMode.SAFERI_GLASS,
                accentColor = Color(0xFF0A84FF),
                onClick = { selectedStyle = BrowserStyleMode.SAFERI_GLASS },
                preview = { SaferiMiniMockup() }
            )

            Spacer(modifier = Modifier.weight(1f, fill = false))

            val btnColor by animateColorAsState(
                targetValue = when (selectedStyle) {
                    BrowserStyleMode.BLUMA_DESIGN -> Color(0xFFD97757)
                    BrowserStyleMode.MATERIAL_CLASSIC -> Color(0xFF8AB4F8)
                    BrowserStyleMode.SAFERI_GLASS -> Color(0xFF0A84FF)
                },
                animationSpec = KiriSpring.standard(),
                label = "onboardingCtaColor"
            )

            Button(
                enabled = !installing,
                onClick = {
                    installing = true
                    settings.updateBrowserStyleMode(selectedStyle)
                    scope.launch {
                        themePackManager.installAndPrune(selectedStyle)
                        settings.completeStyleOnboarding()
                        installing = false
                        onCompleted()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = btnColor,
                    contentColor = Color(0xFF0D0C0B)
                ),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (installing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color(0xFF0D0C0B)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = kiriStr("style_onboarding_applying", R.string.style_onboarding_applying),
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text(
                        text = kiriStr("style_onboarding_start", R.string.style_onboarding_start),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun StyleChoiceCard(
    style: BrowserStyleMode,
    title: String,
    badge: String?,
    subtitle: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    preview: @Composable () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor else Color(0x28F4F1EA),
        animationSpec = KiriSpring.standard(),
        label = "cardBorder_${style.name}"
    )
    val bgColor = if (selected) Color(0xFF191513) else Color(0xFF100E0D)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(bgColor)
            .border(
                width = if (selected) 1.6.dp else 0.8.dp,
                color = borderColor,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        preview()

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF4F1EA),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!badge.isNullOrBlank()) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.16f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFA69E95),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (selected) accentColor else Color.Transparent)
                .border(1.4.dp, if (selected) accentColor else Color(0x55A69E95), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color(0xFF0D0C0B),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun BlumaMiniMockup() {
    Box(
        modifier = Modifier
            .size(width = 78.dp, height = 94.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF000000))
            .border(0.8.dp, Color(0x28E8A87C), RoundedCornerShape(16.dp))
            .padding(7.dp)
    ) {
        Text(
            text = "Bluma",
            fontFamily = FontFamily.Serif,
            fontSize = 11.sp,
            color = Color(0xFFF4F1EA),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)
        )
        Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .size(width = 16.dp, height = 18.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF221B18))
                )
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF161210))
                .border(0.6.dp, Color(0x30E8A87C), RoundedCornerShape(10.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFA69E95))
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD97757))
            )
        }
    }
}

@Composable
private fun MaterialClassicMiniMockup() {
    Box(
        modifier = Modifier
            .size(width = 78.dp, height = 94.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF14171D))
            .border(0.8.dp, Color(0x308AB4F8), RoundedCornerShape(16.dp))
            .padding(6.dp)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF242832))
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF363C4A))
            )
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .border(1.dp, Color(0xFF8AB4F8), RoundedCornerShape(2.dp))
            )
        }
        Column(
            modifier = Modifier.align(Alignment.Center).padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF242832))
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF8AB4F8).copy(alpha = 0.45f))
                    )
                }
            }
        }
    }
}

@Composable
private fun SaferiMiniMockup() {
    Box(
        modifier = Modifier
            .size(width = 78.dp, height = 94.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0A0A0C))
            .border(
                width = 0.8.dp,
                brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.08f))),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(6.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF2C2C2E))
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xFF1C1C1E))
                    .border(0.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(5.dp))
            )
        }
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC2C2C2E))
                    .border(0.6.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(14.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC2C2C2E))
                    .border(0.6.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC2C2C2E))
                    .border(0.6.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            )
        }
    }
}
