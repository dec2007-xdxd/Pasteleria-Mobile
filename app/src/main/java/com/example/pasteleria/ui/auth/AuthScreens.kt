package com.example.pasteleria.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AuthenticationScreen(viewModel: AuthViewModel) {
    val state by viewModel.state.collectAsState()
    when (state.page) {
        AuthPage.SETUP -> SetupScreen(state, viewModel)
        AuthPage.RECOVERY_CODE -> RecoveryCodeScreen(state, viewModel)
        AuthPage.LOGIN -> LoginScreen(state, viewModel)
        AuthPage.RECOVERY -> RecoveryScreen(state, viewModel)
        AuthPage.NEW_PASSWORD -> NewPasswordScreen(state, viewModel)
        AuthPage.UNAVAILABLE -> UnavailableScreen(state, viewModel)
        AuthPage.LOADING, AuthPage.AUTHENTICATED -> LoadingScreen()
    }
}

@Composable
private fun UnavailableScreen(state: AuthUiState, viewModel: AuthViewModel) {
    AuthPageShell {
        BrandHeader("Pastelería", "No se pudo preparar el acceso")
        FormMessage(state.message)
        ActionButton("Reintentar", state.busy) {
            viewModel.retryStartup()
        }
    }
}

@Composable
private fun SetupScreen(state: AuthUiState, viewModel: AuthViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    AuthPageShell {
        BrandHeader(
            title = "Configura tu acceso",
            subtitle = "Crea la cuenta de administración"
        )
        AuthField(username, { username = it }, "Usuario", KeyboardType.Text)
        PasswordField(password, { password = it }, "Contraseña")
        PasswordField(confirmation, { confirmation = it }, "Confirmar contraseña")
        InfoPanel("El usuario y la contraseña protegerán el acceso a esta aplicación en este dispositivo.")
        FormMessage(state.message)
        ActionButton("Crear acceso", state.busy) {
            viewModel.createAccount(username, password, confirmation)
        }
        Text(
            text = "Si pierdes la contraseña y el código de recuperación, no habrá recuperación remota.",
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RecoveryCodeScreen(state: AuthUiState, viewModel: AuthViewModel) {
    var confirmed by remember { mutableStateOf(false) }
    AuthPageShell {
        BrandHeader(
            title = if (state.recoveryCodeReplaced) "Nuevo código" else "Guarda tu código",
            subtitle = if (state.recoveryCodeReplaced) "El código anterior ya no es válido"
            else "Te servirá para recuperar el acceso"
        )
        InfoPanel("Anótalo y guárdalo en un lugar seguro. Se mostrará hasta que confirmes que lo guardaste.")
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        ) {
            Text(
                text = state.pendingRecoveryCode
                    ?.split('-')
                    ?.chunked(4)
                    ?.joinToString("\n") { groups -> groups.joinToString("-") }
                    ?: "No se pudo cargar el código",
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.3.sp,
                textAlign = TextAlign.Center
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = confirmed, onCheckedChange = { confirmed = it })
            Text(
                if (state.recoveryCodeReplaced) "Ya guardé el nuevo código" else "Ya guardé mi código",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        FormMessage(state.message)
        ActionButton(
            text = if (state.recoveryCodeReplaced) "Volver al inicio" else "Continuar",
            busy = state.busy,
            enabled = confirmed && state.pendingRecoveryCode != null
        ) {
            viewModel.confirmRecoveryCodeSaved()
        }
        Text(
            text = "No compartas este código. Al usarlo para recuperar la cuenta, quedará invalidado.",
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LoginScreen(state: AuthUiState, viewModel: AuthViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberSession by remember { mutableStateOf(false) }
    AuthPageShell {
        BrandHeader(
            title = "Pastelería",
            subtitle = "Inicia sesión para administrar tu negocio"
        )
        AuthField(username, { username = it }, "Usuario", KeyboardType.Text)
        PasswordField(password, { password = it }, "Contraseña")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = rememberSession, onCheckedChange = { rememberSession = it })
            Text("Recordar mi sesión", style = MaterialTheme.typography.bodyMedium)
        }
        FormMessage(state.message)
        ActionButton("Iniciar sesión", state.busy) {
            viewModel.login(username, password, rememberSession)
        }
        TextButton(
            onClick = viewModel::openRecovery,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("¿Olvidaste tu contraseña?")
        }
        Text(
            text = "Acceso local · Este dispositivo",
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RecoveryScreen(state: AuthUiState, viewModel: AuthViewModel) {
    var code by remember { mutableStateOf("") }
    BackHandler { viewModel.backToLogin() }
    AuthPageShell {
        BackToLogin(viewModel)
        BrandHeader(
            title = "Recuperar acceso",
            subtitle = "Ingresa tu código de recuperación"
        )
        InfoPanel("El código se creó cuando configuraste la cuenta de administrador.")
        AuthField(code, { code = it }, "Código de recuperación", KeyboardType.Ascii)
        FormMessage(state.message)
        ActionButton("Verificar código", state.busy) {
            viewModel.verifyRecoveryCode(code)
        }
        TextButton(
            onClick = viewModel::backToLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) { Text("Volver al inicio de sesión") }
    }
}

@Composable
private fun NewPasswordScreen(state: AuthUiState, viewModel: AuthViewModel) {
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    BackHandler { viewModel.backToLogin() }
    AuthPageShell {
        BackToLogin(viewModel)
        BrandHeader(
            title = "Nueva contraseña",
            subtitle = "Código verificado correctamente"
        )
        PasswordField(password, { password = it }, "Nueva contraseña")
        PasswordField(confirmation, { confirmation = it }, "Confirmar contraseña")
        InfoPanel("Al guardar, se generará un nuevo código de recuperación y se cerrarán las sesiones anteriores.")
        FormMessage(state.message)
        ActionButton("Guardar contraseña", state.busy) {
            viewModel.replacePasswordAfterRecovery(password, confirmation)
        }
    }
}

@Composable
private fun AuthPageShell(content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
private fun BrandHeader(title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        shape = MaterialTheme.shapes.medium,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

@Composable
private fun PasswordField(value: String, onValueChange: (String) -> Unit, label: String) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        shape = MaterialTheme.shapes.medium,
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            TextButton(
                onClick = { visible = !visible },
                modifier = Modifier.semantics {
                    contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña"
                }
            ) {
                EyeMark(visible)
            }
        }
    )
}

@Composable
private fun EyeMark(visible: Boolean) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.size(width = 22.dp, height = 18.dp)) {
        drawOval(
            color = color,
            topLeft = Offset(size.width * .08f, size.height * .2f),
            size = Size(size.width * .84f, size.height * .6f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(color, radius = size.height * .15f, center = Offset(size.width / 2, size.height / 2))
        if (!visible) {
            drawLine(
                color = color,
                start = Offset(size.width * .12f, size.height * .88f),
                end = Offset(size.width * .9f, size.height * .12f),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun InfoPanel(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(14.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun FormMessage(message: String?) {
    if (message != null) {
        Text(
            text = message,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ActionButton(
    text: String,
    busy: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled && !busy,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        if (busy) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ColumnScope.BackToLogin(viewModel: AuthViewModel) {
    TextButton(onClick = viewModel::backToLogin, modifier = Modifier.align(Alignment.Start)) {
        Text("‹  Volver")
    }
}

@Composable
private fun LoadingScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("Preparando el acceso", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
