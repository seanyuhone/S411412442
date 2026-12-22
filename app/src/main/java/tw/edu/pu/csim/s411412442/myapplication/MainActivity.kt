
package tw.edu.pu.csim.s411412442.myapplication

import android.os.Bundle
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

import tw.edu.pu.csim.s411412442.myapplication.ui.theme.S411412442Theme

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

    // 目前正在繪製的路徑
    var currentPath by remember {
        mutableStateOf<Path?>(null)
    }

    // 即時重繪觸發器
    var redrawTrigger by remember {
        mutableIntStateOf(0)
    }

    // 清除後顯示提示文字
    var showHint by remember {
        mutableStateOf(false)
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

            // 辨識、清除按鈕及提示文字
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // 辨識按鈕
                Button(
                    onClick = {
                        showHint = false
                    },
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
                        currentPath = null
                        redrawTrigger++

                        // 清除後顯示提示
                        showHint = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF65518F)
                    )
                ) {
                    Text("清除")
                }

                // 清除後顯示提示文字
                if (showHint) {
                    Text(
                        text = "請在畫布塗鴉，並按「辨識」",
                        fontSize = 12.sp,
                        color = Color.Black
                    )
                }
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

                                // 開始畫圖後隱藏提示
                                showHint = false
                                redrawTrigger++
                            },

                            // 手指移動即時繪圖
                            onDrag = { change, _ ->

                                val position = change.position

                                currentPath?.lineTo(
                                    position.x,
                                    position.y
                                )

                                redrawTrigger++

                                change.consume()
                            },

                            onDragEnd = {
                                currentPath = null
                                redrawTrigger++
                            },

                            onDragCancel = {
                                currentPath = null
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
