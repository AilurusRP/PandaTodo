package io.github.ailurusrp.panda_todo.features.home.ui.homelist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.ailurusrp.panda_todo.common.utils.DateUtils
import io.github.ailurusrp.panda_todo.features.dailyreport.ui.DailyReportViewModel
import io.github.ailurusrp.panda_todo.features.dailyreport.ui.DailyReportViewModelFactory
import io.github.ailurusrp.panda_todo.features.home.data.model.BasicTask
import io.github.ailurusrp.panda_todo.features.home.ui.HomeViewModel
import io.github.ailurusrp.panda_todo.features.home.ui.HomeViewModelFactory
import io.realm.kotlin.types.RealmUUID

@Composable
fun BasicTaskItem(
    taskData: BasicTask,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory())
) {

    val taskChecked = remember { mutableStateOf(taskData.completed) }

    val dailyReportViewModel: DailyReportViewModel =
        viewModel(factory = DailyReportViewModelFactory())

    HomeListItem(
        taskData,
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

            viewModel.updateBasicTaskCompletion(
                RealmUUID.from(taskData.id),
                newTaskCheckedState,
                if (newTaskCheckedState) DateUtils.getTodayDate() else null
            )
            taskChecked.value = newTaskCheckedState
        },

        onDeleteTask = viewModel::deleteBasicTask
    )
}