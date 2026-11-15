package com.example.shiftcounter;

import java.time.*;

public abstract class Shift {
    protected int shiftInThisMonthNumber;
    protected int startTimeInMin;
    protected int endTimeInMin;
    protected int dailyRes;
    protected ShiftType type;
    protected LocalDate date;
    public abstract int countDailyResultInMin();

    public ShiftType getType() {
        return type;
    }

    public void setType(ShiftType type) {
        this.type = type;
    }

    public int getShiftInThisMonthNumber() {
        return shiftInThisMonthNumber;
    }

    public void setShiftInThisMonthNumber(int shiftInThisMonthNumber) {
        this.shiftInThisMonthNumber = shiftInThisMonthNumber;
    }

    public int getEndTimeInMin() {
        return endTimeInMin;
    }

    public void setEndTimeInMin(int endTimeInMin) {
        this.endTimeInMin = endTimeInMin;
    }

    public int getDailyRes() {
        return dailyRes;
    }

    public void setDailyRes(int dailyRes) {
        this.dailyRes = dailyRes;
    }

    public int getStartTimeInMin() {
        return startTimeInMin;
    }

    public void setStartTimeInMin(int startTimeInMin) {
        this.startTimeInMin = startTimeInMin;
    }

    public Shift(){
        this.shiftInThisMonthNumber =  0;
        this.startTimeInMin = 0;
        this.endTimeInMin = 0;
        this.dailyRes = 0;
        this.type = null;
        this.date = null;
    }
    public Shift(int shiftInThisMonthNumber, int startTimeInMin, int endTimeInMin, int dailyRes, ShiftType type, LocalDate date) {
        this.shiftInThisMonthNumber = shiftInThisMonthNumber;
        this.startTimeInMin = startTimeInMin;
        this.endTimeInMin = endTimeInMin;
        this.dailyRes = dailyRes;
        this.type = type;
        this.date = date;
    }
    protected String formatTime(int totalMinutes) {
        int hours = totalMinutes / 60;
        int mins = totalMinutes % 60;
        return String.format("%02d:%02d", hours, mins);
    }
}