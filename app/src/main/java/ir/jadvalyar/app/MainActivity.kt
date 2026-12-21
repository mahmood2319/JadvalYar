package ir.jadvalyar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JadvalYarScreen() }
    }
}

private val ink = Color(0xFF253247)
private val paper = Color(0xFFF5F1E8)
private val accent = Color(0xFFB66A3C)
private val pale = Color(0xFFE9DFD0)

@Composable
fun JadvalYarScreen() {
    var gridSize by remember { mutableIntStateOf(11) }
    var difficulty by remember { mutableStateOf(PuzzleDifficulty.MEDIUM) }
    var puzzle by remember { mutableStateOf(CrosswordEngine.generate(size = gridSize, difficulty = difficulty)) }
    var entered by remember { mutableStateOf<Map<Int, Char>>(emptyMap()) }
    var selectedCell by remember { mutableIntStateOf(0) }
    var selectedEntryIndex by remember { mutableIntStateOf(0) }
    var answerInput by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val activeEntry = puzzle.entries.getOrNull(selectedEntryIndex)
    val activeCells = remember(puzzle, selectedEntryIndex) {
        activeEntry?.let { entryCells(it, puzzle.size) }?.toSet() ?: emptySet()
    }
    val cellSize = 30.dp

    fun selectEntry(index: Int) {
        if (index in puzzle.entries.indices) {
            selectedEntryIndex = index
            val entry = puzzle.entries[index]
            selectedCell = entry.row * puzzle.size + entry.col
            answerInput = entryCells(entry, puzzle.size).mapNotNull { entered[it] }.joinToString("")
            keyboardController?.hide()
        }
    }

    fun openAnswerKeyboard() {
        if (activeEntry != null) {
            answerInput = entryCells(activeEntry, puzzle.size).mapNotNull { entered[it] }.joinToString("")
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = ink, secondary = accent, background = paper)) {
        Box(Modifier.fillMaxSize().background(paper)) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("جدول‌یار", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = ink)
                Text("جدول واژه‌های متقاطع فارسی", color = Color.DarkGray, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("اندازه", color = ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    listOf(11, 13, 15).forEach { size ->
                        FilterChip(selected = gridSize == size, onClick = {
                            gridSize = size
                            puzzle = CrosswordEngine.generate(size = size, difficulty = difficulty)
                            entered = emptyMap(); selectedEntryIndex = 0; selectedCell = 0; answerInput = ""
                            keyboardController?.hide()
                        }, label = { Text("$size×$size") })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("سختی", color = ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    PuzzleDifficulty.values().forEach { level ->
                        FilterChip(selected = difficulty == level, onClick = {
                            difficulty = level
                            puzzle = CrosswordEngine.generate(size = gridSize, difficulty = level)
                            entered = emptyMap(); selectedEntryIndex = 0; selectedCell = 0; answerInput = ""
                            keyboardController?.hide()
                        }, label = { Text(level.label) })
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = {
                        puzzle = CrosswordEngine.generate(size = gridSize, difficulty = difficulty, seed = System.nanoTime())
                        entered = emptyMap(); selectedEntryIndex = 0; selectedCell = 0; answerInput = ""
                        keyboardController?.hide()
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text("جدول تازه") }
                    OutlinedButton(onClick = { entered = emptyMap(); answerInput = "" }) { Text("پاک‌کردن جواب‌ها") }
                }
                Spacer(Modifier.height(8.dp))

                Box(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(10.dp)) {
                        Column(Modifier.padding(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            for (r in 0 until puzzle.size) {
                                Row {
                                    for (c in 0 until puzzle.size) {
                                        val index = r * puzzle.size + c
                                        val isOpen = puzzle.solution[r][c] != null
                                        val isSelected = index == selectedCell
                                        val inWord = index in activeCells
                                        Box(
                                            Modifier.size(cellSize).padding(0.5.dp)
                                                .background(when {
                                                    !isOpen -> ink
                                                    isSelected -> Color(0xFFFFD58A)
                                                    inWord -> Color(0xFFFFF0D5)
                                                    else -> Color.White
                                                })
                                                .border(0.5.dp, Color(0xFFB9B2A8))
                                                .clickable(enabled = isOpen) {
                                                    selectedCell = index
                                                    val candidates = puzzle.entries.indices.filter { candidate ->
                                                        index in entryCells(puzzle.entries[candidate], puzzle.size)
                                                    }
                                                    val currentIndex = candidates.indexOf(selectedEntryIndex)
                                                    val match = when {
                                                        candidates.isEmpty() -> -1
                                                        candidates.size == 1 -> candidates.first()
                                                        currentIndex >= 0 -> candidates[(currentIndex + 1) % candidates.size]
                                                        else -> candidates.first()
                                                    }
                                                    if (match >= 0) selectEntry(match)
                                                    selectedCell = index
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isOpen) Text(entered[index]?.toString() ?: "", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ink)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(9.dp))
                Text("سرنخ انتخاب‌شده", color = ink, fontWeight = FontWeight.Bold)
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = pale)) {
                    Column(Modifier.padding(10.dp)) {
                        Text(activeEntry?.let { "${it.number}. ${if (it.direction == WordDirection.ACROSS) "افقی" else "عمودی"}" } ?: "سرنخی موجود نیست", color = accent, fontWeight = FontWeight.Bold)
                        Text(activeEntry?.clue ?: "برای این جدول هنوز واژه‌ای چیده نشده است.", color = ink)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { openAnswerKeyboard() }, enabled = activeEntry != null, colors = ButtonDefaults.buttonColors(containerColor = ink)) {
                        Text("نوشتن پاسخ")
                    }
                    OutlinedButton(onClick = {
                        if (activeEntry != null) {
                            val cells = entryCells(activeEntry, puzzle.size)
                            entered = entered - cells.toSet()
                            answerInput = ""
                            selectedCell = cells.first()
                        }
                    }, enabled = activeEntry != null) { Text("پاک‌کردن این پاسخ") }
                }

                Spacer(Modifier.height(8.dp))
                Text("همه سرنخ‌ها • ${puzzle.entries.size} واژه", color = ink, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("افقی", color = accent, fontWeight = FontWeight.Bold)
                        puzzle.entries.filter { it.direction == WordDirection.ACROSS }.forEach { entry ->
                            ClueLine(entry, selectedEntryIndex, puzzle) { selectEntry(puzzle.entries.indexOf(entry)) }
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text("عمودی", color = accent, fontWeight = FontWeight.Bold)
                        puzzle.entries.filter { it.direction == WordDirection.DOWN }.forEach { entry ->
                            ClueLine(entry, selectedEntryIndex, puzzle) { selectEntry(puzzle.entries.indexOf(entry)) }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }

            BasicTextField(
                value = answerInput,
                onValueChange = { raw ->
                    val entry = puzzle.entries.getOrNull(selectedEntryIndex) ?: return@BasicTextField
                    val cells = entryCells(entry, puzzle.size)
                    val clean = raw.replace("‌", "").replace("ي", "ی").replace("ك", "ک")
                    answerInput = clean.take(cells.size)
                    val updated = entered.toMutableMap()
                    cells.forEachIndexed { i, cell ->
                        if (i < answerInput.length) updated[cell] = answerInput[i] else updated.remove(cell)
                    }
                    entered = updated
                    val nextIndex = (answerInput.length).coerceAtMost(cells.lastIndex)
                    selectedCell = cells[nextIndex]
                },
                modifier = Modifier.align(Alignment.BottomStart).size(1.dp).focusRequester(focusRequester),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = Color.Transparent, fontSize = 1.sp)
            )
        }
    }
}

@Composable
private fun ClueLine(entry: ClueEntry, selectedIndex: Int, puzzle: CrosswordPuzzle, onClick: () -> Unit) {
    val index = puzzle.entries.indexOf(entry)
    Text(
        text = "${entry.number}. ${entry.clue}",
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 3.dp)
            .background(if (index == selectedIndex) Color(0xFFFFE7C2) else Color.Transparent, RoundedCornerShape(5.dp))
            .padding(horizontal = 4.dp, vertical = 3.dp),
        fontSize = 11.sp,
        color = ink
    )
}

private fun entryCells(entry: ClueEntry, size: Int): List<Int> =
    (0 until entry.word.length).map { offset ->
        (entry.row + if (entry.direction == WordDirection.DOWN) offset else 0) * size +
            entry.col + if (entry.direction == WordDirection.ACROSS) offset else 0
    }
