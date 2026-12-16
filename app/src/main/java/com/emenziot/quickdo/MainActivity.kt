package com.emenziot.quickdo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.emenziot.quickdo.ui.theme.QuickDoTheme
import com.google.firebase.auth.FirebaseAuth


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuickDoTheme {
                var user by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }
                val currentUser = user
                if (currentUser == null) {
                    SignInScreen(onSignedIn = { user = FirebaseAuth.getInstance().currentUser })
                } else {
                    Text("Signed in as ${currentUser.displayName}")
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    QuickDoTheme {
        Greeting("Android")
    }
}