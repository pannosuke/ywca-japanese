@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package dev.ericallerton.yoruben.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ericallerton.yoruben.core.KanjiEntry
import dev.ericallerton.yoruben.core.KanjiMnemonic

data class HomeUi(val date: String, val sections: List<Pair<String, String>>)

data class ReviewUi(
    val counter: String,
    val word: String,
    val revealed: Boolean,
    val meaning: String,
    val definition: String,
    val sentence: String,
    val sentenceEn: String,
    val empty: String?,
    val offerSaved: Boolean,
    val summary: List<Pair<String, String>>?,
    val status: String,
    val cardNote: String = "",
    val kanjiIntro: String = "",
    val kanji: List<KanjiMnemonic> = emptyList(),
    val kanjiEntries: List<KanjiEntry> = emptyList(),
)

data class QuizUi(
    val setup: Boolean,
    val lessons: List<Pair<String, String>>,
    val lessonId: String?,
    val sources: Set<String>,
    val weakOnly: Boolean,
    val count: Int,
    val counter: String,
    val prompt: String,
    val promptEn: String,
    val choices: List<String>,
    val picked: String,
    val typed: String,
    val verdict: Boolean?,
    val expected: String,
    val reask: Boolean,
    val done: Boolean,
    val summary: String,
    val misses: List<String>,
    val empty: Boolean,
    val explain: String = "",
    val explainEn: String = "",
)

data class DrillUi(
    val counter: String,
    val word: String,
    val form: String,
    val prompt: String,
    val typed: String,
    val tiles: List<String>,
    val tileMode: Boolean,
    val verdict: Boolean?,
    val expected: String,
    val rule: String,
    val ruleEn: String,
    val focus: String = "all",
)

data class StoryItem(val id: String, val title: String, val detail: String)

data class ReadQuestion(val prompt: String, val choices: List<String>, val picked: Int, val correct: Int, val checked: Boolean)

data class ReadUi(val title: String, val level: String, val body: String, val questions: List<ReadQuestion>, val score: String?)

data class StatBlock(val title: String, val lines: List<Pair<String, String>>)

data class StatsUi(val blocks: List<StatBlock>)

data class SheetLine(
    val prompt: String,
    val typed: String,
    val expected: String,
    val correct: Boolean?,
    val explain: String = "",
    val explainEn: String = "",
)

data class SheetUi(val title: String, val lines: List<SheetLine>, val summary: String, val listing: List<Pair<String, String>>?)

@Composable
fun HomeScreen(ui: HomeUi, onOpen: (Int) -> Unit, onStart: () -> Unit) {
    Frame(bottom = { Thumb("Start review", onStart) }) {
        Text("よるべん", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Quiet(ui.date)
        Spacer(Modifier.height(36.dp))
        ui.sections.forEachIndexed { index, (title, subtitle) ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(index) }
                    .padding(vertical = 18.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Quiet(subtitle)
            }
            Hairline()
        }
    }
}

@Composable
fun ReviewScreen(
    ui: ReviewUi,
    known: Set<Char>,
    onClose: () -> Unit,
    onReveal: () -> Unit,
    onGrade: (Int) -> Unit,
    onSaved: () -> Unit,
) {
    Frame(
        bottom = {
            when {
                ui.summary != null || ui.empty != null -> Thumb("Close", onClose)
                !ui.revealed -> Thumb("Show answer", onReveal)
                else -> GradeRow(onGrade)
            }
        },
    ) {
        Close(onClose)
        Text("Review", style = MaterialTheme.typography.headlineMedium)
        if (ui.counter.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Quiet(ui.counter)
        }
        Spacer(Modifier.height(36.dp))
        if (ui.empty != null) {
            Text(ui.empty, style = MaterialTheme.typography.bodyLarge)
            if (ui.offerSaved) {
                Spacer(Modifier.height(20.dp))
                Text(
                    "Review the saved deck",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.clickable(onClick = onSaved),
                )
            }
            return@Frame
        }
        if (ui.summary != null) {
            ui.summary.forEach { (label, value) ->
                Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text(value, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(20.dp))
            }
            return@Frame
        }
        Column(
            Modifier.pointerInput(ui.word, ui.revealed) {
                if (!ui.revealed) return@pointerInput
                var acc = 0f
                detectHorizontalDragGestures(
                    onDragEnd = {
                        when {
                            acc > 120f -> onGrade(3)
                            acc < -120f -> onGrade(1)
                        }
                    },
                    onHorizontalDrag = { _, drag -> acc += drag },
                )
            },
        ) {
            RubyText(ui.word, MaterialTheme.typography.headlineLarge, known)
            AnimatedVisibility(ui.revealed, enter = fadeIn(tween(180))) {
                Column {
                    Spacer(Modifier.height(28.dp))
                    val exampleRule = ui.sentence.isNotBlank() &&
                        (ui.meaning.isNotBlank() || ui.definition.isNotBlank())
                    if (ui.meaning.isNotBlank()) {
                        Text(ui.meaning, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(16.dp))
                    }
                    if (ui.definition.isNotBlank()) {
                        MaybeRuby(ui.definition, MaterialTheme.typography.bodyLarge, known)
                        if (!exampleRule) Spacer(Modifier.height(16.dp))
                    }
                    if (exampleRule) {
                        Spacer(Modifier.height(12.dp))
                        SectionRule("例文[れいぶん]", known)
                        Spacer(Modifier.height(12.dp))
                    }
                    if (ui.sentence.isNotBlank()) {
                        MaybeRuby(ui.sentence, MaterialTheme.typography.bodyLarge, known)
                        Spacer(Modifier.height(8.dp))
                    }
                    if (ui.sentenceEn.isNotBlank()) Quiet(ui.sentenceEn)
                    if (ui.cardNote.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        SectionRule("メモ", known)
                        Spacer(Modifier.height(12.dp))
                        ui.cardNote.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
                            NoteLine(line, MaterialTheme.typography.bodyLarge, known)
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                    if (ui.kanjiIntro.isNotBlank() || ui.kanji.isNotEmpty() || ui.kanjiEntries.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        SectionRule("かんじ", known)
                        Spacer(Modifier.height(12.dp))
                        if (ui.kanjiIntro.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            NoteLine(ui.kanjiIntro, MaterialTheme.typography.bodyMedium, known)
                        }
                        if (ui.kanjiEntries.isNotEmpty()) {
                            ui.kanjiEntries.forEachIndexed { index, entry ->
                                if (index > 0) Spacer(Modifier.height(12.dp))
                                KanjiCard(entry, known)
                            }
                        } else {
                            val quiet = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            ui.kanji.forEach { bit ->
                                Spacer(Modifier.height(18.dp))
                                if (bit.kanji.isNotBlank()) {
                                    NoteLine(bit.kanji, MaterialTheme.typography.titleLarge, known)
                                    Spacer(Modifier.height(6.dp))
                                }
                                bit.parts.lines().filter { it.isNotBlank() }.forEach { line ->
                                    NoteLine(line, quiet, known)
                                    Spacer(Modifier.height(4.dp))
                                }
                                bit.english.lines().filter { it.isNotBlank() }.forEach { line ->
                                    NoteLine(line, MaterialTheme.typography.bodyMedium, known)
                                    Spacer(Modifier.height(4.dp))
                                }
                                if (bit.japanese.isNotBlank()) {
                                    NoteLine(bit.japanese, MaterialTheme.typography.bodyLarge, known)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                    Quiet("Swipe left Again, right Good")
                }
            }
        }
        if (ui.status.isNotBlank()) {
            Spacer(Modifier.height(16.dp))
            Text(ui.status, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun QuizScreen(
    ui: QuizUi,
    known: Set<Char>,
    onClose: () -> Unit,
    onLesson: (String?) -> Unit,
    onSource: (String) -> Unit,
    onWeak: () -> Unit,
    onCount: (Int) -> Unit,
    onStart: () -> Unit,
    onPick: (String) -> Unit,
    onType: (String) -> Unit,
    onCheck: () -> Unit,
    onNext: () -> Unit,
    onSheets: () -> Unit,
) {
    val action = when {
        ui.setup -> "Start quiz" to onStart
        ui.empty || ui.done -> "Close" to onClose
        ui.verdict == null -> "Check" to onCheck
        else -> "Next" to onNext
    }
    Frame(bottom = { Thumb(action.first, action.second, enabled = ui.setup || ui.done || ui.verdict != null || ui.picked.isNotBlank() || ui.typed.isNotBlank() || ui.choices.isEmpty()) }) {
        Close(onClose)
        Text("Quiz", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(28.dp))
        if (ui.setup) {
            Quiet("Lesson")
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ui.lessons.forEach { (id, label) ->
                    Selectable(label, (id.isEmpty() && ui.lessonId == null) || id == ui.lessonId) {
                        onLesson(id.ifEmpty { null })
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            Quiet("Source")
            Spacer(Modifier.height(8.dp))
            listOf(
                "deck" to "Deck",
                "worksheet" to "Worksheets",
                "homework" to "Homework",
                "class" to "Class quizzes",
            ).forEach { (id, label) ->
                Selectable(label, id in ui.sources) { onSource(id) }
            }
            Spacer(Modifier.height(20.dp))
            Selectable(if (ui.weakOnly) "Weak only" else "All items", ui.weakOnly, onWeak)
            Spacer(Modifier.height(20.dp))
            Quiet("Length")
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf(5, 8, 10).forEach { n ->
                    Selectable("$n", ui.count == n) { onCount(n) }
                }
            }
            Spacer(Modifier.height(32.dp))
            Text(
                "Grade a worksheet",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.clickable(onClick = onSheets),
            )
            return@Frame
        }
        if (ui.empty) {
            Text("Nothing matches this filter.", style = MaterialTheme.typography.bodyLarge)
            return@Frame
        }
        if (ui.done) {
            Text(ui.summary, style = MaterialTheme.typography.headlineMedium)
            if (ui.misses.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Quiet("Missed")
                Spacer(Modifier.height(12.dp))
                ui.misses.forEach { miss ->
                    MaybeRuby(miss, MaterialTheme.typography.bodyLarge, known)
                    Spacer(Modifier.height(12.dp))
                }
            }
            return@Frame
        }
        Quiet(ui.counter)
        if (ui.reask) {
            Spacer(Modifier.height(4.dp))
            Quiet("Asked again")
        }
        Spacer(Modifier.height(24.dp))
        MaybeRuby(ui.prompt, MaterialTheme.typography.headlineMedium, known)
        if (ui.promptEn.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Quiet(ui.promptEn)
        }
        Spacer(Modifier.height(24.dp))
        if (ui.choices.isEmpty()) {
            AnswerField(ui.typed, onType, onCheck)
        } else {
            ui.choices.forEach { choice ->
                val color = when {
                    ui.verdict != null && choice == ui.expected -> MaterialTheme.colorScheme.primary
                    ui.verdict == false && choice == ui.picked -> MaterialTheme.colorScheme.error
                    choice == ui.picked -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onBackground
                }
                MaybeRuby(
                    choice,
                    MaterialTheme.typography.bodyLarge.copy(color = color),
                    known,
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = ui.verdict == null) { onPick(choice) }
                        .padding(vertical = 14.dp),
                )
                Hairline()
            }
        }
        AnimatedVisibility(ui.verdict != null, enter = fadeIn(tween(160))) {
            Column {
                Spacer(Modifier.height(20.dp))
                Verdict(ui.verdict == true)
                if (ui.verdict == false) {
                    Spacer(Modifier.height(8.dp))
                    MaybeRuby(ui.expected, MaterialTheme.typography.titleLarge, known)
                }
                if (ui.explain.isNotBlank() || ui.explainEn.isNotBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Explain(ui.explain, ui.explainEn, known)
                }
            }
        }
    }
}

@Composable
fun DrillScreen(
    ui: DrillUi,
    known: Set<Char>,
    onClose: () -> Unit,
    onType: (String) -> Unit,
    onTile: (Int) -> Unit,
    onToggleTiles: () -> Unit,
    onCheck: () -> Unit,
    onNext: () -> Unit,
    onFocus: (String) -> Unit = {},
) {
    val waiting = ui.verdict == null
    Frame(bottom = { Thumb(if (waiting) "Check" else "Next", if (waiting) onCheck else onNext, enabled = !waiting || ui.typed.isNotBlank()) }) {
        Close(onClose)
        Text("Conjugation", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf("all" to "All", "past_negative" to "Past negative", "te" to "Te-form").forEach { (id, label) ->
                Selectable(label, ui.focus == id) { onFocus(id) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Quiet(ui.counter)
        Spacer(Modifier.height(36.dp))
        RubyText(ui.word, MaterialTheme.typography.headlineLarge, known)
        Spacer(Modifier.height(8.dp))
        MaybeRuby(ui.form, MaterialTheme.typography.titleMedium, known)
        Spacer(Modifier.height(4.dp))
        MaybeRuby(
            ui.prompt,
            MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            known,
        )
        Spacer(Modifier.height(24.dp))
        AnswerField(ui.typed, onType, onCheck, enabled = waiting)
        Spacer(Modifier.height(12.dp))
        Text(
            if (ui.tileMode) "Keyboard" else "Tiles",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.clickable(onClick = onToggleTiles),
        )
        if (ui.tileMode && waiting) {
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ui.tiles.forEachIndexed { index, tile ->
                    Text(
                        tile,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier
                            .clickable { onTile(index) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
        AnimatedVisibility(ui.verdict != null, enter = fadeIn(tween(160))) {
            Column {
                Spacer(Modifier.height(24.dp))
                Verdict(ui.verdict == true)
                if (ui.verdict == false) {
                    Spacer(Modifier.height(8.dp))
                    MaybeRuby(ui.expected, MaterialTheme.typography.headlineMedium, known)
                }
                Spacer(Modifier.height(16.dp))
                MaybeRuby(ui.rule, MaterialTheme.typography.bodyLarge, known)
                Spacer(Modifier.height(8.dp))
                Quiet(ui.ruleEn)
            }
        }
    }
}

@Composable
fun ReadListScreen(items: List<StoryItem>, known: Set<Char>, onClose: () -> Unit, onOpen: (String) -> Unit) {
    Frame(bottom = { Inset() }) {
        Close(onClose)
        Text("Read", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(28.dp))
        if (items.isEmpty()) {
            Text("No stories yet.", style = MaterialTheme.typography.bodyLarge)
        }
        items.forEach { item ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(item.id) }
                    .padding(vertical = 18.dp),
            ) {
                MaybeRuby(item.title, MaterialTheme.typography.titleMedium, known)
                Spacer(Modifier.height(4.dp))
                Quiet(item.detail)
            }
            Hairline()
        }
    }
}

@Composable
fun ReadScreen(ui: ReadUi, known: Set<Char>, onClose: () -> Unit, onPick: (Int, Int) -> Unit, onCheck: () -> Unit) {
    Frame(bottom = { Thumb(if (ui.score == null) "Check" else "Close", if (ui.score == null) onCheck else onClose) }) {
        Close(onClose)
        MaybeRuby(ui.title, MaterialTheme.typography.headlineMedium, known)
        Spacer(Modifier.height(8.dp))
        Quiet(ui.level)
        Spacer(Modifier.height(28.dp))
        ui.body.split('\n').map { it.trim() }.filter { it.isNotEmpty() }.forEachIndexed { index, paragraph ->
            if (index > 0) Spacer(Modifier.height(16.dp))
            MaybeRuby(paragraph, MaterialTheme.typography.bodyLarge.copy(lineHeight = 32.sp), known)
        }
        Spacer(Modifier.height(36.dp))
        Quiet("Questions")
        ui.questions.forEachIndexed { qIndex, question ->
            Spacer(Modifier.height(28.dp))
            Quiet("Question ${qIndex + 1}")
            Spacer(Modifier.height(8.dp))
            MaybeRuby(question.prompt, MaterialTheme.typography.titleLarge, known)
            Spacer(Modifier.height(16.dp))
            question.choices.forEachIndexed { cIndex, choice ->
                val mark = when {
                    question.checked && cIndex == question.correct -> ChoiceMark.Correct
                    question.checked && cIndex == question.picked -> ChoiceMark.Wrong
                    !question.checked && cIndex == question.picked -> ChoiceMark.Selected
                    else -> ChoiceMark.None
                }
                ReadChoice(choice, known, mark, enabled = !question.checked) { onPick(qIndex, cIndex) }
            }
        }
        if (ui.score != null) {
            Spacer(Modifier.height(24.dp))
            Text(ui.score, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
fun StatsScreen(ui: StatsUi, known: Set<Char>, onClose: () -> Unit, onShare: () -> Unit) {
    Frame(bottom = { Thumb("Share progress", onShare) }) {
        Close(onClose)
        Text("Stats", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(28.dp))
        ui.blocks.forEach { block ->
            if (block.title.isNotBlank()) {
                Quiet(block.title)
                Spacer(Modifier.height(12.dp))
            }
            block.lines.forEach { (label, value) ->
                MaybeRuby(label, MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant), known)
                Spacer(Modifier.height(2.dp))
                MaybeRuby(value, MaterialTheme.typography.titleLarge, known)
                Spacer(Modifier.height(18.dp))
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun SheetScreen(
    ui: SheetUi,
    known: Set<Char>,
    onClose: () -> Unit,
    onOpen: (Int) -> Unit,
    onType: (Int, String) -> Unit,
    onGrade: () -> Unit,
) {
    val listing = ui.listing
    val finished = ui.summary.isNotBlank()
    Frame(bottom = {
        if (listing != null) Inset() else Thumb(if (finished) "Close" else "Grade", if (finished) onClose else onGrade)
    }) {
        Close(onClose)
        Text(if (listing != null) "Homework" else "Worksheet", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        if (listing == null) MaybeRuby(ui.title, MaterialTheme.typography.titleMedium, known)
        if (ui.summary.isNotBlank()) {
            Spacer(Modifier.height(16.dp))
            Text(ui.summary, style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(Modifier.height(12.dp))
        if (listing != null) {
            listing.forEachIndexed { index, (title, detail) ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(index) }
                        .padding(vertical = 18.dp),
                ) {
                    MaybeRuby(title, MaterialTheme.typography.titleMedium, known)
                    Spacer(Modifier.height(4.dp))
                    Quiet(detail)
                }
                Hairline()
            }
            return@Frame
        }
        ui.lines.forEachIndexed { index, line ->
            Spacer(Modifier.height(20.dp))
            MaybeRuby(line.prompt, MaterialTheme.typography.bodyLarge, known)
            Spacer(Modifier.height(8.dp))
            if (line.correct == null) {
                AnswerField(line.typed, { onType(index, it) }, onGrade)
            } else {
                Text(
                    line.typed.ifBlank { "—" },
                    color = if (line.correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleMedium,
                )
                if (!line.correct) {
                    Spacer(Modifier.height(4.dp))
                    Quiet(line.expected)
                }
                if (line.explain.isNotBlank() || line.explainEn.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Explain(line.explain, line.explainEn, known)
                }
            }
        }
    }
}

@Composable
private fun Frame(bottom: @Composable () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = bottom,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            content = content,
        )
    }
}

@Composable
private fun Thumb(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    Column(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp),
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        ) {
            Text(text, fontFamily = Jp, fontSize = 16.sp)
        }
    }
}

@Composable
private fun GradeRow(onGrade: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf(1 to "Again", 2 to "Hard", 3 to "Good", 4 to "Easy").forEach { (ease, label) ->
            if (ease == 3) {
                Button(
                    onClick = { onGrade(ease) },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                ) {
                    Text(label, fontFamily = Jp, fontSize = 14.sp)
                }
            } else {
                OutlinedButton(
                    onClick = { onGrade(ease) },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                ) {
                    Text(label, fontFamily = Jp, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
                }
            }
        }
    }
}

@Composable
private fun Inset() {
    Spacer(Modifier.navigationBarsPadding().height(8.dp))
}

@Composable
private fun Close(onClose: () -> Unit) {
    Spacer(Modifier.height(8.dp))
    Text(
        "Close",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.clickable(onClick = onClose),
    )
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun NoteLine(text: String, style: TextStyle, known: Set<Char>) {
    if ('[' in text) MaybeRuby(text, style, known) else Text(text, style = style)
}

@Composable
private fun Explain(ruby: String, en: String, known: Set<Char>) {
    if (ruby.isNotBlank()) MaybeRuby(ruby, MaterialTheme.typography.bodyLarge, known)
    if (en.isNotBlank()) {
        if (ruby.isNotBlank()) Spacer(Modifier.height(8.dp))
        Quiet(en)
    }
}

@Composable
private fun Quiet(text: String) {
    Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
}

private enum class ChoiceMark { None, Selected, Correct, Wrong }

@Composable
private fun ReadChoice(
    text: String,
    known: Set<Char>,
    mark: ChoiceMark,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val wash = when (mark) {
        ChoiceMark.Selected, ChoiceMark.Correct -> scheme.primary.copy(alpha = 0.12f)
        ChoiceMark.Wrong -> scheme.error.copy(alpha = 0.14f)
        ChoiceMark.None -> Color.Transparent
    }
    val ink = when (mark) {
        ChoiceMark.Selected, ChoiceMark.Correct -> scheme.primary
        ChoiceMark.Wrong -> scheme.error
        ChoiceMark.None -> scheme.onBackground
    }
    val bar = when (mark) {
        ChoiceMark.None -> Color.Transparent
        ChoiceMark.Wrong -> scheme.error
        else -> scheme.primary
    }
    val label = when (mark) {
        ChoiceMark.Selected -> "Selected"
        ChoiceMark.Correct -> "Correct"
        ChoiceMark.Wrong -> "Incorrect"
        ChoiceMark.None -> ""
    }
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .background(wash)
                .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.padding(start = 2.dp).width(3.dp).height(28.dp).background(bar))
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 14.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
            ) {
                MaybeRuby(text, MaterialTheme.typography.bodyLarge.copy(color = ink), known)
            }
            if (label.isNotEmpty()) {
                Text(
                    label,
                    color = ink,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(end = 2.dp),
                )
            }
        }
        Hairline()
    }
}

@Composable
private fun Hairline() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
}

@Composable
internal fun SectionRule(label: String, known: Set<Char>) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(Modifier.weight(1f), 1.dp, MaterialTheme.colorScheme.outline)
        MaybeRuby(
            label,
            MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.5.sp,
            ),
            known,
            Modifier.padding(horizontal = 12.dp),
        )
        HorizontalDivider(Modifier.weight(1f), 1.dp, MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun Selectable(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.clickable(onClick = onClick).padding(vertical = 6.dp),
    )
}

@Composable
private fun Verdict(correct: Boolean) {
    Text(
        if (correct) "Correct" else "Incorrect",
        color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun AnswerField(value: String, onValue: (String) -> Unit, onDone: () -> Unit, enabled: Boolean = true) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.titleLarge,
        placeholder = { Text("Answer", fontFamily = Jp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
    )
}
