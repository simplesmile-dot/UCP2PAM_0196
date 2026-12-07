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
import com.example.ternakku.ui1.navigation.AppNavGraph
import com.example.ternakku.ui1.navigation.AppRoute
import com.example.ternakku.ui1.viewmodel.AuthViewModel
import com.example.ternakku.ui1.viewmodel.HewanViewModel

class MainActivity : ComponentActivity() {

    private var authViewModelRef: AuthViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(applicationContext)

        val apiService = ApiClient.createService(
            tokenManager = tokenManager,
            onUnauthorized = {
                runOnUiThread {
                    authViewModelRef?.onUnauthorized()
                }
            }
        )

        val authRepository = AuthRepository(apiService, tokenManager)
        val hewanRepository = HewanRepository(apiService)

        setContent {
            TernakKUTheme {
                val authViewModel = remember { AuthViewModel(authRepository) }
                authViewModelRef = authViewModel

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