import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.l5_roomdemo.ProductRepository
import com.example.l5_roomdemo.ProductRoomDatabase
import com.example.l5_roomdemo.ProductViewModel

class ProductViewModelFactory(private val application: Application) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductViewModel::class.java)) {
            val database = ProductRoomDatabase.getInstance(application)
            val repository = ProductRepository(database.productDao())
            return ProductViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}