package uz.sirok.koramiz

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

private val Navy = Color(0xFF14243A)
private val Blue = Color(0xFF2878D0)
private val Pale = Color(0xFFF3F6FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SirokApp() }
    }
}

data class Product(val name: String, val barcode: String, val shelf: String, val qty: Int, val expiry: String)

@Composable
fun SirokApp() {
    var selected by remember { mutableStateOf("Bosh sahifa") }
    var query by remember { mutableStateOf("") }
    val products = remember {
        listOf(
            Product("Sut 2.5%", "4780012345678", "A-01 / 1-qator", "24".toInt(), "12.12.2026"),
            Product("Kungaboqar yog‘i 1L", "4780098765432", "B-03 / 2-qator", 18, "20.04.2027"),
            Product("Makaron 500g", "4780011122233", "C-02 / 3-qator", 42, "01.08.2027"),
            Product("Shakar 1kg", "4780044455566", "D-01 / 1-qator", 31, "15.09.2027")
        )
    }
    val nav = listOf("Bosh sahifa", "Sirok", "Mahsulotlar", "Qoldiq", "Hisobot")
    Scaffold(
        containerColor = Pale,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                nav.forEach { item ->
                    val icon = when (item) {
                        "Bosh sahifa" -> Icons.Default.Home
                        "Sirok" -> Icons.Default.ViewList
                        "Mahsulotlar" -> Icons.Default.Inventory2
                        "Qoldiq" -> Icons.Default.Warehouse
                        else -> Icons.Default.Assessment
                    }
                    NavigationBarItem(
                        selected = selected == item,
                        onClick = { selected = item },
                        icon = { Icon(icon, contentDescription = item) },
                        label = { Text(item, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxWidth().background(Navy).padding(20.dp)) {
                Text("SIROK KÖRAMIZ", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Supermarket xodimlari uchun boshqaruv tizimi", color = Color(0xFFD5E2F1), fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                Surface(color = Color(0xFF243B57), shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Store, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Sinov filiali", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Xodim rejimi · Demo", color = Color(0xFFD5E2F1), fontSize = 11.sp)
                        }
                    }
                }
            }
            when (selected) {
                "Bosh sahifa" -> HomeContent(products.size)
                "Sirok" -> ShelfContent()
                "Mahsulotlar" -> {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        placeholder = { Text("Mahsulot yoki shtrix-kod qidirish") },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        singleLine = true
                    )
                    ProductList(products.filter { it.name.contains(query, true) || it.barcode.contains(query) })
                }
                "Qoldiq" -> StockContent(products)
                else -> ReportContent()
            }
        }
    }
}

@Composable
fun HomeContent(productCount: Int) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Xush kelibsiz!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text("Bugungi do‘kon holati", color = Color.Gray)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Mahsulotlar", "$productCount", Icons.Default.Inventory2, Modifier.weight(1f))
            StatCard("Javonlar", "12", Icons.Default.ViewList, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Kam qolgan", "3", Icons.Default.WarningAmber, Modifier.weight(1f))
            StatCard("Muddati yaqin", "2", Icons.Default.Event, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("Tezkor amallar", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
        Spacer(Modifier.height(10.dp))
        ActionRow("Mahsulotni qidirish", "Shtrix-kod yoki nom orqali", Icons.Default.Search)
        ActionRow("Inventarizatsiya", "Javondagi mahsulotlarni sanash", Icons.Default.FactCheck)
        ActionRow("Yaroqlilik nazorati", "Muddati yaqin mahsulotlarni tekshirish", Icons.Default.Schedule)
        Text("Eslatma: bu birinchi demo maket. Ma’lumotlar hozircha namunaviy.", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(top = 16.dp))
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = Blue)
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text(title, color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
fun ActionRow(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Blue)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, color = Navy)
                Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ShelfContent() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Sirok va javonlar", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Navy)
        listOf("A-01 · Sut mahsulotlari · 8 ta mahsulot", "B-03 · Yog‘ va souslar · 12 ta mahsulot", "C-02 · Makaron mahsulotlari · 9 ta mahsulot", "D-01 · Shakar va un · 6 ta mahsulot").forEach {
            ActionRow(it, "Javon holatini ko‘rish", Icons.Default.ViewModule)
        }
    }
}

@Composable
fun ProductList(products: List<Product>) {
    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
        items(products) { p ->
            Card(Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(14.dp)) {
                    Text(p.name, fontWeight = FontWeight.Bold, color = Navy)
                    Text("Shtrix-kod: ${p.barcode}", fontSize = 12.sp, color = Color.Gray)
                    Text("Sirok: ${p.shelf}  ·  Qoldiq: ${p.qty} dona", fontSize = 12.sp)
                    Text("Yaroqlilik: ${p.expiry}", fontSize = 12.sp, color = Blue)
                }
            }
        }
    }
}

@Composable
fun StockContent(products: List<Product>) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Mahsulot qoldiqlari", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Navy)
        ProductList(products)
    }
}

@Composable
fun ReportContent() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Hisobotlar", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Navy)
        ActionRow("Bugungi tekshiruvlar", "Demo: 14 ta mahsulot tekshirilgan", Icons.Default.Assignment)
        ActionRow("Inventarizatsiya", "Demo: 2 ta javon yakunlangan", Icons.Default.FactCheck)
        ActionRow("Muammolar", "Demo: 3 ta kam qoldiq aniqlangan", Icons.Default.WarningAmber)
    }
}
