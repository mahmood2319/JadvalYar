package ir.jadvalyar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Composable
fun JadvalYarScreen() {
    var selected by remember { mutableIntStateOf(0) }
    var vertical by remember { mutableStateOf(false) }
    var letters by remember { mutableStateOf(mutableMapOf<Int, String>()) }
    val keyboard = listOf("ا","ب","پ","ت","ث","ج","چ","ح","خ","د","ر","ز","س","ش","ع","ف","ق","ک","گ","ل","م","ن","و","ه","ی")
    val black = remember { (0 until 225).filter { i ->
        val r=i/15; val c=i%15
        (r==0 && c in 0..2) || (r==2 && c in 5..7) || (r==5 && c in 0..1) ||
        (r==7 && c in 11..14) || (r==10 && c in 4..6) || (r==14 && c in 12..14)
    }.toSet() }
    MaterialTheme(colorScheme = lightColorScheme(primary=ink, secondary=accent, background=paper)) {
        Column(Modifier.fillMaxSize().background(paper).padding(16.dp), horizontalAlignment=Alignment.CenterHorizontally) {
            Text("جدول‌یار", fontSize=28.sp, fontWeight=FontWeight.Bold, color=ink)
            Text("جدول روزانه • ۱۵ × ۱۵ • دشواری ترکیبی", color=Color.DarkGray, fontSize=13.sp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                FilterChip(selected=!vertical, onClick={vertical=false}, label={Text("افقی")})
                FilterChip(selected=vertical, onClick={vertical=true}, label={Text("عمودی")})
                OutlinedButton(onClick={ { letters=mutableMapOf() } }) { Text("پاک‌کردن") }
            }
            Spacer(Modifier.height(10.dp))
            LazyVerticalGrid(columns=GridCells.Fixed(15), modifier=Modifier.fillMaxWidth().aspectRatio(1f)) {
                items((0 until 225).toList()) { i ->
                    val isBlack=i in black
                    Box(Modifier.aspectRatio(1f).padding(0.5.dp)
                        .background(if(isBlack) ink else Color.White)
                        .border(if(selected==i) 2.dp else 0.4.dp, if(selected==i) accent else Color.LightGray)
                        .clickable(enabled=!isBlack) { selected=i },
                        contentAlignment=Alignment.Center) {
                        if(!isBlack) Text(letters[i] ?: "", fontSize=11.sp, color=ink, fontWeight=FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("سرنخ‌های نمونه", fontWeight=FontWeight.Bold, color=ink)
            Text("افقی: واژه‌ای برای آغاز یک روز تازه", fontSize=13.sp)
            Text("عمودی: نام یکی از فصل‌های سال", fontSize=13.sp)
            Spacer(Modifier.height(10.dp))
            Text("حروف فارسی", fontWeight=FontWeight.Bold, color=ink)
            LazyVerticalGrid(columns=GridCells.Fixed(7), modifier=Modifier.weight(1f, fill=false)) {
                items(keyboard) { letter ->
                    TextButton(onClick={ if(selected !in black) { letters=letters.toMutableMap().also { it[selected]=letter }; selected=(selected+1).coerceAtMost(224) } }) {
                        Text(letter, fontSize=19.sp, fontWeight=FontWeight.Bold)
                    }
                }
            }
            Text("نسخه آغازین رابط حل جدول؛ بانک واژگان و موتور تولید جدول در مرحله بعد تکمیل می‌شود.", fontSize=11.sp, color=Color.Gray)
        }
    }
}
