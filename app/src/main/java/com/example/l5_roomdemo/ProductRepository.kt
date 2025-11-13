package com.example.l5_roomdemo

import androidx.lifecycle.LiveData

class ProductRepository(private val productDao: ProductDao) {

    val allProducts: LiveData<List<Product>> = productDao.getAllProducts()

    suspend fun insert(product: Product) {
        productDao.insertProduct(product)
    }

    suspend fun delete(product: Product) {
        productDao.deleteProduct(product.productName)
    }

    fun findProduct(name: String): List<Product> {
        return productDao.findProduct(name)
    }
}