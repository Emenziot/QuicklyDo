package com.emenziot.quickdo
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppRoot() {
    var user by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }
    val currentUser = user

    if (currentUser == null) {
        SignInScreen(onSignedIn = { user = FirebaseAuth.getInstance().currentUser })
    } else {
        SignedInRoot(
            uid = currentUser.uid,
            onSignOut = {
                FirebaseAuth.getInstance().signOut()
                user = null
            }
        )
    }
}

@Composable
private fun SignedInRoot(uid: String, onSignOut: () -> Unit) {
    val repo = remember { HouseholdRepository() }
    var householdId by remember(uid) { mutableStateOf<String?>(null) }
    var loading by remember(uid) { mutableStateOf(true) }
    var loadError by remember(uid) { mutableStateOf<String?>(null) }
    var attempt by remember(uid) { mutableIntStateOf(0) }

    // Runs when we first show this screen, and again whenever `attempt` changes (retry).
    LaunchedEffect(uid, attempt) {
        loading = true
        loadError = null
        try {
            householdId = repo.findHouseholdId(uid)
        } catch (e: Exception) {
            loadError = e.message ?: "Couldn't load your household"
        } finally {
            loading = false
        }
    }

    val id = householdId
    when {
        loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        loadError != null -> Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(loadError ?: "", color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(16.dp))
            Button(onClick = { attempt++ }) { Text("Retry") }
            TextButton(onClick = onSignOut) { Text("Sign out") }
        }
        id == null -> HouseholdSetupScreen(uid, repo) { householdId = it }
        else -> HomeScreen(uid, id, repo, onSignOut)
    }
}