package com.example.contactos.ui.screens.form

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contactos.ui.components.ContactAvatar
import com.example.contactos.ui.components.ContactField
import com.example.contactos.ui.theme.BackButtonBg
import com.example.contactos.ui.theme.BackButtonIcon
import com.example.contactos.ui.theme.BannerBlue
import com.example.contactos.ui.theme.DarkActionBlue
import com.example.contactos.utils.ImageStorageUtils
import com.example.contactos.utils.Validators
import com.example.contactos.viewmodel.ContactViewModel

@Composable
fun ContactFormScreen(
    contactId: Int?,
    viewModel: ContactViewModel,
    onBack: () -> Unit,
    onSaved: (Int) -> Unit
) {
    val selectedContact by viewModel.selectedContact.collectAsState()
    val isEditMode = contactId != null
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<String?>(null) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(contactId) {
        if (isEditMode) {
            viewModel.loadContactById(contactId!!)
        } else {
            viewModel.clearSelectedContact()
        }
    }

    LaunchedEffect(selectedContact, isEditMode) {
        if (isEditMode && selectedContact != null) {
            name = selectedContact?.name.orEmpty()
            phone = selectedContact?.phone.orEmpty()
            email = selectedContact?.email.orEmpty()
            imageUri = selectedContact?.imageUri
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val oldImagePath = imageUri
            val savedPath = ImageStorageUtils.saveImageToInternalStorage(context, uri)

            if (savedPath != null) {
                imageUri = savedPath

                if (!oldImagePath.isNullOrBlank() && oldImagePath != savedPath) {
                    ImageStorageUtils.deleteImageIfExists(oldImagePath)
                }
            } else {
                Toast.makeText(
                    context,
                    "No se pudo guardar la imagen",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun validateForm(): Boolean {
        nameError = Validators.validateName(name)
        phoneError = Validators.validatePhone(phone)
        emailError = Validators.validateEmail(email)

        return nameError == null && phoneError == null && emailError == null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F3F7))
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BannerBlue)
                .statusBarsPadding()
                .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(BackButtonBg)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Regresar",
                        tint = BackButtonIcon,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Text(
                    text = if (isEditMode) "Editar Contacto" else "Crear Contacto",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 48.dp, top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            ContactAvatar(
                name = name.ifBlank { "?" },
                imageUri = imageUri,
                size = 122.dp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f))
                    .clickable {
                        imagePickerLauncher.launch("image/*")
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Seleccionar imagen",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val displayName = if (name.isBlank()) "Nuevo contacto" else name
            val dynamicNameSize = when {
                displayName.length <= 16 -> 30.sp
                displayName.length <= 24 -> 25.sp
                else -> 20.sp
            }

            Text(
                text = displayName,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = dynamicNameSize
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF6F3F7)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                ContactField(
                    value = name,
                    onValueChange = {
                        if (it.length <= 25) {
                            name = it
                            nameError = Validators.validateName(name)
                        } else {
                            nameError = "El nombre no debe exceder 25 caracteres"
                        }
                    },
                    label = "Nombre",
                    errorMessage = nameError,
                    leadingIcon = Icons.Default.Person
                )

                ContactField(
                    value = email,
                    onValueChange = {
                        if (it.length <= 50) {
                            email = it
                            emailError = Validators.validateEmail(email)
                        } else {
                            emailError = "El correo no debe exceder 50 caracteres"
                        }
                    },
                    label = when {
                        !isEditMode -> "Correo"
                        email.isBlank() -> "Agregar correo"
                        else -> "Correo"
                    },
                    errorMessage = emailError,
                    leadingIcon = Icons.Default.Email,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    )
                )

                ContactField(
                    value = phone,
                    onValueChange = {
                        val digitsOnly = it.filter { char -> char.isDigit() }

                        if (digitsOnly.length <= 15) {
                            phone = digitsOnly
                            phoneError = Validators.validatePhone(phone)
                        } else {
                            phoneError = "El teléfono debe tener entre 7 y 15 dígitos"
                        }
                    },
                    label = "Móvil",
                    errorMessage = phoneError,
                    leadingIcon = Icons.Default.Call,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        if (validateForm()) {
                            if (isEditMode) {
                                viewModel.updateContact(
                                    id = contactId!!,
                                    name = name.trim(),
                                    phone = phone.trim(),
                                    email = email.trim(),
                                    imageUri = imageUri,
                                    onUpdated = { updatedId ->
                                        onSaved(updatedId)
                                    }
                                )
                            } else {
                                viewModel.insertContact(
                                    name = name.trim(),
                                    phone = phone.trim(),
                                    email = email.trim(),
                                    imageUri = imageUri,
                                    onInserted = { newId ->
                                        onSaved(newId)
                                    }
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkActionBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (isEditMode) "Actualizar" else "Crear",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}