package com.example.contactos.ui.screens.detail

import android.widget.Toast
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contactos.ui.components.ConfirmDeleteDialog
import com.example.contactos.ui.components.ContactAvatar
import com.example.contactos.ui.theme.BackButtonBg
import com.example.contactos.ui.theme.BackButtonIcon
import com.example.contactos.ui.theme.BannerBlue
import com.example.contactos.ui.theme.BlackText
import com.example.contactos.ui.theme.DeleteButtonBg
import com.example.contactos.ui.theme.DeleteButtonIcon
import com.example.contactos.ui.theme.EditButtonBg
import com.example.contactos.ui.theme.EditButtonIcon
import com.example.contactos.ui.theme.InfoCardBg
import com.example.contactos.ui.theme.InfoCardBorder
import com.example.contactos.ui.theme.LightGrayText
import com.example.contactos.ui.theme.MidActionBg
import com.example.contactos.utils.ImageStorageUtils
import com.example.contactos.utils.IntentUtils
import com.example.contactos.viewmodel.ContactViewModel

@Composable
fun ContactDetailScreen(
    contactId: Int,
    viewModel: ContactViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit
) {
    val selectedContact by viewModel.selectedContact.collectAsState()
    val context = LocalContext.current
    val showDeleteDialog = remember { mutableStateOf(false) }

    LaunchedEffect(contactId) {
        viewModel.loadContactById(contactId)
    }

    if (showDeleteDialog.value) {
        ConfirmDeleteDialog(
            onDismiss = {
                showDeleteDialog.value = false
            },
            onConfirm = {
                selectedContact?.let { contact ->
                    ImageStorageUtils.deleteImageIfExists(contact.imageUri)
                    viewModel.deleteContact(contact) {
                        onDeleted()
                    }
                }
                showDeleteDialog.value = false
            }
        )
    }

    if (selectedContact == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val contact = selectedContact!!

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F3F7))
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BannerBlue)
                    .statusBarsPadding()
                    .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleIconButton(
                        backgroundColor = BackButtonBg,
                        iconTint = BackButtonIcon,
                        icon = Icons.Default.ArrowBack,
                        contentDescription = "Regresar",
                        onClick = onBack
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircleIconButton(
                            backgroundColor = EditButtonBg,
                            iconTint = EditButtonIcon,
                            icon = Icons.Default.Edit,
                            contentDescription = "Editar",
                            onClick = onEdit
                        )

                        CircleIconButton(
                            backgroundColor = DeleteButtonBg,
                            iconTint = DeleteButtonIcon,
                            icon = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            onClick = {
                                showDeleteDialog.value = true
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ContactAvatar(
                    name = contact.name,
                    imageUri = contact.imageUri,
                    size = 122.dp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = contact.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp
                )

                Spacer(modifier = Modifier.height(34.dp))
            }

            Spacer(modifier = Modifier.height(58.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .border(
                        width = 1.dp,
                        color = InfoCardBorder,
                        shape = RoundedCornerShape(22.dp)
                    ),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = InfoCardBg
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Correo",
                            tint = BannerBlue,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.size(12.dp))

                        Column {
                            Text(
                                text = "Correo Electrónico",
                                color = BannerBlue,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (contact.email.isBlank()) "Sin correo" else contact.email,
                                color = BlackText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFFE7E2EA))
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Teléfono",
                            tint = BannerBlue,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.size(12.dp))

                        Column {
                            Text(
                                text = "Teléfono",
                                color = BannerBlue,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = contact.phone,
                                color = BlackText
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 300.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MidActionButton(
                label = "Llamar",
                onClick = {
                    IntentUtils.openDialer(context, contact.phone)
                },
                icon = Icons.Default.Call
            )

            MidActionButton(
                label = "Correo",
                onClick = {
                    if (contact.email.isBlank()) {
                        Toast.makeText(
                            context,
                            "Este contacto no tiene correo",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        IntentUtils.openEmail(context, contact.email)
                    }
                },
                icon = Icons.Default.Email
            )
        }
    }
}

@Composable
private fun CircleIconButton(
    backgroundColor: Color,
    iconTint: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun MidActionButton(
    label: String,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MidActionBg)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = BannerBlue,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = label,
            color = LightGrayText
        )
    }
}