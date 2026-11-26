package com.example.shiftcounter

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private fun Month.toRussianNominative(): String = when (this) {
    Month.JANUARY -> "Январь"
    Month.FEBRUARY -> "Февраль"
    Month.MARCH -> "Март"
    Month.APRIL -> "Апрель"
    Month.MAY -> "Май"
    Month.JUNE -> "Июнь"
    Month.JULY -> "Июль"
    Month.AUGUST -> "Август"
    Month.SEPTEMBER -> "Сентябрь"
    Month.OCTOBER -> "Октябрь"
    Month.NOVEMBER -> "Ноябрь"
    Month.DECEMBER -> "Декабрь"
}

private fun formatYearMonthTitle(ym: YearMonth): String {
    return "${ym.month.toRussianNominative()} ${ym.year}"
}

private data class MonthGroup(
    val indexInList: Int,
    val yearMonth: YearMonth,
    val shifts: List<Pair<ShiftEntity, Shift>>,
    val workShiftsCount: Int,
    val daysOffCount: Int,
    val totalMinutes: Int
)

private fun renumberMonthShifts(
    dao: ShiftDao,
    year: Int,
    month: Int
) {
    val monthShifts = dao.getShiftsForMonthAsc(year, month)
    monthShifts.forEachIndexed { idx, item ->
        val expectedNumber = idx + 1
        if (item.shiftNumber != expectedNumber) {
            item.shiftNumber = expectedNumber
            dao.updateShift(item)
        }
    }
}

@Composable
fun ShiftListScreen(
    refreshTrigger: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getDatabase(context).shiftDao() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }

    var localDeleteCounter by remember { mutableIntStateOf(0) }
    var shiftToDelete by remember { mutableStateOf<Pair<ShiftEntity, Shift>?>(null) }
    var periodToDelete by remember { mutableStateOf<MonthGroup?>(null) }
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var confirmBatchDelete by remember { mutableStateOf(false) }

    val monthGroups: List<MonthGroup> = remember(refreshTrigger, localDeleteCounter) {
        val allPairs = dao.getAllShifts().mapNotNull { entity ->
            val domain = ShiftMapper.toDomain(entity)
            if (domain != null) entity to domain else null
        }

        allPairs
            .groupBy { (_, domain) -> YearMonth.from(domain.date) }
            .toSortedMap()
            .entries
            .mapIndexed { idx, (ym, itemsInMonth) ->
                val sortedShifts = itemsInMonth.sortedWith(
                    compareBy<Pair<ShiftEntity, Shift>> { it.second.shiftInThisMonthNumber }
                        .thenBy { it.second.date }
                        .thenBy { it.first.id }
                )
                val workCount = sortedShifts.count { it.second.type != ShiftType.DAY_OFF }
                val offCount = sortedShifts.count { it.second.type == ShiftType.DAY_OFF }
                val totalMin = sortedShifts.sumOf { it.second.dailyRes }

                MonthGroup(
                    indexInList = idx + 1,
                    yearMonth = ym,
                    shifts = sortedShifts,
                    workShiftsCount = workCount,
                    daysOffCount = offCount,
                    totalMinutes = totalMin
                )
            }
    }

    var expandedMonths by remember(monthGroups.map { it.yearMonth }) {
        val defaultExpanded = monthGroups.lastOrNull()?.yearMonth?.let { setOf(it) } ?: emptySet()
        mutableStateOf(defaultExpanded)
    }

    // Диалог удаления целого периода
    periodToDelete?.let { group ->
        AlertDialog(
            onDismissRequest = { periodToDelete = null },
            title = { Text("Удалить период?") },
            text = {
                Text(
                    "Будут удалены все записи за ${formatYearMonthTitle(group.yearMonth)} (всего: ${group.shifts.size})."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val idsInPeriod = group.shifts.map { it.first.id }.toSet()
                        group.shifts.forEach { (entity, _) ->
                            dao.deleteShift(entity)
                        }
                        selectedIds = selectedIds - idsInPeriod
                        periodToDelete = null
                        localDeleteCounter++
                    }
                ) {
                    Text("Удалить период", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { periodToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    // Диалог удаления одной записи
    shiftToDelete?.let { (entity, domainShift) ->
        AlertDialog(
            onDismissRequest = { shiftToDelete = null },
            title = { Text("Удалить запись?") },
            text = {
                Text(
                    "Запись №${domainShift.shiftInThisMonthNumber} (${domainShift.type.shiftName}) за ${domainShift.date.format(dateFormatter)} будет удалена, а номера за этот месяц пересчитаются."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val targetYear = domainShift.date.year
                        val targetMonth = domainShift.date.monthValue

                        dao.deleteShift(entity)
                        renumberMonthShifts(dao, targetYear, targetMonth)
                        selectedIds = selectedIds - entity.id

                        shiftToDelete = null
                        localDeleteCounter++
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { shiftToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    // Диалог массового удаления выделенных записей
    if (confirmBatchDelete && selectedIds.isNotEmpty()) {
        val pairsToDelete = monthGroups
            .flatMap { it.shifts }
            .filter { (entity, _) -> entity.id in selectedIds }

        AlertDialog(
            onDismissRequest = { confirmBatchDelete = false },
            title = { Text("Удалить выбранные записи (${pairsToDelete.size})?") },
            text = {
                Text(
                    "Выбранные записи будут удалены, а номера оставшихся смен в затронутых месяцах пересчитаются."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val affectedMonths = mutableSetOf<YearMonth>()
                        pairsToDelete.forEach { (entity, domainShift) ->
                            affectedMonths += YearMonth.from(domainShift.date)
                            dao.deleteShift(entity)
                        }
                        affectedMonths.forEach { ym ->
                            renumberMonthShifts(dao, ym.year, ym.monthValue)
                        }

                        selectedIds = emptySet()
                        confirmBatchDelete = false
                        localDeleteCounter++
                    }
                ) {
                    Text("Удалить всё", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmBatchDelete = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    if (monthGroups.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Сохранённых смен пока нет",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Перейдите на вкладку «Новая смена», чтобы добавить первую запись.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            count = monthGroups.size,
            key = { idx -> monthGroups[idx].yearMonth.toString() }
        ) { idx ->
            val group = monthGroups[idx]
            val isExpanded = group.yearMonth in expandedMonths
            val groupIds: Set<Long> = remember(group.shifts) {
                group.shifts.map { it.first.id }.toSet()
            }
            val selectedInGroupCount = remember(selectedIds, groupIds) {
                selectedIds.count { it in groupIds }
            }

            MonthFolderSection(
                group = group,
                isExpanded = isExpanded,
                selectedIds = selectedIds,
                selectedInGroupCount = selectedInGroupCount,
                dateFormatter = dateFormatter,
                onToggleExpand = {
                    expandedMonths = if (isExpanded) {
                        expandedMonths - group.yearMonth
                    } else {
                        expandedMonths + group.yearMonth
                    }
                },
                onDeletePeriod = { periodToDelete = group },
                onToggleSelectItem = { id ->
                    selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
                },
                onToggleSelectAllInMonth = {
                    selectedIds = if (selectedInGroupCount == groupIds.size && groupIds.isNotEmpty()) {
                        selectedIds - groupIds
                    } else {
                        selectedIds + groupIds
                    }
                },
                onRequestBatchDelete = { confirmBatchDelete = true },
                onDeleteShift = { pair -> shiftToDelete = pair }
            )
        }
    }
}

@Composable
private fun MonthFolderSection(
    group: MonthGroup,
    isExpanded: Boolean,
    selectedIds: Set<Long>,
    selectedInGroupCount: Int,
    dateFormatter: DateTimeFormatter,
    onToggleExpand: () -> Unit,
    onDeletePeriod: () -> Unit,
    onToggleSelectItem: (Long) -> Unit,
    onToggleSelectAllInMonth: () -> Unit,
    onRequestBatchDelete: () -> Unit,
    onDeleteShift: (Pair<ShiftEntity, Shift>) -> Unit
) {
    val arrow = if (isExpanded) "▼" else "▶"
    val allSelected = group.shifts.isNotEmpty() && selectedInGroupCount == group.shifts.size

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, top = 8.dp, bottom = 14.dp, end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$arrow ${group.indexInList}-й период • ${formatYearMonthTitle(group.yearMonth)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDeletePeriod) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Удалить период",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Смен: ${group.workShiftsCount} • Выходных: ${group.daysOffCount}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "Отработано: ${formatDuration(group.totalMinutes)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (isExpanded && group.shifts.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onToggleSelectAllInMonth,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = if (allSelected) "Снять выделение" else "Выбрать все"
                            )
                        }

                        if (selectedInGroupCount > 0) {
                            Button(
                                onClick = onRequestBatchDelete,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Удалить ($selectedInGroupCount)")
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                group.shifts.forEach { pair ->
                    val entityId = pair.first.id
                    ShiftCard(
                        shift = pair.second,
                        isSelected = entityId in selectedIds,
                        dateFormatter = dateFormatter,
                        onToggleSelect = { onToggleSelectItem(entityId) },
                        onDeleteClick = { onDeleteShift(pair) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShiftCard(
    shift: Shift,
    isSelected: Boolean,
    dateFormatter: DateTimeFormatter,
    onToggleSelect: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isDayOff = shift.type == ShiftType.DAY_OFF

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggleSelect() }
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "№${shift.shiftInThisMonthNumber} • ${shift.type.shiftName}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Дата: ${shift.date.format(dateFormatter)}",
                    style = MaterialTheme.typography.bodyMedium
                )

                if (isDayOff) {
                    Text(
                        text = "Отработано: 0 ч (выходной)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                } else {
                    when (shift) {
                        is ShiftWithLunch -> {
                            Text(
                                text = "Время: ${formatMinutesToTime(shift.startTimeInMin)}–${formatMinutesToTime(shift.endTimeInMin)} (обед ${shift.lunchDurationInMin} мин)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        is SplitShift -> {
                            Text(
                                text = "Утро: ${formatMinutesToTime(shift.startTimeInMin)}–${formatMinutesToTime(shift.morningShiftEndTime)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Вечер: ${formatMinutesToTime(shift.eveningShiftStartTime)}–${formatMinutesToTime(shift.endTimeInMin)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Text(
                        text = "Отработано: ${formatDuration(shift.dailyRes)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Удалить смену",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}