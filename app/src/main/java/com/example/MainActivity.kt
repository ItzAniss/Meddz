package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.MedicineRepository
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.PharmacyApp
import com.example.ui.PharmacyViewModel
import com.example.ui.PharmacyViewModelFactory
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize Room database & repository
        val database = AppDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = MedicineRepository(database.medicineDao())

        // 2. Direct seed check to guarantee 4800+ medicines are active
        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val dao = database.medicineDao()
            if (dao.getMedicineCount() == 0) {
                AppDatabase.getCallback(lifecycleScope).populateDatabase(dao)
            }
        }

        // 3. Instantiate state ViewModel with SharedPreferences persistence
        val sharedPrefs = applicationContext.getSharedPreferences("pharmacie_dz_prefs", android.content.Context.MODE_PRIVATE)
        val factory = PharmacyViewModelFactory(repository, sharedPrefs)
        val viewModel = ViewModelProvider(this, factory)[PharmacyViewModel::class.java]

        setContent {
            // 3. Collect Dark Theme override dynamically
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            MyApplicationTheme(darkTheme = isDarkTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PharmacyApp(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
