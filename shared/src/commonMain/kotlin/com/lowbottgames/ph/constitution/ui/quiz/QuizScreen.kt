package com.lowbottgames.ph.constitution.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.HighlightColor
import com.lowbottgames.ph.constitution.data.QuizProgressRepository
import com.lowbottgames.ph.constitution.data.QuizQuestion
import com.lowbottgames.ph.constitution.data.QuizRepository
import com.lowbottgames.ph.constitution.data.QuizScore
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.ui.components.CenteredMessage
import com.lowbottgames.ph.constitution.ui.components.ConfirmationDialog
import com.lowbottgames.ph.constitution.ui.components.ErrorContent
import com.lowbottgames.ph.constitution.ui.components.ListDetailLayout
import com.lowbottgames.ph.constitution.ui.components.LoadingContent
import com.lowbottgames.ph.constitution.ui.components.ReaderPane
import com.lowbottgames.ph.constitution.ui.components.ReaderTargetEffect
import com.lowbottgames.ph.constitution.ui.components.ReadingMaxWidth
import com.lowbottgames.ph.constitution.ui.components.bringIntoViewOnce
import com.lowbottgames.ph.constitution.ui.components.rememberListDetailNavigator
import com.lowbottgames.ph.constitution.ui.study.StudyState
import com.lowbottgames.ph.constitution.ui.theme.ConstitutionTheme
import com.lowbottgames.ph.constitution.ui.theme.highlight
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.action_cancel
import philippineconstitution.shared.generated.resources.destination_quiz
import philippineconstitution.shared.generated.resources.filter_count
import philippineconstitution.shared.generated.resources.ic_cancel
import philippineconstitution.shared.generated.resources.ic_check_circle
import philippineconstitution.shared.generated.resources.ic_restart
import philippineconstitution.shared.generated.resources.quiz_choice_correct
import philippineconstitution.shared.generated.resources.quiz_choice_incorrect
import philippineconstitution.shared.generated.resources.quiz_correct
import philippineconstitution.shared.generated.resources.quiz_incorrect
import philippineconstitution.shared.generated.resources.quiz_load_error
import philippineconstitution.shared.generated.resources.quiz_missed_empty
import philippineconstitution.shared.generated.resources.quiz_next
import philippineconstitution.shared.generated.resources.quiz_practice_all
import philippineconstitution.shared.generated.resources.quiz_practice_missed
import philippineconstitution.shared.generated.resources.quiz_read_section
import philippineconstitution.shared.generated.resources.quiz_reset
import philippineconstitution.shared.generated.resources.quiz_reset_confirm
import philippineconstitution.shared.generated.resources.quiz_reset_message
import philippineconstitution.shared.generated.resources.quiz_reset_title
import philippineconstitution.shared.generated.resources.quiz_score

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun QuizScreen(
    constitution: Constitution,
    quizRepository: QuizRepository,
    quizProgressRepository: QuizProgressRepository,
    preferences: ReadingPreferences,
    study: StudyState,
    onZoom: (Float) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuizViewModel = viewModel {
        QuizViewModel(
            constitution = constitution,
            repository = quizRepository,
            progressRepository = quizProgressRepository,
            savedStateHandle = createSavedStateHandle(),
        )
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reader = viewModel.reader
    val readerListState = rememberLazyListState()
    val navigator = rememberListDetailNavigator(
        scaffoldDirective = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
            .copy(maxHorizontalPartitions = 1),
    )
    val scope = rememberCoroutineScope()

    ReaderTargetEffect(reader, readerListState)

    ListDetailLayout(
        navigator = navigator,
        modifier = modifier,
        listPane = {
            QuizContent(
                uiState = uiState,
                onRetry = viewModel::load,
                onPracticeClick = viewModel::onPracticeClick,
                onChoiceClick = viewModel::onChoiceClick,
                onReadClick = { question ->
                    viewModel.onReadClick(question)
                    scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail) }
                },
                onNextClick = viewModel::onNextClick,
                onScoreReset = viewModel::onScoreReset,
            )
        },
        detailPane = {
            ReaderPane(
                reader = reader,
                listState = readerListState,
                preferences = preferences,
                study = study,
                showBackButton = true,
                onBackClick = { scope.launch { navigator.navigateBack() } },
                onZoom = onZoom,
            )
        },
    )
}

@Composable
private fun QuizContent(
    uiState: QuizUiState,
    onRetry: () -> Unit,
    onPracticeClick: (QuizPractice) -> Unit,
    onChoiceClick: (String) -> Unit,
    onReadClick: (QuizQuestion) -> Unit,
    onNextClick: () -> Unit,
    onScoreReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            QuizTopBar(
                score = (uiState as? QuizUiState.Ready)?.score,
                onScoreReset = onScoreReset,
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            QuizUiState.Loading -> LoadingContent(contentModifier)
            QuizUiState.Error -> ErrorContent(
                message = stringResource(Res.string.quiz_load_error),
                onRetry = onRetry,
                modifier = contentModifier,
            )
            is QuizUiState.Ready -> Column(modifier = contentModifier) {
                PracticeOptions(
                    options = uiState.options,
                    selected = uiState.practice,
                    onPracticeClick = onPracticeClick,
                )
                if (uiState.question == null) {
                    CenteredMessage(stringResource(Res.string.quiz_missed_empty))
                } else {
                    key(uiState.question) {
                        QuestionContent(
                            question = uiState.question,
                            selectedChoice = uiState.selectedChoice,
                            onChoiceClick = onChoiceClick,
                            onReadClick = { onReadClick(uiState.question) },
                            onNextClick = onNextClick,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuizTopBar(
    score: QuizScore?,
    onScoreReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visibleScore = score?.takeIf { it.answered > 0 }
    var isConfirmingReset by rememberSaveable { mutableStateOf(false) }

    TopAppBar(
        title = { Text(stringResource(Res.string.destination_quiz)) },
        subtitle = {
            visibleScore?.let {
                Text(stringResource(Res.string.quiz_score, it.correct, it.answered))
            }
        },
        modifier = modifier,
        actions = {
            if (visibleScore != null) {
                IconButton(onClick = { isConfirmingReset = true }) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_restart),
                        contentDescription = stringResource(Res.string.quiz_reset),
                    )
                }
            }
        },
    )

    if (isConfirmingReset) {
        ConfirmationDialog(
            title = stringResource(Res.string.quiz_reset_title),
            text = stringResource(Res.string.quiz_reset_message),
            confirmLabel = stringResource(Res.string.quiz_reset_confirm),
            dismissLabel = stringResource(Res.string.action_cancel),
            onConfirm = {
                isConfirmingReset = false
                onScoreReset()
            },
            onDismiss = { isConfirmingReset = false },
        )
    }
}

@Composable
private fun PracticeOptions(
    options: List<PracticeOption>,
    selected: QuizPractice,
    onPracticeClick: (QuizPractice) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(options) { (practice, questionCount) ->
            val name = when (practice) {
                QuizPractice.All -> stringResource(Res.string.quiz_practice_all)
                QuizPractice.Missed -> stringResource(Res.string.quiz_practice_missed)
                is QuizPractice.OfArticle -> practice.article.label
            }
            FilterChip(
                selected = practice == selected,
                onClick = { onPracticeClick(practice) },
                label = { Text(stringResource(Res.string.filter_count, name, questionCount)) },
            )
        }
    }
}

@Composable
private fun QuestionContent(
    question: QuizQuestion,
    selectedChoice: String?,
    onChoiceClick: (String) -> Unit,
    onReadClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier.widthIn(max = ReadingMaxWidth).fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = question.question,
                modifier = Modifier.padding(bottom = 12.dp).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            question.choices.forEach { choice ->
                ChoiceCard(
                    text = choice,
                    status = question.statusOf(choice, selectedChoice),
                    enabled = selectedChoice == null,
                    onClick = { onChoiceClick(choice) },
                )
            }
            if (selectedChoice != null) {
                AnswerFeedback(
                    isCorrect = selectedChoice == question.answer,
                    citation = question.citation,
                    onReadClick = onReadClick,
                    onNextClick = onNextClick,
                    modifier = Modifier.bringIntoViewOnce(),
                )
            }
        }
    }
}

private enum class ChoiceStatus { Neutral, Correct, Incorrect }

private fun QuizQuestion.statusOf(choice: String, selectedChoice: String?): ChoiceStatus = when {
    selectedChoice == null -> ChoiceStatus.Neutral
    choice == answer -> ChoiceStatus.Correct
    choice == selectedChoice -> ChoiceStatus.Incorrect
    else -> ChoiceStatus.Neutral
}

@Composable
private fun ChoiceCard(
    text: String,
    status: ChoiceStatus,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = when (status) {
        ChoiceStatus.Neutral -> Color.Transparent
        ChoiceStatus.Correct -> colorScheme.highlight(HighlightColor.Green)
        ChoiceStatus.Incorrect -> colorScheme.errorContainer
    }
    val contentColor = when (status) {
        ChoiceStatus.Incorrect -> colorScheme.onErrorContainer
        else -> colorScheme.onSurface
    }

    OutlinedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        colors = CardDefaults.outlinedCardColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor,
        ),
    ) {
        Row(
            modifier = Modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = text,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
            )
            when (status) {
                ChoiceStatus.Neutral -> Unit
                ChoiceStatus.Correct -> Icon(
                    painter = painterResource(Res.drawable.ic_check_circle),
                    contentDescription = stringResource(Res.string.quiz_choice_correct),
                )
                ChoiceStatus.Incorrect -> Icon(
                    painter = painterResource(Res.drawable.ic_cancel),
                    contentDescription = stringResource(Res.string.quiz_choice_incorrect),
                )
            }
        }
    }
}

@Composable
private fun AnswerFeedback(
    isCorrect: Boolean,
    citation: String,
    onReadClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(
                if (isCorrect) Res.string.quiz_correct else Res.string.quiz_incorrect,
            ),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleMedium,
        )
        OutlinedButton(onClick = onReadClick, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.quiz_read_section, citation))
        }
        Button(onClick = onNextClick, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.quiz_next))
        }
    }
}

@Preview
@Composable
private fun QuizContentPreview() {
    ConstitutionTheme {
        QuizContent(
            uiState = QuizUiState.Ready(
                options = listOf(
                    PracticeOption(QuizPractice.All, 206),
                    PracticeOption(QuizPractice.Missed, 3),
                ),
                practice = QuizPractice.All,
                score = QuizScore(correct = 12, answered = 15),
                question = QuizQuestion(
                    question = "How many Senators are there?",
                    choices = listOf("12", "24", "20", "36"),
                    answer = "24",
                    article = "Article VI",
                    section = 2,
                ),
                selectedChoice = "20",
            ),
            onRetry = {},
            onPracticeClick = {},
            onChoiceClick = {},
            onReadClick = {},
            onNextClick = {},
            onScoreReset = {},
        )
    }
}
