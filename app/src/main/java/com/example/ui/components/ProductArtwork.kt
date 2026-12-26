package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

private fun iconForKey(iconKey: String): ImageVector = when (iconKey) {
    "moba" -> Icons.Rounded.Shield
    "battle" -> Icons.Rounded.GpsFixed
    "rpg" -> Icons.Rounded.AutoAwesome
    "shooter" -> Icons.Rounded.MyLocation
    "sword" -> Icons.Rounded.Diamond
    "fps" -> Icons.Rounded.GpsFixed
    "cube" -> Icons.Rounded.ViewInAr
    "steam" -> Icons.Rounded.SportsEsports
    "play" -> Icons.Rounded.PlayArrow
    "wallet", "wallet_green" -> Icons.Rounded.AccountBalanceWallet
    "pulsa" -> Icons.Rounded.PhoneAndroid
    "voucher" -> Icons.Rounded.ConfirmationNumber
    else -> Icons.Rounded.VideogameAsset
}

@Composable
fun ProductCoverArt(
    @DrawableRes coverRes: Int?,
    accentStart: Color,
    accentEnd: Color,
    iconKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    iconSize: Dp = 36.dp
) {
    if (coverRes != null) {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(coverRes)
        } else {
            null
        }
        Box(modifier = modifier) {
            AsyncImage(
                model = coverRes,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x990B0E14)
                            )
                        )
                    )
            )
        }
    } else {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(
                    colors = listOf(accentStart, accentEnd),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = maxOf(w, h) * 0.42f,
                    center = Offset(w * 0.85f, h * 0.2f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = maxOf(w, h) * 0.3f,
                    center = Offset(w * 0.15f, h * 0.9f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.2f),
                    radius = maxOf(w, h) * 0.56f,
                    center = Offset(w * 0.82f, h * 0.18f),
                    style = Stroke(width = 2.5f)
                )
            }
            Box(
                modifier = Modifier
                    .size(iconSize + 20.dp)
                    .background(Color.Black.copy(alpha = 0.24f), shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconForKey(iconKey),
                    contentDescription = contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}
