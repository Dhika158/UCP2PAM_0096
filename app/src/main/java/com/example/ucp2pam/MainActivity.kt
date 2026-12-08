import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.ternakku.ui.navigation.AppNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as TernakApp
        setContent {
            // Ganti MaterialTheme dengan theme bawaan project (mis. TernakkuTheme) bila ada.
            MaterialTheme {
                AppNavGraph(app)
            }
        }
    }
}