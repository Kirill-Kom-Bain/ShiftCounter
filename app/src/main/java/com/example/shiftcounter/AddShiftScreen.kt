package com.example.shiftcounter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun formatDigitsToTime(digits: String): String {
    val clean = digits.filter { it.isDigit() }.take(4)
    return when (clean.length) {
        0, 1, 2 -> clean
        3 -> "${clean[0]}:${clean.substring(1)}"
        4 -> "${clean.substring(0, 2)}:${clean.substring(2)}"
        else -> clean
    }
}

fun parseDigitsToMinutes(digits: String): Int? {
    val clean = digits.filter { it.isDigit() }
    if (clean.isEmpty() || clean.length > 4) return null

    val (hours, minutes) = when (clean.length) {
        1, 2 -> clean.toInt() to 0
        3 -> clean.substring(0, 1).toInt() to clean.substring(1).toInt()
        4 -> clean.substring(0, 2).toInt() to clean.substring(2).toInt()
        else -> return null
    }

    if (hours !in 0..23 || minutes !in 0..59) return null
    return hours * 60 + minutes
}

private fun parseFlexibleDate(raw: String): LocalDate? {
    val cleaned = raw.trim()
    val patterns = listOf("dd.MM.yyyy", "d.M.yyyy", "dd.M.yyyy", "d.MM.yyyy")
    for (pattern in patterns) {
        val formatter = DateTimeFormatter.ofPattern(pattern)
        val parsed = runCatching { LocalDate.parse(cleaned, formatter) }.getOrNull()
        if (parsed != null) return parsed
    }
    return null
}

fun formatMinutesToTime(totalMinutes: Int): String {
    val normalized = ((totalMinutes % 1440) + 1440) % 1440
    val h = normalized / 60
    val m = normalized % 60
    return "%02d:%02d".format(h, m)
}

fun formatDuration(totalMinutes: Int): String {
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return if (m == 0) "${h} ч" else "${h} ч ${m} мин"
}

@Composable
private fun TimeDigitsField(
    digits: String,
    onDigitsChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val formatted = formatDigitsToTime(digits)
    var fieldValue by remember(digits) {
        mutableStateOf(
            TextFieldValue(
                text = formatted,
                selection = TextRange(formatted.length)
            )
        )
    }

    OutlinedTextField(
        value = fieldValue,
        onValueChange = { incoming ->
            val newDigits = incoming.text.filter { it.isDigit() }.take(4)
            val nextFormatted = formatDigitsToTime(newDigits)
            fieldValue = TextFieldValue(
                text = nextFormatted,
                selection = TextRange(nextFormatted.length)
            )
            if (newDigits != digits) {
                onDigitsChange(newDigits)
            }
        },
        label = { Text(label) },
        placeholder = { Text("08:00") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddShiftScreen(
    modifier: Modifier = Modifier,
    onShiftSaved: () -> Unit = {}
) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getDatabase(context).shiftDao() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }

    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var dateText by remember { mutableStateOf(LocalDate.now().format(dateFormatter)) }
    var selectedType by remember { mutableStateOf(ShiftType.FIRST) }

    var startDigits by remember { mutableStateOf("0800") }
    var endDigits by remember { mutableStateOf("1600") }
    var lunchMinText by remember { mutableStateOf("60") }

    var morningStartDigits by remember { mutableStateOf("0800") }
    var morningEndDigits by remember { mutableStateOf("1200") }
    var eveningStartDigits by remember { mutableStateOf("1500") }
    var eveningEndDigits by remember { mutableStateOf("1900") }

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var saveCount by remember { mutableIntStateOf(0) }

    val nextShiftNumber = remember(selectedDate, saveCount) {
        val maxNum = dao.getMaxShiftNumberForMonth(
            selectedDate.year,
            selectedDate.monthValue
        )
        (maxNum ?: 0) + 1
    }

    val isSplit = selectedType == ShiftType.Split
    val isDayOff = selectedType == ShiftType.DAY_OFF

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Новая смена (№$nextShiftNumber за месяц)",
            style = MaterialTheme.typography.titleLarge
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ShiftType.entries.forEach { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = {
                        selectedType = type
                        statusMessage = null
                    },
                    label = { Text(type.shiftName) }
                )
            }
        }

        OutlinedTextField(
            value = dateText,
            onValueChange = { raw ->
                dateText = raw
                statusMessage = null
                parseFlexibleDate(raw)?.let { parsed ->
                    selectedDate = parsed
                }
            },
            label = { Text("Дата (дд.мм.гггг)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        when {
            isDayOff -> {
                Text(
                    text = "Выходной день — рабочее время и обед не учитываются.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            isSplit -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimeDigitsField(
                        digits = morningStartDigits,
                        onDigitsChange = {
                            morningStartDigits = it
                            statusMessage = null
                        },
                        label = "Начало утра",
                        modifier = Modifier.weight(1f)
                    )
                    TimeDigitsField(
                        digits = morningEndDigits,
                        onDigitsChange = {
                            morningEndDigits = it
                            statusMessage = null
                        },
                        label = "Конец утра",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimeDigitsField(
                        digits = eveningStartDigits,
                        onDigitsChange = {
                            eveningStartDigits = it
                            statusMessage = null
                        },
                        label = "Начало вечера",
                        modifier = Modifier.weight(1f)
                    )
                    TimeDigitsField(
                        digits = eveningEndDigits,
                        onDigitsChange = {
                            eveningEndDigits = it
                            statusMessage = null
                        },
                        label = "Конец вечера",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimeDigitsField(
                        digits = startDigits,
                        onDigitsChange = {
                            startDigits = it
                            statusMessage = null
                        },
                        label = "Начало",
                        modifier = Modifier.weight(1f)
                    )
                    TimeDigitsField(
                        digits = endDigits,
                        onDigitsChange = {
                            endDigits = it
                            statusMessage = null
                        },
                        label = "Конец",
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = lunchMinText,
                    onValueChange = { lunchMinText = it },
                    label = { Text("Обед (мин)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                val parsedDate = parseFlexibleDate(dateText)

                if (parsedDate == null) {
                    statusMessage = "Некорректная дата. Используйте формат дд.мм.гггг"
                    return@Button
                }

                val freshMax = dao.getMaxShiftNumberForMonth(
                    parsedDate.year,
                    parsedDate.monthValue
                )
                val shiftNumberToSave = (freshMax ?: 0) + 1

                val domainShift: Shift? = when {
                    isDayOff -> {
                        ShiftWithLunch(
                            shiftNumberToSave,
                            0,
                            0,
                            0,
                            0,
                            ShiftType.DAY_OFF,
                            parsedDate
                        )
                    }
                    isSplit -> {
                        val mStart = parseDigitsToMinutes(morningStartDigits)
                        val mEnd = parseDigitsToMinutes(morningEndDigits)
                        val eStart = parseDigitsToMinutes(eveningStartDigits)
                        val eEnd = parseDigitsToMinutes(eveningEndDigits)

                        if (mStart == null || mEnd == null || eStart == null || eEnd == null) {
                            statusMessage = "Введите корректное время (часы 00–23, минуты 00–59)"
                            return@Button
                        }

                        val morningDuration = if (mEnd >= mStart) mEnd - mStart else (1440 - mStart) + mEnd
                        val eveningDuration = if (eEnd >= eStart) eEnd - eStart else (1440 - eStart) + eEnd
                        val computedRes = morningDuration + eveningDuration

                        SplitShift(
                            shiftNumberToSave,
                            mStart,
                            eEnd,
                            computedRes,
                            mEnd,
                            eStart,
                            parsedDate
                        )
                    }
                    else -> {
                        val startMin = parseDigitsToMinutes(startDigits)
                        val endMin = parseDigitsToMinutes(endDigits)
                        val lunchMin = lunchMinText.trim().toIntOrNull()

                        if (startMin == null || endMin == null) {
                            statusMessage = "Введите корректное время начала и конца"
                            return@Button
                        }
                        if (lunchMin == null || lunchMin < 0) {
                            statusMessage = "Введите корректную длительность обеда в минутах"
                            return@Button
                        }

                        val rawDuration = if (endMin >= startMin) endMin - startMin else (1440 - startMin) + endMin
                        val computedRes = (rawDuration - lunchMin).coerceAtLeast(0)

                        ShiftWithLunch(
                            shiftNumberToSave,
                            startMin,
                            endMin,
                            computedRes,
                            lunchMin,
                            selectedType,
                            parsedDate
                        )
                    }
                }

                val entity = ShiftMapper.toEntity(domainShift, parsedDate, shiftNumberToSave)
                if (entity != null) {
                    dao.insertShift(entity)
                    selectedDate = parsedDate
                    saveCount++
                    statusMessage = "Сохранено: ${selectedType.shiftName} №$shiftNumberToSave за ${parsedDate.format(dateFormatter)}"
                    onShiftSaved()
                } else {
                    statusMessage = "Не удалось собрать сущность для сохранения"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Сохранить смену")
        }

        statusMessage?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}