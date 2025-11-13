package com.example.l5_roomdemo

import ProductViewModelFactory
import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.l5_roomdemo.ui.theme.L5_RoomDemoTheme
import kotlin.collections.emptyList

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            L5_RoomDemoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ScreenSetup(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ScreenSetup(modifier: Modifier = Modifier) {
    val viewModel: ProductViewModel = viewModel(
        factory = ProductViewModelFactory(
            LocalContext.current.applicationContext as Application
        )
    )
    MainScreen(modifier, viewModel)
}
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: ProductViewModel? = null,
    previewProducts: List<Product>? = null) {
    var productName = remember { mutableStateOf("") }
    var quantity = remember { mutableStateOf("") }
    var searchName = remember { mutableStateOf("") }

    // Преобразуем LiveData в State для Compose
    val allProductsState =
        if (LocalInspectionMode.current && previewProducts != null) {
            remember { mutableStateOf(previewProducts) }
        } else {
            // иначе наблюдаем LiveData из ViewModel
            viewModel?.allProducts?.observeAsState(initial = emptyList())
                ?: remember { mutableStateOf(emptyList()) }
        }

    val allProducts = allProductsState.value

    // Для поиска (не LiveData)
    var searchResults = remember { mutableStateOf<List<Product>>(emptyList()) }

    val productsToShow: List<Product> = if (searchResults.value.isNotEmpty()) {
        searchResults.value
    } else {
        allProductsState?.value ?: emptyList()
    }
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Input Section

            Column(
                modifier = Modifier.padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = productName.value,
                    onValueChange = { newValue -> productName.value = newValue },
                    label = { Text("Product Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = quantity.value,
                    onValueChange = { newValue -> quantity.value = newValue },
                    label = { Text("Quantity") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Кнопка "ADD"
                    Button(
                        onClick = {
                            val vm = viewModel
                            if (vm != null && vm.isEntryValid(productName.value, quantity.value)) {
                                val product = vm.getNewProductEntry(
                                    productName.value,
                                    quantity.value.toIntOrNull() ?: 0
                                )
                                vm.insert(product)
                                productName.value = ""
                                quantity.value = ""
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add", fontSize = 12.sp, maxLines = 1)
                    }

                    // Кнопка "SEARCH"
                    Button(
                        onClick = {
                            if (productName.value.isNotBlank()) {
                                viewModel?.findProduct(productName.value) { result ->
                                    searchResults.value = result
                                    searchName.value = productName.value
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Search", fontSize = 12.sp, maxLines = 1)
                    }
                    // Кнопка "DELETE"
                    Button(
                        onClick = {
                            if (productName.value.isNotBlank()) {
                                viewModel?.delete(productName.value)
                                productName.value = ""
                                quantity.value = ""
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Delete", fontSize = 12.sp, maxLines = 1)
                    }
                    // Кнопка "CLEAR"

                    Button(
                        onClick = {
                            productName.value = ""
                            quantity.value = ""
                            searchResults.value = emptyList()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Clear", fontSize = 12.sp, maxLines = 1)
                    }
                }
            }



        // Products List
        Card {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = if (searchResults.value.isNotEmpty()) "Search Results" else "All Products",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )


                // Заголовок столбцов
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ID",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Product",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(3f))
                    Text(
                        text = "Quantity",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f))
                }

                if (productsToShow.isEmpty()) {
                    Text("No products found", modifier = Modifier.padding(16.dp))
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                        items(
                            count = productsToShow.size,
                            key = { index -> productsToShow[index].id }
                        ) { index ->
                            val product = productsToShow[index]
                            ProductItem(
                                product = product,

                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItem(product: Product) {

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = product.id.toString(),  modifier = Modifier.weight(1f))
            Text(text = product.productName, modifier = Modifier.weight(3f))
            Text(text = product.quantity.toString(),  modifier = Modifier.weight(1f))
        }

}



// ----- Preview -----
@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    val previewProducts = listOf(
        Product("Product A", 1).apply { id = 1 },
        Product("Product B", 2).apply { id = 2 }
    )
    MainScreen(previewProducts = previewProducts)
}