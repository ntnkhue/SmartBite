package com.smartbite.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import com.smartbite.app.data.local.database.DatabaseSeeder
import com.smartbite.app.di.SmartBiteViewModelFactory
import com.smartbite.app.ui.navigation.SmartBiteNavGraph
import com.smartbite.app.ui.theme.SmartBiteTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Kích hoạt Room tạo DB và chạy DatabaseSeeder lần đầu
        lifecycleScope.launch(Dispatchers.IO) {
            SmartBiteDatabase.getInstance(this@MainActivity)
                .recipeDao()
                .countRecipes()
        }

        enableEdgeToEdge()

        val appContainer = (application as SmartBiteApplication).container
        val viewModelFactory = SmartBiteViewModelFactory(appContainer)

        setContent {
            LaunchedEffect(Unit) {
                DatabaseSeeder.seedIfEmpty(applicationContext, appContainer.database)
            }
            SmartBiteTheme {
                SmartBiteNavGraph(viewModelFactory = viewModelFactory)
            }
        }
    }
}