package com.aolcepte.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray

data class Question(
    val id: String,
    val subject: String,
    val question: String,
    val options: List<String>,
    val answerIndex: Int,
    val explanation: String,
    val sourceType: String,
    val sourceNote: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bank = loadQuestions()
        setContent { AOLCepteApp(bank) }
    }

    private fun loadQuestions(): List<Question> {
        val json = assets.open("questions.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(json)
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val opts = o.getJSONArray("options")
            Question(
                id = o.getString("id"),
                subject = o.getString("subject"),
                question = o.getString("question"),
                options = (0 until opts.length()).map { opts.getString(it) },
                answerIndex = o.getInt("answerIndex"),
                explanation = o.getString("explanation"),
                sourceType = o.getString("sourceType"),
                sourceNote = o.getString("sourceNote")
            )
        }
    }
}

private val Ink = Color(0xFF25233A)
private val Purple = Color(0xFF6558D3)
private val SurfaceSoft = Color(0xFFF6F5FC)
private val subjects = listOf("Türk Dili ve Edebiyatı", "Matematik", "Tarih", "Coğrafya", "Biyoloji")

@Composable
fun AOLCepteApp(bank: List<Question>) {
    var selectedSubject by remember { mutableStateOf<String?>(null) }
    var exam by remember { mutableStateOf<List<Question>>(emptyList()) }
    var answers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var current by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Purple,
            background = SurfaceSoft,
            surface = Color.White,
            onBackground = Ink,
            onSurface = Ink
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = SurfaceSoft) {
            when {
                selectedSubject == null -> HomeScreen(bank, onSelect = { selectedSubject = it })
                finished -> ResultScreen(
                    exam = exam, answers = answers,
                    onHome = { selectedSubject = null; exam = emptyList(); answers = emptyMap(); current = 0; finished = false },
                    onRetry = {
                        exam = bank.filter { it.subject == selectedSubject }.shuffled().take(20)
                        answers = emptyMap(); current = 0; finished = false
                    }
                )
                exam.isNotEmpty() -> QuizScreen(
                    subject = selectedSubject!!,
                    exam = exam,
                    current = current,
                    answers = answers,
                    onAnswer = { idx -> answers = answers + (current to idx) },
                    onPrevious = { if (current > 0) current-- },
                    onNext = { if (current < exam.lastIndex) current++ else finished = true },
                    onExit = { exam = emptyList(); answers = emptyMap(); current = 0; selectedSubject = null }
                )
                else -> SubjectScreen(
                    subject = selectedSubject!!,
                    count = bank.count { it.subject == selectedSubject },
                    onBack = { selectedSubject = null },
                    onStart = {
                        exam = bank.filter { it.subject == selectedSubject }.shuffled().take(20)
                        answers = emptyMap(); current = 0; finished = false
                    }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(bank: List<Question>, onSelect: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Purple, shape = RoundedCornerShape(16.dp)) {
                    Icon(Icons.Default.School, null, tint = Color.White, modifier = Modifier.padding(12.dp).size(28.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("AÖL Cepte", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("Ders çalışma ve deneme uygulaması", color = Color.Gray, fontSize = 13.sp)
                }
            }
        }
        item {
            Surface(color = Purple, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("Hedefine bir adım daha yaklaş!", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Dersini seç, 20 soruluk denemeni başlat.", color = Color.White.copy(alpha = .88f))
                    Spacer(Modifier.height(14.dp))
                    Text("${bank.size} başlangıç sorusu • ${subjects.size} ders", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item { Text("Derslerini seç", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink) }
        items(subjects) { subject ->
            val count = bank.count { it.subject == subject }
            Surface(
                color = Color.White, shape = RoundedCornerShape(18.dp),
                shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth().clickable { onSelect(subject) }
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Color(0xFFEDEBFA), shape = RoundedCornerShape(13.dp)) {
                        Icon(Icons.Default.MenuBook, null, tint = Purple, modifier = Modifier.padding(12.dp).size(23.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(subject, fontWeight = FontWeight.SemiBold, color = Ink)
                        Text("$count soru • 20 soruluk deneme", color = Color.Gray, fontSize = 12.sp)
                    }
                    Text("›", color = Purple, fontSize = 28.sp)
                }
            }
        }
        item {
            Text("Bilgi: Bu sürüm başlangıç/demo soru havuzu içerir. Resmî çıkmış sorular, MEB kitapçıkları ve cevap anahtarları doğrulanarak ayrıca içe aktarılmalıdır.",
                color = Color.Gray, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
fun SubjectScreen(subject: String, count: Int, onBack: () -> Unit, onStart: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Geri") }
        Spacer(Modifier.height(18.dp))
        Text(subject, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Ders çalışma alanı", color = Color.Gray)
        Spacer(Modifier.height(24.dp))
        Surface(color = Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Soru havuzu", fontWeight = FontWeight.SemiBold)
                Text("$count soru", fontSize = 30.sp, color = Purple, fontWeight = FontWeight.Bold)
                Text("Deneme sınavı için en az 200 soru gereklidir.", color = Color.Gray, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Quiz, null, tint = Purple)
                    Spacer(Modifier.width(8.dp))
                    Text("20 rastgele soru • 100 puan üzerinden")
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onStart,
            enabled = count >= 200,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(15.dp)
        ) {
            Text(if (count >= 200) "20 Soruluk Denemeyi Başlat" else "Soru havuzu 200'e ulaşmalı")
        }
        if (count < 200) {
            Spacer(Modifier.height(10.dp))
            Text("Bu dersin soru sayısı henüz 200 değil. Deneme başlatma, soru sayısı 200'e ulaşana kadar kapalıdır.",
                color = Color(0xFF9B5B20), fontSize = 13.sp)
        }
    }
}

@Composable
fun QuizScreen(
    subject: String, exam: List<Question>, current: Int, answers: Map<Int, Int>,
    onAnswer: (Int) -> Unit, onPrevious: () -> Unit, onNext: () -> Unit, onExit: () -> Unit
) {
    val q = exam[current]
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onExit) { Icon(Icons.Default.ArrowBack, "Çık") }
            Column(Modifier.weight(1f)) {
                Text(subject, fontWeight = FontWeight.Bold)
                Text("Deneme sınavı", color = Color.Gray, fontSize = 12.sp)
            }
            Text("${current + 1}/${exam.size}", color = Purple, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(progress = { (current + 1f) / exam.size }, modifier = Modifier.fillMaxWidth(), color = Purple)
        Spacer(Modifier.height(22.dp))
        Text("SORU ${current + 1}", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Text(q.question, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 28.sp, color = Ink)
        Spacer(Modifier.height(18.dp))
        q.options.forEachIndexed { index, option ->
            val chosen = answers[current] == index
            Surface(
                color = if (chosen) Color(0xFFEDEBFA) else Color.White,
                shape = RoundedCornerShape(14.dp),
                border = if (chosen) androidx.compose.foundation.BorderStroke(1.dp, Purple) else null,
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onAnswer(index) }
            ) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${'A' + index}", color = Purple, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Text(option, color = Ink, lineHeight = 21.sp)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onPrevious, enabled = current > 0, modifier = Modifier.weight(1f)) { Text("Önceki") }
            Button(onClick = onNext, modifier = Modifier.weight(1f)) {
                Text(if (current == exam.lastIndex) "Sınavı Bitir" else "Sonraki")
            }
        }
    }
}

@Composable
fun ResultScreen(exam: List<Question>, answers: Map<Int, Int>, onHome: () -> Unit, onRetry: () -> Unit) {
    val correct = exam.indices.count { answers[it] == exam[it].answerIndex }
    val wrong = answers.size - correct
    val blank = exam.size - answers.size
    val score = correct * 5
    var showReview by remember { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Deneme sonucu", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
            Surface(color = Color.White, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, null, tint = Purple, modifier = Modifier.size(42.dp))
                    Text("$score / 100", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Purple)
                    Text("Başarı puanın", color = Color.Gray)
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Stat("Doğru", correct, Color(0xFF27865B))
                        Stat("Yanlış", wrong, Color(0xFFC34E55))
                        Stat("Boş", blank, Color.Gray)
                    }
                }
            }
        }
        item {
            OutlinedButton(onClick = { showReview = !showReview }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showReview) "Cevapları gizle" else "Cevap anahtarını ve açıklamaları gör")
            }
        }
        if (showReview) {
            items(exam.indices.toList()) { i ->
                val q = exam[i]
                Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Soru ${i + 1}. ${q.question}", fontWeight = FontWeight.SemiBold)
                        Text("Senin cevabın: ${answers[i]?.let { q.options[it] } ?: "Boş"}",
                            color = if (answers[i] == q.answerIndex) Color(0xFF27865B) else Color(0xFFC34E55), fontSize = 13.sp)
                        Text("Doğru cevap: ${q.options[q.answerIndex]}", color = Color(0xFF27865B), fontWeight = FontWeight.SemiBold)
                        Text(q.explanation, color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Yeni 20 Soruluk Deneme") }
            OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) { Text("Ana sayfaya dön") }
        }
    }
}

@Composable
fun Stat(label: String, value: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, color = Color.Gray, fontSize = 12.sp)
    }
}
