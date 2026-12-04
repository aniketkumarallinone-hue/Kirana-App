
package com.kirana.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.kirana.app.data.KiranaDatabase
import com.kirana.app.data.ProductEntity
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dao = KiranaDatabase.getDatabase(this).productDao()

        setContent {
            MaterialTheme {
                var products by remember { mutableStateOf(emptyList<ProductEntity>()) }

                LaunchedEffect(Unit) {
                    products = dao.getAllProducts()
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "किराना ऐप",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("कुल सामान: ${products.size}")
                }
            }
        }
    }
}
