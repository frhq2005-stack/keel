package com.keel.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.background
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keel.KeelApp
import com.keel.data.DatabaseProvider
import com.keel.data.EventRepository
import com.keel.design.theme.KeelColors
import com.keel.domain.HabitEvent
import com.keel.domain.HabitId
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/** Today at a glance: the due habits, each one tappable to tick or untick. */
class KeelWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val habits = withContext(Dispatchers.IO) {
            val state = EventRepository(DatabaseProvider.get(context).eventDao()).state.first()
            widgetHabits(state, LocalDate.now())
        }
        provideContent { Content(habits) }
    }

    @androidx.compose.runtime.Composable
    private fun Content(habits: List<WidgetHabit>) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .background(day = KeelColors.LightBg, night = KeelColors.DarkBg)
                .padding(12.dp),
            verticalAlignment = Alignment.Vertical.Top,
            horizontalAlignment = Alignment.Horizontal.Start,
        ) {
            Text(
                text = "Keel",
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = ink(),
                ),
            )
            if (habits.isEmpty()) {
                Text(
                    text = "Nothing due today.",
                    style = TextStyle(fontSize = 14.sp, color = muted()),
                    modifier = GlanceModifier.padding(top = 6.dp),
                )
            } else {
                habits.forEach { habit ->
                    CheckBox(
                        checked = habit.done,
                        text = habit.name,
                        onCheckedChange = actionRunCallback<ToggleHabitAction>(
                            actionParametersOf(HabitKey to habit.id),
                        ),
                        style = TextStyle(fontSize = 14.sp, color = ink()),
                        modifier = GlanceModifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }

    private fun ink() = ColorProvider(day = KeelColors.LightInk, night = KeelColors.DarkInk)

    private fun muted() = ColorProvider(day = KeelColors.LightMuted, night = KeelColors.DarkMuted)
}

val HabitKey = ActionParameters.Key<String>("habit_id")

/** Ticks or unticks one habit from the widget, writing the same event log as the app. */
class ToggleHabitAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[HabitKey] ?: return
        val container = (context.applicationContext as KeelApp).container
        val today = LocalDate.now()
        val habitId = HabitId(id)
        val done = container.events.state.first().isDone(habitId, today)
        val event = if (done) {
            HabitEvent.Unticked(habitId, today)
        } else {
            HabitEvent.Ticked(habitId, today)
        }
        container.events.append(event, container.meta.next())
        KeelWidget().updateAll(context)
    }
}

class KeelWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KeelWidget()
}
