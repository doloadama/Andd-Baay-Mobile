package com.example.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.components.AbButton
import com.example.core.designsystem.components.AbTextField
import com.example.core.designsystem.components.ButtonVariant
import com.example.ui.theme.AccentSand
import com.example.ui.theme.PrimaryGreen
import kotlinx.coroutines.launch
import com.example.core.network.UserProfile

@Composable
fun LoginScreen(
    language: String,
    onLoginSuccess: (username: String, role: String, token: String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onAuthAttempt: suspend (String, String) -> Result<Map<String, String>>
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // --- Logo / Display Header ---
        Text(
            text = "🌾",
            fontSize = 72.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = "Andd Baay",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.ExtraBold,
            color = PrimaryGreen,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = if (language == "fr") "Avec Papa, vers de meilleures récoltes" else "Andd ak sa way-diour, ngir mbay mu nagge",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // --- Central Login Form Column ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (language == "fr") "Connexion" else "Dugg",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Username / Email Input
                AbTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = if (language == "fr") "Email ou nom d'utilisateur" else "Sa mail walla sa tur",
                    modifier = Modifier.padding(bottom = 16.dp),
                    isError = errorMsg != null,
                    testTag = "username_input"
                )

                // Password Input
                AbTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = if (language == "fr") "Mot de passe" else "Sa baatu juumtu",
                    modifier = Modifier.padding(bottom = 24.dp),
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (isPasswordVisible) "Hide" else "Show"
                            )
                        }
                    },
                    isError = errorMsg != null,
                    singleLine = true,
                    testTag = "password_input"
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )
                }

                // Submit Button
                AbButton(
                    text = if (isLoading) {
                        if (language == "fr") "Chargement..." else "Yor-yor..."
                    } else {
                        if (language == "fr") "Se connecter" else "Dugg"
                    },
                    onClick = {
                        if (username.isNotEmpty() && password.isNotEmpty()) {
                            isLoading = true
                            errorMsg = null
                            coroutineScope.launch {
                                val result = onAuthAttempt(username, password)
                                isLoading = false
                                result.onSuccess { session ->
                                    onLoginSuccess(
                                        session["username"] ?: username,
                                        session["role"] ?: "owner",
                                        session["token"] ?: ""
                                    )
                                }.onFailure { err ->
                                    errorMsg = err.message ?: "Erreur de connexion"
                                }
                            }
                        } else {
                            errorMsg = if (language == "fr") "Veuillez remplir tous les champs" else "Fayal say bind yepp"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    testTag = "submit_button"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Demo accounts fast-login
                Text(
                    text = if (language == "fr") "👉 Compte Démo Auto-Connexion:" else "👉 Dugg ci comp démo:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    DemoRoleChip(label = "Bamba (Owner)", onClick = {
                        username = "bamba"
                        password = "anddbaay2026"
                    })
                    DemoRoleChip(label = "Demba (Laborer)", onClick = {
                        username = "demba"
                        password = "anddbaay2026"
                    })
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Trigger navigation to signup
        Row(
            modifier = Modifier.clickable(onClick = onNavigateToRegister),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (language == "fr") "Pas de compte ? " else "Amullo compte ? ",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (language == "fr") "S'inscrire" else "Bindéwu",
                style = MaterialTheme.typography.bodyMedium,
                color = PrimaryGreen,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun DemoRoleChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AccentSand)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
    }
}

// --- Register Screen Composable ---

@Composable
fun RegisterScreen(
    language: String,
    onRegisterSuccess: (username: String, role: String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onRegisterAttempt: suspend (String, String, String, String, String) -> Result<UserProfile>
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("owner") } // owner, manager, technicien, ouvrier

    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()

    val roles = listOf(
        Pair("owner", if (language == "fr") "Propriétaire d'Exploitation" else "Borom Tool"),
        Pair("manager", if (language == "fr") "Manager de Coopérative" else "Kalkalatour Coop"),
        Pair("technicien", if (language == "fr") "Technicien Agronome" else "Xarala Mbay"),
        Pair("ouvrier", if (language == "fr") "Ouvrier Saisonnier / Paysan" else "Ouvriyé / Baay-kat")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (language == "fr") "Créer un Compte" else "Créer sa Comp",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = PrimaryGreen,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = if (language == "fr") "Rejoins le réseau agricole sahélien" else "Bokk ci jokkoo mbay Sahel",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Username
                AbTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = if (language == "fr") "Nom d'utilisateur" else "Sa tur",
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Email
                AbTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Telefon
                AbTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = if (language == "fr") "N° de Téléphone (ex: +221 ...)" else "Sa nimero téléphone",
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Mot de passe
                AbTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = if (language == "fr") "Mot de passe" else "Sa baatu juumtu",
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                // Role selector radio list
                Text(
                    text = if (language == "fr") "Sélectionner son Rôle :" else "Tan Sa Liggéey :",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    textAlign = TextAlign.Start
                )

                roles.forEach { rolePair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedRole = rolePair.first }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedRole == rolePair.first,
                            onClick = { selectedRole = rolePair.first },
                            colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = rolePair.second,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 12.dp),
                        textAlign = TextAlign.Center
                    )
                }

                // Sign Up Action button
                AbButton(
                    text = if (isLoading) "Chargement..." else (if (language == "fr") "S'inscrire" else "Bindéwu"),
                    onClick = {
                        if (username.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                            isLoading = true
                            errorMsg = null
                            coroutineScope.launch {
                                val result = onRegisterAttempt(username, email, password, phone, selectedRole)
                                isLoading = false
                                result.onSuccess { user ->
                                    onRegisterSuccess(user.username, user.role)
                                }.onFailure { err ->
                                    errorMsg = err.message ?: "Délai de connexion expiré"
                                }
                            }
                        } else {
                            errorMsg = if (language == "fr") "Veuillez remplir tous les champs obligatoires" else "Fayal say bind yepp"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.clickable(onClick = onNavigateToLogin),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (language == "fr") "Déjà inscrit ? " else "Amlon nga comp ? ",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (language == "fr") "Se connecter" else "Dugg",
                style = MaterialTheme.typography.bodyMedium,
                color = PrimaryGreen,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
