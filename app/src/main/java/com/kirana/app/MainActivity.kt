
package com.kirana.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kirana.app.data.KiranaDatabase
import com.kirana.app.data.ProductEntity
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dao = KiranaDatabase.getDatabase(this).productDao()

        setContent {
            MaterialTheme {
                var products by remember {
                    mutableStateOf(emptyList<ProductEntity>())
                }

                var itemName by remember { mutableStateOf("") }
                var purchaseRate by remember { mutableStateOf("") }
                var saleRate by remember { mutableStateOf("") }
                var quantity by remember { mutableStateOf("") }
                var purchaseDate by remember { mutableStateOf("") }
                var category by remember { mutableStateOf("") }
                var message by remember { mutableStateOf("") }
                var isSaving by remember { mutableStateOf(false) }

                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    products = dao.getAllProducts()
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "किराना ऐप",
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "नया सामान जोड़ें",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = itemName,
                            onValueChange = { itemName = it },
                            label = { Text("सामान का नाम") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = purchaseRate,
                            onValueChange = { purchaseRate = it },
                            label = { Text("खरीद रेट") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = saleRate,
                            onValueChange = { saleRate = it },
                            label = { Text("बिक्री रेट") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = { quantity = it },
                            label = { Text("मात्रा") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = purchaseDate,
                            onValueChange = { purchaseDate = it },
                            label = {
                                Text("खरीद तारीख (जैसे 05-12-2026)")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = category,
                            onValueChange = { category = it },
                            label = { Text("कैटेगरी (वैकल्पिक)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Button(
                            onClick = {
                                val name = itemName.trim()
                                val purchase = purchaseRate.toDoubleOrNull()
                                val sale = saleRate.toDoubleOrNull()
                                val qty = quantity.toIntOrNull()
                                val date = purchaseDate.trim()

                                if (name.isEmpty() || date.isEmpty()) {
                                    message = "सामान का नाम और तारीख भरें"
                                } else if (
                                    purchase == null ||
                                    sale == null ||
                                    qty == null ||
                                    purchase < 0 ||
                                    sale < 0 ||
                                    qty <= 0
                                ) {
                                    message = "रेट और मात्रा सही भरें"
                                } else {
                                    scope.launch {
                                        isSaving = true
                                        message = ""

                                        try {
                                            dao.insert(
                                                ProductEntity(
                                                    itemName = name,
                                                    purchaseRate = purchase,
                                                    saleRate = sale,
                                                    quantity = qty,
                                                    purchaseDate = date,
                                                    category = category.trim()
                                                )
                                            )

                                            products = dao.getAllProducts()

                                            itemName = ""
                                            purchaseRate = ""
                                            saleRate = ""
                                            quantity = ""
                                            purchaseDate = ""
                                            category = ""

                                            message = "सामान सफलतापूर्वक सेव हो गया"
                                        } catch (e: Exception) {
                                            message = "सामान सेव नहीं हुआ"
                                        } finally {
                                            isSaving = false
                                        }
                                    }
                                }
                            },
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (isSaving) "सेव हो रहा है..."
                                else "सामान सेव करें"
                            )
                        }

                        if (message.isNotEmpty()) {
                            Text(
                                text = message,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "कुल सामान: ${products.size}",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    items(products) { product ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = product.itemName,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("खरीद रेट: ₹${product.purchaseRate}")
                                Text("बिक्री रेट: ₹${product.saleRate}")
                                Text("मात्रा: ${product.quantity}")
                                Text("खरीद तारीख: ${product.purchaseDate}")

                                if (product.category.isNotEmpty()) {
                                    Text("कैटेगरी: ${product.category}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
