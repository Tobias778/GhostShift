package au.edu.jcu.ghostshift.ui.mission

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.ghostshift.domain.OsintMission
import au.edu.jcu.ghostshift.domain.PageBlock
import au.edu.jcu.ghostshift.ui.theme.Amber
import au.edu.jcu.ghostshift.ui.theme.TerminalGreen
import kotlinx.coroutines.delay

@Composable
fun OsintPuzzleScreen(
    onFinished: (MissionResult) -> Unit,
    onAbort: () -> Unit,
    viewModel: OsintViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.status) {
        if (state.status != PuzzleStatus.PLAYING) {
            delay(1_200)
            onFinished(viewModel.result())
        }
    }

    OsintPuzzleContent(
        state = state,
        actions = OsintActions(
            onQueryChange = viewModel::onQueryChange,
            onSearch = viewModel::search,
            onOpen = viewModel::open,
            onBrowserBack = viewModel::back,
            onCollect = viewModel::collect,
            onSelectPart = viewModel::selectPart,
            onSubmit = viewModel::submit,
            onHint = viewModel::requestHint,
            onAbort = onAbort,
        ),
    )
}

/** Groups the callbacks so the stateless composable stays readable and easy to test. */
data class OsintActions(
    val onQueryChange: (String) -> Unit = {},
    val onSearch: (String) -> Unit = {},
    val onOpen: (String) -> Unit = {},
    val onBrowserBack: () -> Unit = {},
    val onCollect: (String) -> Unit = {},
    val onSelectPart: (String) -> Unit = {},
    val onSubmit: () -> Unit = {},
    val onHint: () -> Unit = {},
    val onAbort: () -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OsintPuzzleContent(state: OsintUiState, actions: OsintActions) {
    var tab by rememberSaveable { mutableIntStateOf(0) }

    // The system Back gesture moves back through the in-game browser first.
    BackHandler(enabled = tab == 0 && state.canGoBack) { actions.onBrowserBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recon: public sources") },
                navigationIcon = {
                    IconButton(onClick = actions.onAbort) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Abort mission")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            TraceBar(state.trace.value, state.trace.fraction, Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Browser") })
                Tab(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    modifier = Modifier.testTag("notebookTab"),
                    text = {
                        BadgedBox(badge = { if (state.collected.isNotEmpty()) Badge { Text("${state.collected.size}") } }) {
                            Text("Notebook")
                        }
                    },
                )
            }
            state.message?.let {
                Text(
                    it,
                    color = if (state.status == PuzzleStatus.SOLVED) TerminalGreen else Amber,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            when (tab) {
                0 -> BrowserTab(state, actions)
                else -> NotebookTab(state, actions)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrowserTab(state: OsintUiState, actions: OsintActions) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = actions.onBrowserBack, enabled = state.canGoBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous page")
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = actions.onQueryChange,
                placeholder = { Text("Search the web…") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { actions.onSearch(state.query) }),
                trailingIcon = {
                    IconButton(onClick = { actions.onSearch(state.query) }) {
                        Icon(Icons.Filled.Search, contentDescription = "Search")
                    }
                },
                modifier = Modifier.weight(1f).testTag("searchField"),
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OsintMission.suggestedSearches.forEach { q ->
                AssistChip(onClick = { actions.onQueryChange(q); actions.onSearch(q) }, label = { Text(q) })
            }
        }
        HorizontalDivider()

        val page = state.page
        Text(page.url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (page.id == OsintMission.SEARCH_PAGE_ID && state.results != null) {
            if (state.results.isEmpty()) {
                Text("No useful results for \"${state.query}\". Try the target's name or his company.")
            }
            state.results.forEach { result ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { actions.onOpen(result.id) }
                        .padding(vertical = 6.dp),
                ) {
                    Text(result.title, color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline)
                    Text(result.url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            page.blocks.forEach { block -> PageBlockView(block, state.collected, actions) }
        }
    }
}

@Composable
private fun PageBlockView(block: PageBlock, collected: List<String>, actions: OsintActions) {
    when (block) {
        is PageBlock.Heading -> Text(block.text, style = MaterialTheme.typography.titleLarge)
        is PageBlock.Paragraph -> Text(block.text, style = MaterialTheme.typography.bodyMedium)
        is PageBlock.Link -> Text(
            block.label,
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable(role = Role.Button) { actions.onOpen(block.pageId) }.padding(vertical = 4.dp),
        )
        is PageBlock.ClueText -> {
            val pinned = block.clueId in collected
            Card(
                onClick = { actions.onCollect(block.clueId) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = block.text + if (pinned) ". Pinned to notebook." else ". Tap to pin to notebook."
                    },
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(block.text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Icon(
                        if (pinned) Icons.Filled.CheckCircle else Icons.Filled.PushPin,
                        contentDescription = null,
                        tint = if (pinned) TerminalGreen else Amber,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotebookTab(state: OsintUiState, actions: OsintActions) {
    val playing = state.status == PuzzleStatus.PLAYING
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Pinned facts", style = MaterialTheme.typography.titleMedium)
        if (state.collected.isEmpty()) {
            Text("Nothing yet. Tap a highlighted fact in the browser to pin it here.", style = MaterialTheme.typography.bodySmall)
        }
        state.collected.mapNotNull { OsintMission.clues[it] }.forEach { clue ->
            Text("• ${clue.label}: ${clue.value}", style = MaterialTheme.typography.bodyMedium)
        }
        HorizontalDivider()

        Text("Build the password", style = MaterialTheme.typography.titleMedium)
        if (!state.knowsFormula) {
            Text(
                "You don't know Ayakasides' password rule yet, so guessing would just raise your trace. Find the rule first.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text("Part one (from Mission 1): ${OsintMission.PASSWORD_PART_ONE}", style = MaterialTheme.typography.bodyMedium)
            Text("Part two: choose a pinned fact", style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.candidates.forEach { clue ->
                    FilterChip(
                        selected = state.selectedPart == clue.id,
                        onClick = { actions.onSelectPart(clue.id) },
                        enabled = playing,
                        label = { Text(clue.value) },
                    )
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Text(
                    state.passwordPreview,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(12.dp).testTag("passwordPreview"),
                )
            }
            Button(
                onClick = actions.onSubmit,
                enabled = playing && state.selectedPart != null,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Log in to AVOSS-LT") }
        }

        HorizontalDivider()
        TextButton(onClick = actions.onHint, enabled = playing && state.hintsLeft > 0) {
            Text("💡 Request hint (+${state.difficulty.hintCost}% trace) · ${state.hintsLeft} left")
        }
        state.revealedHints.forEachIndexed { i, hint ->
            Text("${i + 1}. $hint", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }
    }
}
