package com.example.ui.security

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.core.model.InstalledApp
import com.example.core.model.LauncherSettings
import com.example.security.SecurityManager
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.SpaceGroteskFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddenAppsVaultScreen(
    allApps: List<InstalledApp>,
    settings: LauncherSettings,
    securityManager: SecurityManager,
    onToggleHidden: (InstalledApp, Boolean) -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val activity = LocalActivity.current as? FragmentActivity
    val tokens = LocalAetherTokens.current
    val biometricSupported = remember(context) { securityManager.isBiometricAvailable(context) }
    val requiresLock = settings.hiddenAppsPinEnabled && securityManager.hasPinConfigured()

    var isUnlocked by remember(requiresLock) { mutableStateOf(!requiresLock) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var showDisableConfirm by remember { mutableStateOf(false) }

    fun triggerBiometric() {
        if (activity == null || !biometricSupported) return
        securityManager.authenticateBiometric(
            activity = activity,
            onSuccess = {
                authError = null
                isUnlocked = true
            },
            onFallbackToPin = { authError = null },
            onError = { msg -> authError = msg }
        )
    }

    LaunchedEffect(requiresLock, settings.hiddenAppsBiometricEnabled) {
        if (requiresLock && !isUnlocked && settings.hiddenAppsBiometricEnabled && biometricSupported) {
            triggerBiometric()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Hidden Apps Vault",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) { innerPadding ->
        if (!isUnlocked) {
            PinLockGate(
                biometricAvailable = biometricSupported && settings.hiddenAppsBiometricEnabled,
                hasRecovery = securityManager.hasRecoveryCodeConfigured(),
                errorMessage = authError,
                onVerifyPin = { pin ->
                    if (securityManager.verifyPin(pin)) {
                        authError = null
                        isUnlocked = true
                        true
                    } else {
                        authError = "Incorrect PIN. Please try again."
                        false
                    }
                },
                onUseBiometric = { triggerBiometric() },
                onForgotPin = { showRecoveryDialog = true },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            val hiddenList = remember(allApps) { allApps.filter { it.isHidden } }
            val visibleList = remember(allApps) { allApps.filterNot { it.isHidden } }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        color = tokens.cardSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = tokens.accent)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Vault Lock Protection", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = if (settings.hiddenAppsPinEnabled) {
                                            "Protected with Keystore PIN" + if (settings.hiddenAppsBiometricEnabled) " + Biometrics" else ""
                                        } else {
                                            "Set a PIN to protect hidden apps"
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = settings.hiddenAppsPinEnabled,
                                    onCheckedChange = { enable ->
                                        if (enable) {
                                            showPinSetupDialog = true
                                        } else {
                                            showDisableConfirm = true
                                        }
                                    }
                                )
                            }

                            if (settings.hiddenAppsPinEnabled) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Biometric Unlock", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                        Text(
                                            text = if (biometricSupported) "Use fingerprint or face unlock" else "Biometric hardware unavailable",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.hiddenAppsBiometricEnabled && biometricSupported,
                                        enabled = biometricSupported,
                                        onCheckedChange = { enabled ->
                                            onUpdateSettings { it.copy(hiddenAppsBiometricEnabled = enabled) }
                                        }
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showPinSetupDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Change PIN & Recovery Phrase")
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Launcher-level hiding removes apps from AETHER Home, App Drawer, and Search. Apps remain visible in Android System Settings.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                if (hiddenList.isNotEmpty()) {
                    item {
                        Text(
                            text = "Hidden Applications (${hiddenList.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = tokens.accent
                        )
                    }
                    items(hiddenList, key = { "hidden_${it.componentKey}" }) { app ->
                        HiddenAppRow(
                            app = app,
                            isHidden = true,
                            onClick = { onLaunchApp(app) },
                            onToggle = { onToggleHidden(app, false) }
                        )
                    }
                }

                item {
                    Text(
                        text = "Hide Applications",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(visibleList, key = { "visible_${it.componentKey}" }) { app ->
                    HiddenAppRow(
                        app = app,
                        isHidden = false,
                        onClick = { onToggleHidden(app, true) },
                        onToggle = { onToggleHidden(app, true) }
                    )
                }

                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }

    if (showPinSetupDialog) {
        SetupPinDialog(
            onSave = { pin, question, answer ->
                securityManager.savePin(pin, question, answer)
                onUpdateSettings { it.copy(hiddenAppsPinEnabled = true) }
                showPinSetupDialog = false
            },
            onDismiss = { showPinSetupDialog = false }
        )
    }

    if (showDisableConfirm) {
        AlertDialog(
            onDismissRequest = { showDisableConfirm = false },
            title = { Text("Disable Vault Lock?") },
            text = { Text("Anyone with access to this device will be able to open Hidden Apps without a PIN or biometrics.") },
            confirmButton = {
                Button(onClick = {
                    securityManager.clearPin()
                    onUpdateSettings { it.copy(hiddenAppsPinEnabled = false) }
                    showDisableConfirm = false
                }) {
                    Text("Disable")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisableConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showRecoveryDialog) {
        var answer by remember { mutableStateOf("") }
        var recoveryError by remember { mutableStateOf<String?>(null) }
        val question = securityManager.getRecoveryQuestion() ?: "Enter recovery passphrase"
        AlertDialog(
            onDismissRequest = { showRecoveryDialog = false },
            title = { Text("Recover Hidden Apps Access") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(question, fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = answer,
                        onValueChange = { answer = it; recoveryError = null },
                        label = { Text("Recovery Answer") },
                        singleLine = true
                    )
                    if (recoveryError != null) {
                        Text(recoveryError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (securityManager.verifyRecoveryAnswer(answer)) {
                        showRecoveryDialog = false
                        isUnlocked = true
                        showPinSetupDialog = true
                    } else {
                        recoveryError = "Recovery answer does not match."
                    }
                }) {
                    Text("Verify")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecoveryDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PinLockGate(
    biometricAvailable: Boolean,
    hasRecovery: Boolean,
    errorMessage: String?,
    onVerifyPin: (String) -> Boolean,
    onUseBiometric: () -> Unit,
    onForgotPin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAetherTokens.current
    var enteredPin by remember { mutableStateOf("") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(horizontal = 28.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = tokens.accent,
            modifier = Modifier.size(44.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Enter Vault PIN",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(6) { idx ->
                val filled = idx < enteredPin.length
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (filled) tokens.accent else MaterialTheme.colorScheme.outline)
                )
            }
        }

        if (errorMessage != null) {
            Spacer(Modifier.height(10.dp))
            Text(errorMessage, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(24.dp))

        val digits = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("BIO", "0", "DEL")
        )
        digits.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                row.forEach { key ->
                    Surface(
                        color = tokens.cardSurface,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .clickable(enabled = key != "BIO" || biometricAvailable) {
                                when (key) {
                                    "BIO" -> if (biometricAvailable) onUseBiometric()
                                    "DEL" -> if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                                    else -> if (enteredPin.length < 6) enteredPin += key
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            when (key) {
                                "BIO" -> Icon(
                                    Icons.Rounded.Fingerprint,
                                    contentDescription = "Biometric unlock",
                                    tint = if (biometricAvailable) tokens.accent else MaterialTheme.colorScheme.outline
                                )
                                "DEL" -> Icon(
                                    Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = "Backspace"
                                )
                                else -> Text(
                                    text = key,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (!onVerifyPin(enteredPin)) {
                    enteredPin = ""
                }
            },
            enabled = enteredPin.length >= 4,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .testTag("unlock_vault_pin_btn")
        ) {
            Text("Unlock")
        }

        if (hasRecovery) {
            TextButton(onClick = onForgotPin) {
                Text("Forgot PIN?")
            }
        }
    }
}

@Composable
private fun SetupPinDialog(
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("Favorite city?") }
    var answer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure Vault PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
                    label = { Text("4–6 Digit PIN") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) confirmPin = it },
                    label = { Text("Confirm PIN") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Recovery Question (optional)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    label = { Text("Recovery Answer") },
                    singleLine = true
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    pin.length < 4 -> error = "PIN must be at least 4 digits."
                    pin != confirmPin -> error = "PINs do not match."
                    else -> onSave(pin, question, answer)
                }
            }) {
                Text("Save PIN")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun HiddenAppRow(
    app: InstalledApp,
    isHidden: Boolean,
    onClick: () -> Unit,
    onToggle: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    val bmp = remember(app.iconBitmap) { app.iconBitmap?.asImageBitmap() }
    Surface(
        color = tokens.cardSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = app.displayLabel,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(app.displayLabel, fontWeight = FontWeight.Medium)
                Text(
                    text = if (isHidden) "Tap to launch • Hidden" else app.packageName,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = if (isHidden) "Unhide app" else "Hide app",
                    tint = if (isHidden) tokens.accent else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
