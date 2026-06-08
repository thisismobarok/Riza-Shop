package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.data.api.RizaShopApi
import com.example.data.local.AppDatabase
import com.example.data.repository.RizaShopRepository
import com.example.ui.RizaShopMainScreen
import com.example.ui.RizaShopViewModel
import com.example.ui.theme.MyApplicationTheme
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {

    private lateinit var database: AppDatabase
    private lateinit var repository: RizaShopRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Initialize Room Local Persistence Db
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "rizashop_db"
        ).fallbackToDestructiveMigration()
         .build()

        // 2. Setup Moshi and Retrofit Networking Client
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://rizashop.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        val rizaShopApi = retrofit.create(RizaShopApi::class.java)

        // 3. Initialize Shared Repository
        repository = RizaShopRepository(
            productDao = database.productDao(),
            cartDao = database.cartDao(),
            api = rizaShopApi
        )

        // 4. Set App Content with Edge-To-Edge and Custom ViewModel Factory
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF4F7F5)
                ) {
                    val viewModel: RizaShopViewModel = viewModel(
                        factory = RizaShopViewModelFactory(repository)
                    )
                    RizaShopMainScreen(viewModel = viewModel)
                }
            }
        }
    }
}

// ==========================================
// Custom ViewModel Factory
// ==========================================
class RizaShopViewModelFactory(
    private val repository: RizaShopRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RizaShopViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RizaShopViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
