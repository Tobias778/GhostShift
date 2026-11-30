package au.edu.jcu.ghostshift.ui.lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import au.edu.jcu.ghostshift.data.PasswordCheckRepository
import au.edu.jcu.ghostshift.domain.PwnedPasswords
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface LabResult {
    data object None : LabResult
    data object Checking : LabResult
    data class Found(val times: Int) : LabResult
    data object NotFound : LabResult
    data class Error(val reason: String) : LabResult
}

data class LabUiState(
    val input: String = "",
    val sentPrefix: String? = null,
    val result: LabResult = LabResult.None,
)

@HiltViewModel
class PasswordLabViewModel @Inject constructor(
    private val repo: PasswordCheckRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LabUiState())
    val state: StateFlow<LabUiState> = _state.asStateFlow()

    fun onInput(value: String) = _state.update { it.copy(input = value, result = LabResult.None, sentPrefix = null) }

    fun check() {
        val password = _state.value.input
        if (password.isEmpty()) return
        val prefix = PwnedPasswords.sha1Hex(password).take(PwnedPasswords.PREFIX_LENGTH)
        _state.update { it.copy(result = LabResult.Checking, sentPrefix = prefix) }
        viewModelScope.launch {
            val r = repo.timesBreached(password).fold(
                onSuccess = { if (it > 0) LabResult.Found(it) else LabResult.NotFound },
                onFailure = { LabResult.Error("Couldn't reach the breach database. Check your connection.") },
            )
            _state.update { it.copy(result = r) }
        }
    }

    /** The password is never saved; it is cleared when the screen closes. */
    override fun onCleared() {
        _state.value = LabUiState()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordLabScreen(onBack: () -> Unit, viewModel: PasswordLabViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Password Lab") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Attackers try leaked passwords first. Check whether a password appears in real breaches. " +
                    "Tip: test a made-up example, not one you use.",
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedTextField(
                value = s.input,
                onValueChange = viewModel::onInput,
                label = { Text("Password to test") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = viewModel::check,
                enabled = s.input.isNotEmpty() && s.result != LabResult.Checking,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Check breaches") }

            s.sentPrefix?.let {
                Card {
                    Text(
                        "Sent over the internet: only \"$it\" (the first 5 of 40 hash characters). " +
                            "The match is done here on your phone. This is called k-anonymity.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                when (val r = s.result) {
                    LabResult.None -> Unit
                    LabResult.Checking -> CircularProgressIndicator()
                    is LabResult.Found -> Text(
                        "Found in breaches ${"%,d".format(r.times)} times. An attacker would guess this quickly.",
                        color = MaterialTheme.colorScheme.error,
                    )
                    LabResult.NotFound -> Text(
                        "Not in any known breach. Length matters too: aim for a long passphrase.",
                        color = MaterialTheme.colorScheme.primary,
                    )
                    is LabResult.Error -> Text(r.reason, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}
