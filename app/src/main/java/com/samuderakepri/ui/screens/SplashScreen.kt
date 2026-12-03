package com.samuderakepri.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samuderakepri.R
import com.samuderakepri.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
) {
    val logoScale = remember { Animatable(0.72f) }
    val logoAlpha = remember { Animatable(0.2f) }
    val textSlideY = remember { Animatable(28f) }
    val textAlpha = remember { Animatable(0f) }
    val progressFraction = remember { Animatable(0.05f) }

    LaunchedEffect(Unit) {
        // Animasi masuk 2 detik: simbol S scale-up + fade-in, disusul judul & tagline slide-up, serta progress bar
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            )
        }
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            )
        }
        launch {
            delay(350L)
            launch {
                textSlideY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                )
            }
            launch {
                textAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                )
            }
        }
        launch {
            progressFraction.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2200, easing = LinearEasing),
            )
        }

        // Tahan tampilan penuh hingga 2,5 detik sebelum cross-fade ke halaman utama
        delay(2500L)
        onFinished()
    }

    val splashGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFFCD34D),
            Color(0xFFFB923C),
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(splashGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 28.dp)
            .testTag("splash_screen"),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_samudera_s),
                contentDescription = stringResource(R.string.cd_logo_samudera),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(144.dp)
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                    }
                    .testTag("splash_logo_s"),
            )

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    translationY = textSlideY.value
                    alpha = textAlpha.value
                },
            ) {
                Text(
                    text = "SAMUDERAKEPRI.CO.ID",
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        letterSpacing = 1.2.sp,
                        color = Color(0xFF1E3A8A),
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.18f),
                            offset = Offset(0f, 3f),
                            blurRadius = 8f,
                        ),
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("splash_title_text"),
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "INFORMASI TERPERCAYA & AKURAT",
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 2.0.sp,
                        color = Color(0xFF1E3A8A).copy(alpha = 0.90f),
                        shadow = Shadow(
                            color = Color.White.copy(alpha = 0.35f),
                            offset = Offset(0f, 1f),
                            blurRadius = 3f,
                        ),
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("splash_tagline_text"),
                )
            }
        }

        // Loading bar tipis ungu / biru tua di bagian bawah layar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 260.dp)
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFF1E3A8A).copy(alpha = 0.22f))
                    .testTag("splash_loading_bar"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction.value.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF1E3A8A),
                                    Color(0xFF5B21B6),
                                )
                            )
                        )
                )
            }
        }
    }
}
