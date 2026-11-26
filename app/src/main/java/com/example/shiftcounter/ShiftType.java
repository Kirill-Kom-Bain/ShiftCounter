package com.example.shiftcounter;

public enum ShiftType {
    FIRST("Первая смена"),
    SECOND("Вторая смена"),
    DAY("День"),
    NIGHT("Ночь"),
    Split("Разрыв"),
    DAY_OFF("Выходной");

    private final String shiftName;

    ShiftType(String shiftName) {
        this.shiftName = shiftName;
    }

    public String getShiftName() {
        return this.shiftName;
    }
}