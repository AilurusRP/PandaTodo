# 未提交代码审查

- 审查范围：未提交差异中的 `HomeScreen.kt`、三个任务条目 Composable，以及 `.opencode/agents/reviewer.md`；为判断行为，另阅读了 `app/build.gradle.kts`、`AndroidManifest.xml`、主代码目录结构、HomeViewModel、任务仓库、日报 ViewModel/仓库及列表组件。
- 日期：2026-12-08
- 未覆盖：未运行应用或测试；未审查上述范围之外的业务实现、发布产物和完整测试套件。编译期问题按要求不纳入本次审查。
- 结论：发现一项数据一致性风险；没有从已读代码中确认更高严重度的问题。

## 必须修复的问题

### 中：完成状态和完成日期不再原子更新

- 文件：`app/src/main/java/io/github/ailurusrp/panda_todo/features/home/ui/homelist/BasicTaskItem.kt:47`、`BasicTaskItem.kt:51`；同样的两次调用也位于 `RecurringTaskItem.kt:93`、`RecurringTaskItem.kt:97` 和 `TaskWithDeadlineItem.kt:72`、`TaskWithDeadlineItem.kt:76`。异步启动位置见 `app/src/main/java/io/github/ailurusrp/panda_todo/features/home/ui/HomeViewModel.kt:111` 和 `HomeViewModel.kt:129`；每个字段分别执行 Realm 写事务的位置见 `app/src/main/java/io/github/ailurusrp/panda_todo/features/home/data/repository/TaskRepository.kt:78` 和 `TaskRepository.kt:87`。
- 问题描述：一次勾选分别启动完成状态和完成日期两个 `viewModelScope.launch`，仓库又分别执行两个 Realm 写事务。旧实现是在一个 `writeBlocking` 事务里同时设置 `completed` 与 `completionDate`。若其中一个写入失败、协程被取消，或两次快速状态变化对应的写入交错，Realm 中可能出现 `completed == true` 但 `completionDate == null`，或 `completed == false` 但日期仍有值的记录。
- 影响：依赖完成日期的日报、完成记录或周期任务逻辑可能读取互相矛盾的字段；重启后问题仍会保留在数据库中。
- 修改建议：给仓库增加一个按 ID 在同一个 `realm.write` 中同时更新 `completed` 和 `completionDate` 的方法，并让 ViewModel 暴露一个合并操作。取消勾选时同时写入 `false` 和 `null`，勾选时同时写入 `true` 和当天日期。

修改前：

```kotlin
viewModel.updateBasicTaskCompletionState(id, newTaskCheckedState)
viewModel.updateBasicTaskCompletionDate(id, completionDate)
```

修改后（示意，建议三个任务类型都采用同一事务原则）：

```kotlin
suspend fun updateBasicTaskCompletion(id: RealmUUID, completed: Boolean, date: Long?) {
    realm.write {
        query<BasicTaskRealm>("id == $0", id).first().find()?.apply {
            this.completed = completed
            completionDate = date
        }
    }
}
```

## 可选的改进

- 本次改动把 Realm 写入从 UI 层移到了 ViewModel，但完成状态与日期仍由 UI 分两次编排；合并成一个 ViewModel 命令并由仓库原子持久化，可同时降低重复代码并集中维护不变量。
- `TaskCheckedStateError` 的处理应结合交互约束判断：如果条目状态不可能在回调间保持可见，抛错可作为该不变量被违反时的显式诊断；不应仅因为回调重复就建议静默忽略。需注意，未捕获的 `Error` 会终止应用进程，因此应确认该崩溃式诊断符合预期。
- 变更中的 `.opencode/agents/reviewer.md` 只调整审查代理权限/说明，不涉及应用运行时行为。
