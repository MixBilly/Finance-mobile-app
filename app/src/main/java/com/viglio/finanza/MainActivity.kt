package com.viglio.finanza

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.viglio.finanza.ui.FinanceDashboardViewModel
import com.viglio.finanza.ui.FinanceDashboardViewModelFactory
import com.viglio.finanza.ui.screens.FinanceDashboardScreen
import com.viglio.finanza.ui.theme.ViglioFinanceTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FinanceDashboardViewModel by viewModels { FinanceDashboardViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val uiState by viewModel.uiState.collectAsState()

            ViglioFinanceTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FinanceDashboardScreen(
                        loading = uiState.loading,
                        state = uiState.data,
                        error = uiState.error
                    )
                }
            }
        }
    }
}
