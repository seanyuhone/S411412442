
package tw.edu.pu.csim.s411412442.myapplication

import android.os.Bundle
import android.os.SystemClock

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.Canvas

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager

import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.recognition.Ink

import tw.edu.pu.csim.s411412442.myapplication.ui.theme.S411412442Theme

// 儲存每個塗鴉點的座標與時間
data class DrawPoint(
    val x: Float,
    val y: Float,
    val time: Long
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            S411412442Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    ExamScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {

    // 記錄選取的動物
    var selectedAnimal by remember {
        mutableStateOf("幸福魚")
    }

    // 儲存所有畫線路徑
    val paths = remember {
        mutableStateListOf<Path>()
    }

    // 儲存所有筆畫座標
    val completedStrokes = remember {
        mutableStateListOf<List<DrawPoint>>()
    }

    // 目前正在繪製的路徑
    var currentPath by remember {
        mutableStateOf<Path?>(null)
    }

    // 目前正在繪製的座標
    var currentPoints by remember {
        mutableStateOf<MutableList<DrawPoint>?>(null)
    }

    // 即時重繪觸發器
    var redrawTrigger by remember {
        mutableIntStateOf(0)
    }

    // 顯示提示文字
    var showHint by remember {
        mutableStateOf(true)
    }

    // 辨識結果
    var recognitionMessage by remember {
        mutableStateOf("")
    }

    // 辨識中狀態
    var isRecognizing by remember {
        mutableStateOf(false)
    }

    // ML Kit AutoDraw 辨識功能
    fun recognizeDrawing() {

        if (completedStrokes.isEmpty()) {
            recognitionMessage = "請先在畫布上塗鴉！"
            return
        }

        if (isRecognizing) {
            return
        }

        // 固定按下辨識時的題目
        val targetAnimal = selectedAnimal

        isRecognizing = true
        recognitionMessage = "正在準備辨識模型..."

        try {

            // 指定 AutoDraw 模型
            val modelIdentifier =
                DigitalInkRecognitionModelIdentifier.fromLanguageTag(
                    "zxx-Zsym-x-autodraw"
                )

            if (modelIdentifier == null) {
                recognitionMessage = "找不到 AutoDraw 模型"
                isRecognizing = false
                return
            }

            val model = DigitalInkRecognitionModel.builder(
                modelIdentifier
            ).build()

            val remoteModelManager = RemoteModelManager.getInstance()

            // 將畫筆資料轉換成 ML Kit Ink
            val inkBuilder = Ink.builder()

            completedStrokes.forEach { strokePoints ->

                val strokeBuilder = Ink.Stroke.builder()

                strokePoints.forEach { point ->

                    strokeBuilder.addPoint(
                        Ink.Point.create(
                            point.x,
                            point.y,
                            point.time
                        )
                    )
                }

                inkBuilder.addStroke(strokeBuilder.build())
            }

            val ink = inkBuilder.build()

            // 開始辨識
            fun startRecognition() {

                val recognizer = DigitalInkRecognition.getClient(
                    DigitalInkRecognizerOptions.builder(model).build()
                )

                recognitionMessage = "正在辨識塗鴉..."

                recognizer.recognize(ink)
                    .addOnSuccessListener { result ->

                        if (result.candidates.isNotEmpty()) {

                            // 取得前三個辨識結果
                            val candidates = result.candidates
                                .take(3)
                                .map { it.text }

                            // 轉成小寫方便比對
                            val recognizedWords = candidates.map {
                                it.trim().lowercase()
                            }

                            // 根據選擇的動物設定正確答案
                            val correctAnswers = when (targetAnimal) {

                                "幸福魚" -> listOf("fish")

                                "喜樂羊" -> listOf("sheep")

                                "平安鴿" -> listOf("dove", "bird")

                                else -> emptyList()
                            }

                            // 比對辨識結果
                            val isCorrect = recognizedWords.any { word ->
                                correctAnswers.any { answer ->
                                    word == answer
                                }
                            }

                            // 顯示辨識結果及答題結果
                            recognitionMessage =
                                "辨識結果：\n" +
                                        candidates.joinToString("\n") {
                                            "• $it"
                                        } +
                                        "\n\n" +
                                        if (isCorrect) {
                                            "答對了"
                                        } else {
                                            "與題目不符"
                                        }

                        } else {

                            recognitionMessage =
                                "無法辨識，請重新塗鴉！"
                        }

                        isRecognizing = false
                        recognizer.close()
                    }
                    .addOnFailureListener { error ->

                        recognitionMessage =
                            "辨識失敗：${error.localizedMessage}"

                        isRecognizing = false
                        recognizer.close()
                    }
            }

            // 檢查模型是否已下載
            remoteModelManager.isModelDownloaded(model)
                .addOnSuccessListener { downloaded ->

                    if (downloaded) {

                        startRecognition()

                    } else {

                        recognitionMessage = "正在下載辨識模型..."

                        remoteModelManager.download(
                            model,
                            DownloadConditions.Builder().build()
                        )
                            .addOnSuccessListener {

                                recognitionMessage = "模型下載完成"
                                startRecognition()
                            }
                            .addOnFailureListener { error ->

                                recognitionMessage =
                                    "模型下載失敗：${error.localizedMessage}"

                                isRecognizing = false
                            }
                    }
                }
                .addOnFailureListener { error ->

                    recognitionMessage =
                        "模型檢查失敗：${error.localizedMessage}"

                    isRecognizing = false
                }

        } catch (error: Exception) {

            recognitionMessage =
                "辨識初始化失敗：${error.localizedMessage}"

            isRecognizing = false
        }
    }

    Row(
        modifier = modifier.fillMaxSize()
    ) {

        // 左側動物選單
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(8.dp)
        ) {

            Text(
                text = "動物塗鴉(沈禺宏)",
                fontSize = 18.sp
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "請畫出 $selectedAnimal",
                fontSize = 20.sp,
                color = Color.Black
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // 滾動式動物圖片選單
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {

                AnimalItem(
                    name = "幸福魚",
                    image = R.drawable.fish,
                    selected = selectedAnimal == "幸福魚",
                    onClick = {
                        selectedAnimal = "幸福魚"
                        recognitionMessage = ""
                    }
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                AnimalItem(
                    name = "喜樂羊",
                    image = R.drawable.sheep,
                    selected = selectedAnimal == "喜樂羊",
                    onClick = {
                        selectedAnimal = "喜樂羊"
                        recognitionMessage = ""
                    }
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                AnimalItem(
                    name = "平安鴿",
                    image = R.drawable.dove,
                    selected = selectedAnimal == "平安鴿",
                    onClick = {
                        selectedAnimal = "平安鴿"
                        recognitionMessage = ""
                    }
                )
            }
        }

        // 右側畫布區域
        Column(
            modifier = Modifier
                .weight(3f)
                .fillMaxHeight()
                .padding(8.dp)
        ) {

            // 辨識、清除按鈕及結果文字
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // 辨識按鈕
                Button(
                    onClick = {
                        showHint = false
                        recognizeDrawing()
                    },
                    enabled = !isRecognizing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF65518F)
                    )
                ) {
                    Text("辨識")
                }

                // 清除按鈕
                Button(
                    onClick = {

                        paths.clear()
                        completedStrokes.clear()

                        currentPath = null
                        currentPoints = null

                        redrawTrigger++

                        showHint = true
                        recognitionMessage = ""
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF65518F)
                    )
                ) {
                    Text("清除")
                }

                // 顯示辨識結果或提示文字
                Text(
                    text = if (recognitionMessage.isNotEmpty()) {
                        recognitionMessage
                    } else if (showHint) {
                        "請在畫布塗鴉，並按「辨識」"
                    } else {
                        ""
                    },
                    fontSize = 12.sp,
                    color = if (recognitionMessage.contains("答對了")) {
                        Color(0xFF2E7D32)
                    } else {
                        Color.Black
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            // 自由塗鴉 Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .pointerInput(Unit) {

                        detectDragGestures(

                            // 手指按下開始繪圖
                            onDragStart = { offset ->

                                val newPath = Path().apply {
                                    moveTo(
                                        offset.x,
                                        offset.y
                                    )
                                }

                                currentPath = newPath
                                paths.add(newPath)

                                currentPoints = mutableListOf(
                                    DrawPoint(
                                        offset.x,
                                        offset.y,
                                        SystemClock.uptimeMillis()
                                    )
                                )

                                showHint = false
                                recognitionMessage = ""

                                redrawTrigger++
                            },

                            // 手指移動即時繪圖
                            onDrag = { change, _ ->

                                val position = change.position

                                currentPath?.lineTo(
                                    position.x,
                                    position.y
                                )

                                currentPoints?.add(
                                    DrawPoint(
                                        position.x,
                                        position.y,
                                        SystemClock.uptimeMillis()
                                    )
                                )

                                redrawTrigger++

                                change.consume()
                            },

                            onDragEnd = {

                                currentPoints?.let {
                                    completedStrokes.add(it.toList())
                                }

                                currentPath = null
                                currentPoints = null

                                redrawTrigger++
                            },

                            onDragCancel = {

                                currentPoints?.let {
                                    completedStrokes.add(it.toList())
                                }

                                currentPath = null
                                currentPoints = null

                                redrawTrigger++
                            }
                        )
                    }
            ) {

                // 即時重繪觸發器
                redrawTrigger

                // 白色畫布背景
                drawRect(
                    color = Color.White
                )

                // 繪製所有筆跡
                paths.forEach { path ->

                    drawPath(
                        path = path,
                        color = Color.Black,
                        style = Stroke(
                            width = 4.dp.toPx()
                        )
                    )
                }

                // 藍色畫布外框
                drawRect(
                    color = Color.Blue,
                    style = Stroke(
                        width = 3.dp.toPx()
                    )
                )
            }
        }
    }
}

// 動物圖片選取元件
@Composable
fun AnimalItem(
    name: String,
    image: Int,
    selected: Boolean,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (selected)
                    Color(0xFFE3F2FD)
                else
                    Color.White
            )
            .clickable {
                onClick()
            }
            .padding(8.dp)
    ) {

        Image(
            painter = painterResource(
                id = image
            ),
            contentDescription = name,
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        )
    }
}
