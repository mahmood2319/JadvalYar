package ir.jadvalyar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    var puzzle by remember { mutableStateOf(CrosswordEngine.generate()) }
    var entered by remember { mutableStateOf<Map<Int, Char>>(emptyMap()) }
    var selectedCell by remember { mutableIntStateOf(0) }
    var selectedEntryIndex by remember { mutableIntStateOf(0) }
    val activeEntry = puzzle.entries.getOrNull(selectedEntryIndex)
    val activeCells = remember(puzzle, selectedEntryIndex) {
        activeEntry?.let { entryCells(it, puzzle.size) }?.toSet() ?: emptySet()
    }
    val startNumbers = remember(puzzle) {
        puzzle.entries.associate { (it.row * puzzle.size + it.col) to it.number }
    }
    val keyboard = listOf("ا","آ","ب","پ","ت","ث","ج","چ","ح","خ","د","ذ","ر","ز","ژ","س","ش","ص","ض","ط","ظ","ع","غ","ف","ق","ک","گ","ل","م","ن","و","ه","ی")

    MaterialTheme(colorScheme = lightColorScheme(primary = ink, secondary = accent, background = paper)) {
        Column(
            Modifier.fillMaxSize().background(paper).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("جدول‌یار", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = ink)
            Text("جدول فارسی ۱۵ × ۱۵  •  واژه‌های متقاطع", color = Color.DarkGray, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = {
                    puzzle = CrosswordEngine.generate(seed = System.nanoTime())
                    entered = emptyMap()
                    selectedEntryIndex = 0
                    selectedCell = 0
                }, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                    Text("جدول تازه")
                }
                OutlinedButton(onClick = { entered = emptyMap() }) { Text("پاک‌کردن جواب‌ها") }
            }
            Spacer(Modifier.height(12.dp))

            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(10.dp)) {
                Column(Modifier.padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    for (r in 0 until puzzle.size) {
                        Row {
                            for (c in 0 until puzzle.size) {
                                val index = r * puzzle.size + c
                                val solutionCell = puzzle.solution[r][c]
                                val isOpen = solutionCell != null
                                val isSelected = index == selectedCell
                                val inWord = index in activeCells
                                val shown = entered[index]?.toString() ?: ""
                                Box(
                                    Modifier.size(21.dp).padding(0.45.dp)
                                        .background(
                                            when {
                                                !isOpen -> ink
                                                isSelected -> Color(0xFFFFD58A)
                                                inWord -> Color(0xFFFFF0D5)
                                                else -> Color.White
                                            }
                                        )
                                        .border(0.45.dp, Color(0xFFB9B2A8))
                                        .clickable(enabled = isOpen) {
                                            selectedCell = index
                                            val match = puzzle.entries.indexOfFirst { entry ->
                                                entry.direction == activeEntry?.direction && index in entryCells(entry, puzzle.size)
                                            }.takeIf { it >= 0 } ?: puzzle.entries.indexOfFirst { index in entryCells(it, puzzle.size) }
                                            if (match >= 0) selectedEntryIndex = match
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isOpen) {
                                        Text(shown, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ink)
                                        val number = startNumbers[index]
                                        if (number != null) {
                                            Text(
                                                number.toString(),
                                                modifier = Modifier.align(Alignment.TopStart).padding(start = 1.dp),
                                                fontSize = 5.sp,
                                                color = Color.Gray,
                                                lineHeight = 6.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("سرنخ انتخاب‌شده", color = ink, fontWeight = FontWeight.Bold)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = pale)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        activeEntry?.let { "${it.number}. ${if (it.direction == WordDirection.ACROSS) "افقی" else "عمودی"}" } ?: "سرنخی موجود نیست",
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(activeEntry?.clue ?: "برای این جدول هنوز واژه‌ای چیده نشده است.", color = ink)
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = activeEntry?.direction == WordDirection.ACROSS,
                    onClick = { selectDirection(puzzle, selectedCell, WordDirection.ACROSS) { selectedEntryIndex = it } },
                    label = { Text("افقی") }
                )
                FilterChip(
                    selected = activeEntry?.direction == WordDirection.DOWN,
                    onClick = { selectDirection(puzzle, selectedCell, WordDirection.DOWN) { selectedEntryIndex = it } },
                    label = { Text("عمودی") }
                )
                OutlinedButton(onClick = {
                    entered = entered - selectedCell
                }) { Text("حذف حرف") }
            }

            Spacer(Modifier.height(8.dp))
            Text("همه سرنخ‌ها  •  ${puzzle.entries.size} واژه", color = ink, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("افقی", color = accent, fontWeight = FontWeight.Bold)
                    puzzle.entries.filter { it.direction == WordDirection.ACROSS }.forEach { entry ->
                        ClueLine(entry, selectedEntryIndex, puzzle) {
                            selectedEntryIndex = puzzle.entries.indexOf(entry)
                            selectedCell = entry.row * puzzle.size + entry.col
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text("عمودی", color = accent, fontWeight = FontWeight.Bold)
                    puzzle.entries.filter { it.direction == WordDirection.DOWN }.forEach { entry ->
                        ClueLine(entry, selectedEntryIndex, puzzle) {
                            selectedEntryIndex = puzzle.entries.indexOf(entry)
                            selectedCell = entry.row * puzzle.size + entry.col
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text("صفحه‌کلید فارسی", color = ink, fontWeight = FontWeight.Bold)
            for (chunk in keyboard.chunked(7)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    chunk.forEach { letter ->
                        TextButton(
                            onClick = {
                                val entry = puzzle.entries.getOrNull(selectedEntryIndex)
                                if (entry != null && selectedCell in entryCells(entry, puzzle.size)) {
                                    entered = entered + (selectedCell to letter.first())
                                    val cells = entryCells(entry, puzzle.size)
                                    val next = cells.indexOf(selectedCell) + 1
                                    if (next in cells.indices) selectedCell = cells[next]
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 3.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text(letter, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
            Text("پاسخ‌ها در خانه‌های سفید وارد می‌شوند؛ جدول تازه، چیدمان دیگری می‌سازد.", fontSize = 11.sp, color = Color.Gray)
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ClueLine(entry: ClueEntry, selectedIndex: Int, puzzle: CrosswordPuzzle, onClick: () -> Unit) {
    val index = puzzle.entries.indexOf(entry)
    Text(
        text = "${entry.number}. ${entry.clue}",
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp)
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

private fun selectDirection(
    puzzle: CrosswordPuzzle,
    cell: Int,
    direction: WordDirection,
    onSelected: (Int) -> Unit
) {
    val index = puzzle.entries.indexOfFirst { it.direction == direction && cell in entryCells(it, puzzle.size) }
    if (index >= 0) onSelected(index)
}
