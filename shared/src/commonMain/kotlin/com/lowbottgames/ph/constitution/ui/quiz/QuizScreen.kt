package com.lowbottgames.ph.constitution.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lowbottgames.ph.constitution.data.Constitution
import com.lowbottgames.ph.constitution.data.HighlightColor
import com.lowbottgames.ph.constitution.data.QuizQuestion
import com.lowbottgames.ph.constitution.data.QuizRepository
import com.lowbottgames.ph.constitution.ui.components.ErrorContent
import com.lowbottgames.ph.constitution.ui.components.LoadingContent
import com.lowbottgames.ph.constitution.ui.components.ReadingMaxWidth
import com.lowbottgames.ph.constitution.ui.components.bringIntoViewOnce
import com.lowbottgames.ph.constitution.ui.theme.ConstitutionTheme
import com.lowbottgames.ph.constitution.ui.theme.highlight
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.destination_quiz
import philippineconstitution.shared.generated.resources.ic_cancel
import philippineconstitution.shared.generated.resources.ic_check_circle
import philippineconstitution.shared.generated.resources.quiz_choice_correct
import philippineconstitution.shared.generated.resources.quiz_choice_incorrect
import philippineconstitution.shared.generated.resources.quiz_correct
import philippineconstitution.shared.generated.resources.quiz_incorrect
import philippineconstitution.shared.generated.resources.quiz_load_error
import philippineconstitution.shared.generated.resources.quiz_next
import philippineconstitution.shared.generated.resources.quiz_read_section

@Composable
fun QuizScreen(
    constitution: Constitution,
    repository: QuizRepository,
    onReadClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuizViewModel = viewModel { QuizViewModel(constitution, repository) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    QuizContent(
        uiState = uiState,
        onRetry = viewModel::load,
        onChoiceClick = viewModel::onChoiceClick,
        onReadClick = onReadClick,
        onNextClick = viewModel::onNextClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuizContent(
    uiState: QuizUiState,
    onRetry: () -> Unit,
    onChoiceClick: (String) -> Unit,
    onReadClick: (String) -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(Res.string.destination_quiz)) }) },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            QuizUiState.Loading -> LoadingContent(contentModifier)
            QuizUiState.Error -> ErrorContent(
                message = stringResource(Res.string.quiz_load_error),
                onRetry = onRetry,
                modifier = contentModifier,
            )
            is QuizUiState.Ready -> key(uiState.question) {
                QuestionContent(
                    uiState = uiState,
                    onChoiceClick = onChoiceClick,
                    onReadClick = onReadClick,
                    onNextClick = onNextClick,
                    modifier = contentModifier,
                )
            }
        }
    }
}

@Composable
private fun QuestionContent(
    uiState: QuizUiState.Ready,
    onChoiceClick: (String) -> Unit,
    onReadClick: (String) -> Unit,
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
                text = uiState.question.question,
                modifier = Modifier.padding(bottom = 12.dp).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            uiState.question.choices.forEach { choice ->
                ChoiceCard(
                    text = choice,
                    status = uiState.statusOf(choice),
                    enabled = !uiState.isAnswered,
                    onClick = { onChoiceClick(choice) },
                )
            }
            if (uiState.isAnswered) {
                AnswerFeedback(
                    isCorrect = uiState.isCorrect,
                    citation = uiState.question.citation,
                    onReadClick = uiState.sectionId?.let { sectionId -> { onReadClick(sectionId) } },
                    onNextClick = onNextClick,
                    modifier = Modifier.bringIntoViewOnce(),
                )
            }
        }
    }
}

private enum class ChoiceStatus { Neutral, Correct, Incorrect }

private fun QuizUiState.Ready.statusOf(choice: String): ChoiceStatus = when {
    !isAnswered -> ChoiceStatus.Neutral
    choice == question.answer -> ChoiceStatus.Correct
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
    onReadClick: (() -> Unit)?,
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
        onReadClick?.let {
            OutlinedButton(onClick = it, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.quiz_read_section, citation))
            }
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
                question = QuizQuestion(
                    question = "How many Senators are there?",
                    choices = listOf("12", "24", "20", "36"),
                    answer = "24",
                    article = "Article VI",
                    section = 2,
                ),
                sectionId = "article-6-section-2",
                selectedChoice = "20",
            ),
            onRetry = {},
            onChoiceClick = {},
            onReadClick = {},
            onNextClick = {},
        )
    }
}
