package com.example.intrinsicsissue

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.example.intrinsicsissue.ui.theme.IntrinsicsIssueTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IntrinsicsIssueTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { contentPadding ->
                    Column(
                        modifier = Modifier
                            .padding(contentPadding)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Parent()
                        Text("Type here a long string until it you endless loop into an ANR. This happens on anything Compose 1.9.0, so BOM 2025.08.xx and up. It works as expected in prior versions.")
                    }
                }
            }
        }
    }
}

@Composable
fun Parent() {
    var text by remember { mutableStateOf("Start") }
    Layout(content =  {
        AdaptiveLayout {
            BorderedText(
                text = text
            )
            BorderedText(
                text = text
            )
            BorderedText(
                text = text
            )
            BorderedText(
                text = text
            )
        }
        Text(text)
        TextField(
            value = text,
            onValueChange = { text = it },
        )
    }) { measurables, constraints ->
        val adaptiveUnboundedWidth = measurables[0].maxIntrinsicWidth(Constraints.Infinity)
        if (adaptiveUnboundedWidth < constraints.maxWidth) {
            val adaptiveLayout = measurables[0].measure(constraints)
            val textFieldPlaceable = measurables[2].measure(constraints)
            layout(
                width = constraints.maxWidth,
                height = adaptiveLayout.height + textFieldPlaceable.height
            ) {
                var yPosition = 0
                adaptiveLayout.place(x = 0, y = yPosition)
                yPosition += adaptiveLayout.height
                textFieldPlaceable.place(x = 0, y = yPosition)
            }
        } else {
            val onlyTextPlaceable = measurables[1].measure(constraints)
            val textFieldPlaceable = measurables[2].measure(constraints)
            layout(
                width = constraints.maxWidth,
                height = onlyTextPlaceable.height + textFieldPlaceable.height
            ) {
                var yPosition = 0
                onlyTextPlaceable.place(x = 0, y = yPosition)
                yPosition += onlyTextPlaceable.height
                textFieldPlaceable.place(x = 0, y = yPosition)
            }
        }

    }
}


@Composable
fun AdaptiveLayout(content: @Composable () -> Unit) {
    Layout(
        content = content
    ) { measurables, constraints ->
        val intrinsicWidths = measurables.map { measurable ->
            measurable.maxIntrinsicWidth(Constraints.Infinity)
        }
        val totalIntrinsicWidth = intrinsicWidths.sum()
        val maxIntrinsicWidth = intrinsicWidths.max().coerceAtMost(constraints.maxWidth)
        if (totalIntrinsicWidth > constraints.maxWidth) {
            val placeables = measurables.map { measurable ->
                measurable.measure(Constraints.fixedWidth(maxIntrinsicWidth))
            }
            layout(width = maxIntrinsicWidth, height = placeables.sumOf { it.height }) {
                var yPosition = 0
                placeables.forEach { placeable ->
                    placeable.place(x = 0, y = yPosition)
                    yPosition += placeable.height
                }
            }
        } else {
            val placeables = measurables.map {
                measurable -> measurable.measure(Constraints(maxWidth = Constraints.Infinity))
            }
            layout(
                width = totalIntrinsicWidth,
                height = placeables.maxOf() { it.height }
            ) {
                var xPosition = 0
                placeables.forEach { placeable ->
                    placeable.place(x = xPosition, y = 0)
                    xPosition += placeable.width
                }
            }
        }
    }
}


@Composable
fun BorderedText(text: String) {
    Text(
        text = text,
        modifier = Modifier.border(2.dp, color = Color.Red)
    )
}