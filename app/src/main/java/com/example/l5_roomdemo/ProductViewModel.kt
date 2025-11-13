package com.example.l5_roomdemo

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {

    val allProducts: LiveData<List<Product>> = repository.allProducts

    fun insert(product: Product) = viewModelScope.launch {
        repository.insert(product)
    }

    fun delete(name: String) = viewModelScope.launch {
        repository.delete(name)
    }

    fun findProduct(name: String, onResult: (List<Product>) -> Unit) {
        viewModelScope.launch {
            val result = repository.findProduct(name)
            onResult(result)
        }
    }

    fun getNewProductEntry(name: String, quantity: Int): Product {
        return Product(productname = name, quantity = quantity)
    }

    fun isEntryValid(name: String, quantity: String): Boolean {
        return name.isNotBlank() && quantity.isNotBlank() && quantity.toIntOrNull() != null
    }
}