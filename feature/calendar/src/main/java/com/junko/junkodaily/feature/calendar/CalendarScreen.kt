package com.junko.junkodaily.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.junko.junkodaily.core.designsystem.Container
import com.junko.junkodaily.core.designsystem.theme.AppTheme

@Composable
fun CalendarScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Container)
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        CalendarScreen()
    }
}
