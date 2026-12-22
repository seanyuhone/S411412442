
package tw.edu.pu.csim.s411412442.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

            // 標題
            Text(
                text = "動物塗鴉(沈禺宏)",
                fontSize = 18.sp
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // 顯示目前選取的動物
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

                // 幸福魚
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

                // 喜樂羊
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

                // 平安鴿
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


        // 右側 Canvas 畫布區域
        Canvas(
            modifier = Modifier
                .weight(3f)
                .fillMaxHeight()
                .padding(8.dp)
        ) {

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

            // 不顯示選取外框，只改變背景
            .background(
                color = if (selected)
                    Color(0xFFE3F2FD)
                else
                    Color.White
            )

            // 點擊圖片
            .clickable {
                onClick()
            }

            .padding(8.dp)
    ) {

        // 只顯示圖片，不顯示名稱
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
