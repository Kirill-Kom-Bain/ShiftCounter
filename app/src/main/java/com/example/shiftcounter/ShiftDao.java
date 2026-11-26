package com.example.shiftcounter;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ShiftDao {

    // Вставка новой смены. Если вдруг конфликт по ID, заменяем запись.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertShift(ShiftEntity shift);

    // Запрос для автонумерации: ищем максимальный номер смены за конкретный год и месяц
    @Query("SELECT MAX(shiftNumber) FROM shifts WHERE year = :year AND month = :month")
    Integer getMaxShiftNumberForMonth(int year, int month);

    // Получение всех смен (например, для отображения списка или истории)
    @Query("SELECT * FROM shifts ORDER BY year DESC, month DESC, day DESC, id DESC")
    List<ShiftEntity> getAllShifts();

    @Delete
    void deleteShift(ShiftEntity shift);

    @Query(
            "SELECT * FROM shifts " +
                    "WHERE year = :year AND month = :month " +
                    "ORDER BY day ASC, id ASC"
    )
    List<ShiftEntity> getShiftsForMonthAsc(int year, int month);

    @Update
    void updateShift(ShiftEntity shift);
}