package com.emenziot.quickdo
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun HouseholdSetupScreen(
    uid: String,
    repo: HouseholdRepository,
    onDone: (householdId: String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // Runs a repository call, shows errors, and reports the resulting household ID.
    fun run(block: suspend () -> String) {
        scope.launch {
            busy = true
            error = null
            try {
                onDone(block())
            } catch (e: Exception) {
                error = e.message ?: "Something went wrong"
            } finally {
                busy = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Set up your household", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(24.dp))

        Button(enabled = !busy, onClick = { run { repo.createHousehold(uid) } }) {
            Text("Create a new household")
        }

        Spacer(Modifier.height(32.dp))
        Text("or join your partner's")
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text("Invite code") },
            singleLine = true,
            enabled = !busy
        )
        Spacer(Modifier.height(8.dp))
        Button(
            enabled = !busy && code.isNotBlank(),
            onClick = { run { repo.joinWithCode(code, uid) } }
        ) {
            Text("Join")
        }

        error?.let {
            Spacer(Modifier.height(16.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}