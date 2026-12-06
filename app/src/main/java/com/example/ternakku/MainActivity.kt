package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.ui1.AppNavGraph
import com.example.ternakku.ui1.AppRoute
import com.example.ternakku.ui1.AuthViewModel
import com.example.ternakku.ui1.HewanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(applicationContext)
        lateinit var authViewModel: AuthViewModel

        val apiService = ApiClient.createService(
            tokenManager = tokenManager,
            onUnauthorized = {
                if (::authViewModel.isInitialized) {
                    authViewModel.onUnauthorized()
                }
            }
        )

        val authRepository = AuthRepository(apiService, tokenManager)
        val hewanRepository = HewanRepository(apiService)

        setContent {
            TernakKUTheme {
                authViewModel = remember { AuthViewModel(authRepository) }
                val hewanViewModel = remember { HewanViewModel(hewanRepository) }
                val startDestination = if (authRepository.hasToken()) {
                    AppRoute.HewanList.route
                } else {
                    AppRoute.Login.route
                }

                AppNavGraph(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel,
                    startDestination = startDestination
                )
            }
        }
    }
}