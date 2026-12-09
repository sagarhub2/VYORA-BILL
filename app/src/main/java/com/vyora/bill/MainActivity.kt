package com.vyora.bill

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF15345B)
private val Blue = Color(0xFF2878E5)
private val Pale = Color(0xFFF3F7FC)
private val Ink = Color(0xFF17263C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VyoraApp() }
    }
}

data class Product(val name: String, val category: String, val price: Double, val stock: Int)

@Composable
fun VyoraApp() {
    var tab by remember { mutableStateOf("Home") }
    val products = remember { listOf(
        Product("Everyday Notebook", "Stationery", 55.0, 48),
        Product("Cotton T-Shirt", "Clothing", 399.0, 20),
        Product("Wireless Mouse", "Electronics", 599.0, 12),
        Product("Steel Water Bottle", "General", 249.0, 32)
    ) }
    var cart by remember { mutableIntStateOf(0) }
    var total by remember { mutableDoubleStateOf(0.0) }

    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, secondary = Navy, background = Pale, surface = Color.White)) {
        Scaffold(
            containerColor = Pale,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Home", "Billing", "Products", "Reports").forEach { item ->
                        val icon = when (item) {
                            "Home" -> Icons.Default.Home
                            "Billing" -> Icons.Default.ReceiptLong
                            "Products" -> Icons.Default.Inventory2
                            else -> Icons.Default.BarChart
                        }
                        NavigationBarItem(selected = tab == item, onClick = { tab = item },
                            icon = { Icon(icon, contentDescription = item) }, label = { Text(item) })
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(Modifier.fillMaxWidth().background(Navy).padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("VYORA BILL", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Simple billing. Smarter business.", color = Color(0xFFD7E6FA), fontSize = 12.sp)
                    }
                    Icon(Icons.Default.Storefront, null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
                when (tab) {
                    "Home" -> HomeScreen(total, cart, products.size) { tab = it }
                    "Billing" -> BillingScreen(products, cart, total,
                        { p -> cart += 1; total += p.price }, { cart = 0; total = 0.0 })
                    "Products" -> ProductsScreen(products)
                    else -> ReportsScreen(total, cart)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(total: Double, cart: Int, productCount: Int, navigate: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Good day!", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Here is your shop overview.", color = Color.Gray)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Today's sales", "Rs. " + "%.2f".format(total), Icons.Default.CurrencyRupee, Modifier.weight(1f))
                StatCard("Items in bill", cart.toString(), Icons.Default.Receipt, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Products", productCount.toString(), Icons.Default.Inventory2, Modifier.weight(1f))
                StatCard("Mode", "Offline", Icons.Default.WifiOff, Modifier.weight(1f))
            }
        }
        item { Text("Quick actions", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickAction("Create bill", Icons.Default.AddShoppingCart, Modifier.weight(1f)) { navigate("Billing") }
                QuickAction("View stock", Icons.Default.Inventory, Modifier.weight(1f)) { navigate("Products") }
                QuickAction("Reports", Icons.Default.Analytics, Modifier.weight(1f)) { navigate("Reports") }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F0FF)), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, null, tint = Blue)
                    Spacer(Modifier.width(10.dp))
                    Text("Made for grocery, clothing, electronics, stationery and more.", color = Navy, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(15.dp)) {
            Icon(icon, null, tint = Blue)
            Spacer(Modifier.height(12.dp))
            Text(value, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(title, color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 17.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Blue)
            Spacer(Modifier.height(7.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        }
    }
}

@Composable
private fun BillingScreen(products: List<Product>, cart: Int, total: Double, onAdd: (Product) -> Unit, onClear: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("New bill", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Tap an item to add it to this bill.", color = Color.Gray)
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(products) { product ->
                Card(onClick = { onAdd(product) }, colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.SemiBold, color = Ink)
                            Text(product.category, color = Color.Gray, fontSize = 12.sp)
                        }
                        Text("Rs. " + "%.2f".format(product.price), color = Navy, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.AddCircle, null, tint = Blue)
                    }
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Items: " + cart, color = Color.White)
                Text("Total: Rs. " + "%.2f".format(total), color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Button(onClick = onClear, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Navy)) { Text("Clear bill") }
            }
        }
    }
}

@Composable
private fun ProductsScreen(products: List<Product>) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("Products & stock", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Sample catalogue for different shop types.", color = Color.Gray)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(products) { p ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Inventory2, null, tint = Blue)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.SemiBold, color = Ink)
                            Text(p.category, color = Color.Gray, fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Rs. " + "%.2f".format(p.price), fontWeight = FontWeight.Bold, color = Navy)
                            Text("Stock: " + p.stock, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportsScreen(total: Double, cart: Int) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Sales reports", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("This session summary", color = Color.Gray)
        StatCard("Current bill total", "Rs. " + "%.2f".format(total), Icons.Default.CurrencyRupee)
        StatCard("Items added", cart.toString(), Icons.Default.ShoppingBasket)
        Text("Reports will be accurate after bills are saved to the on-device database.", color = Color.Gray, fontSize = 13.sp)
    }
}
