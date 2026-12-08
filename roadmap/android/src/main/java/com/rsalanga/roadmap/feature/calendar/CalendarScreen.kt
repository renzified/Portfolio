package com.rsalanga.roadmap.feature.calendar

import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.rsalanga.roadmap.R
import com.rsalanga.roadmap.core.designsystem.theme.RoadmapShapeTokens
import com.rsalanga.roadmap.feature.calendar.components.CalendarTopAppBar

/** MVVM-L2: stateless. Previews and UI tests call it with plain values. */
@Composable
fun CalendarScreen(
    title: String,
    yearAndWeek: String,
    onLearnASkillClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = { CalendarTopAppBar(title = title, yearAndWeek = yearAndWeek) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onLearnASkillClick,
                shape = RoadmapShapeTokens.Fab
            ) {
                Icon(painter = painterResource(R.drawable.ic_sparkles), contentDescription = null)
                Text(text = stringResource(R.string.learn_a_skill))
            }
        }
    ) { _ ->
    }
}
