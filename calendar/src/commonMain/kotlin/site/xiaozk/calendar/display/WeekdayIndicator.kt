package site.xiaozk.calendar.display

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import site.xiaozk.calendar.resources.Res
import site.xiaozk.calendar.resources.weekday_friday
import site.xiaozk.calendar.resources.weekday_monday
import site.xiaozk.calendar.resources.weekday_saturday
import site.xiaozk.calendar.resources.weekday_sunday
import site.xiaozk.calendar.resources.weekday_thursday
import site.xiaozk.calendar.resources.weekday_tuesday
import site.xiaozk.calendar.resources.weekday_wednesday

/**
 * @author: xiaozhikang
 * @create: 2023/4/1
 */

private val WeekdayLabels: List<StringResource> = listOf(
    Res.string.weekday_sunday,
    Res.string.weekday_monday,
    Res.string.weekday_tuesday,
    Res.string.weekday_wednesday,
    Res.string.weekday_thursday,
    Res.string.weekday_friday,
    Res.string.weekday_saturday,
)

@Composable
fun WeekdayIndicator(
    firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
) {
    val firstIndex = firstDayOfWeek.isoDayNumber % 7
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(DefaultCalendarRowHeight)
    ) {
        (0..6).forEach { offset ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Text(
                    text = stringResource(WeekdayLabels[(firstIndex + offset) % 7]),
                    modifier = Modifier
                        .align(Alignment.Center)
                )
            }
        }
    }
}