package com.example.shiftcounter;

import java.time.LocalDate;

public class ShiftMapper {
    public static Shift toDomain(ShiftEntity entity) {
        if (entity == null) return null;

        ShiftType type = ShiftType.valueOf(entity.getShiftType());

        LocalDate date = LocalDate.of(
                entity.getYear(),
                entity.getMonth(),
                entity.getDay()
        );

        if (type == ShiftType.FIRST || type == ShiftType.SECOND || type == ShiftType.DAY || type == ShiftType.NIGHT || type == ShiftType.DAY_OFF) {
            return new ShiftWithLunch(
                    entity.getShiftNumber(),
                    entity.getStartTimeInMin(),
                    entity.getEndTimeInMin(),
                    entity.getDailyRes(),
                    entity.getLunchDuration(),
                    type,
                    date
            );
        }
        if (type == ShiftType.Split) {
            return new SplitShift(
                    entity.getShiftNumber(),
                    entity.getStartTimeInMin(),
                    entity.getEndTimeInMin(),
                    entity.getDailyRes(),
                    entity.getMorningShiftEndTime(),
                    entity.getEveningShiftStartTime(),
                    date
            );
        }

        return null;
    }

    public static ShiftEntity toEntity(Shift shift, LocalDate date, int shiftNumber) {
        if (shift == null || date == null) return null;

        ShiftEntity entity = new ShiftEntity();
        entity.setShiftNumber(shiftNumber);

        // 1. Превращаем Enum в String для базы данных
        entity.setShiftType(shift.getType().name());

        // 2. Автоматически достаем год, месяц и день из LocalDate
        entity.setYear(date.getYear());
        entity.setMonth(date.getMonthValue()); // возвращает int от 1 до 12
        entity.setDay(date.getDayOfMonth());   // день месяца

        // 3. Перекладываем общие поля времени из базовой модели Shift
        entity.setStartTimeInMin(shift.getStartTimeInMin());
        entity.setEndTimeInMin(shift.getEndTimeInMin());
        entity.setDailyRes(shift.getDailyRes());

        // 4. Проверяем специфичные поля для наследников через instanceof
        if (shift instanceof ShiftWithLunch) {
            ShiftWithLunch lunchShift = (ShiftWithLunch) shift;
            entity.setLunchDuration(lunchShift.getLunchDurationInMin());
        } else if (shift instanceof SplitShift) {
            SplitShift splitShift = (SplitShift) shift;
            entity.setMorningShiftEndTime(splitShift.getMorningShiftEndTime());
            entity.setEveningShiftStartTime(splitShift.getEveningShiftStartTime());
        }

        return entity;
    }
}