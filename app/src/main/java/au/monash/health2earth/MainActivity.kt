package au.monash.health2earth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import au.monash.health2earth.ui.navigation.AppScaffold
import au.monash.health2earth.ui.theme.Health2EarthTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Health2EarthTheme {
                AppScaffold()
            }
        }
    }
}
