package io.github.ailurusrp.panda_todo.features.home.ui.homelist

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.ailurusrp.panda_todo.common.utils.DateUtils
import io.github.ailurusrp.panda_todo.features.dailyreport.ui.DailyReportViewModel
import io.github.ailurusrp.panda_todo.features.dailyreport.ui.DailyReportViewModelFactory
import io.github.ailurusrp.panda_todo.features.home.data.model.RecurringTask
import io.github.ailurusrp.panda_todo.features.home.domain.ResetInterval
import io.github.ailurusrp.panda_todo.features.home.ui.HomeViewModel
import io.github.ailurusrp.panda_todo.features.home.ui.HomeViewModelFactory
import io.realm.kotlin.types.RealmUUID

@Composable
fun RecurringTaskItem(
    taskData: RecurringTask,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory())
) {
    val taskChecked = remember { mutableStateOf(taskData.completed) }

    val nextRecurrenceDate = DateUtils.format(taskData.nextRecurrenceDate)

    val dailyReportViewModel: DailyReportViewModel =
        viewModel(factory = DailyReportViewModelFactory())

    HomeListItem(
        taskData = taskData,

        additionalContent = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
            ) {
                Spacer(modifier = Modifier.width(50.dp))

                Text(
                    "Reset Interval: ${ResetInterval.valueOf(taskData.resetInterval).text}",
                    modifier = Modifier
                        .height(24.dp),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = .5f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
            ) {
                Spacer(modifier = Modifier.width(50.dp))

                Text(
                    "Next Recurrence Date: $nextRecurrenceDate",
                    modifier = Modifier
                        .height(24.dp),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = .5f)
                )
            }
        },

        taskChecked = taskChecked,

        onCheckedChange = { newTaskCheckedState ->
            if (taskChecked.value && !newTaskCheckedState) {
                dailyReportViewModel.deleteCompletedTaskFromDailyReport(
                    DateUtils.format(
                        DateUtils.getTodayDate()
                    ), taskData.name
                )
            } else if (!taskChecked.value && newTaskCheckedState) {
                dailyReportViewModel.addNewCompletedTaskToDailyReportOrAddDailyReport(
                    DateUtils.format(
                        DateUtils.getTodayDate()
                    ), taskData.name
                )
            } else {
                throw Error("TaskCheckedStateError")
            }

            viewModel.updateRecurringTaskCompletion(
                RealmUUID.from(taskData.id),
                newTaskCheckedState,
                if (newTaskCheckedState) DateUtils.getTodayDate() else null
            )
            taskChecked.value = newTaskCheckedState
        },

        onDeleteTask = viewModel::deleteRecurringTask
    )
}