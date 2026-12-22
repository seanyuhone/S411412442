
package tw.edu.pu.csim.s411412442.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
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

    Row(
        modifier = modifier.fillMaxSize()
    ) {

        // 左側動物圖片區域
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {

            Text(
                text = "動物塗鴉(沈禺宏)"
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Image(
                painter = painterResource(
                    id = R.drawable.sheep
                ),
                contentDescription = "sheep",
                modifier = Modifier.size(150.dp)
            )
        }

        // 右側 Canvas 繪圖區域
        Canvas(
            modifier = Modifier
                .weight(3f)
                .fillMaxHeight()
                .padding(8.dp)
        ) {

            // 繪製藍色矩形外框
            drawRect(
                color = Color.Blue,
                style = Stroke(
                    width = 3.dp.toPx()
                )
            )

        }
    }
}
