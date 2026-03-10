package com.example.contactos.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File

private val LightBlueChip = Color(0xFFE0E8FC)
private val StrongBlue = Color(0xFF475C93)

@Composable
fun ContactAvatar(
    name: String,
    imageUri: String?,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val initial = name.trim().firstOrNull()?.uppercase() ?: "?"

    if (!imageUri.isNullOrBlank()) {
        AsyncImage(
            model = File(imageUri),
            contentDescription = "Foto del contacto",
            modifier = modifier
                .size(size)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(LightBlueChip),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                color = StrongBlue,
                fontWeight = FontWeight.SemiBold,
                fontSize = (size.value * 0.22f).sp
            )
        }
    }
}