package com.emenziot.quickdo
import android.content.ClipData
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    uid: String,
    householdId: String,
    repo: HouseholdRepository,
    onSignOut: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current
    var inviteCode by remember { mutableStateOf<String?>(null) }
    var copied by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("You're in a household.")
        Spacer(Modifier.height(24.dp))

        Button(onClick = {
            scope.launch {
                error = null
                try {
                    inviteCode = repo.createInvite(householdId, uid)
                    copied = false
                } catch (e: Exception) {
                    error = e.message ?: "Couldn't create invite"
                }
            }
        }) {
            Text("Invite your partner")
        }

        inviteCode?.let { code ->
            Spacer(Modifier.height(16.dp))
            Text(code, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = {
                scope.launch {
                    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Invite code", code)))
                    copied = true
                }
            }) {
                Text(if (copied) "Copied" else "Copy")
            }
        }

        error?.let {
            Spacer(Modifier.height(16.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(48.dp))
        TextButton(onClick = onSignOut) { Text("Sign out") }
    }
}