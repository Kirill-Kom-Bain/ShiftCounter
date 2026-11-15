package com.example.shiftcounter;

import java.time.LocalDate;

public class ShiftWithLunch extends Shift {
    protected int LunchDurationInMin;

    public int getLunchDurationInMin() {
        return LunchDurationInMin;
    }

    public void setLunchDurationInMin(int lunchDurationInMin) {
        LunchDurationInMin = lunchDurationInMin;
    }

    public ShiftWithLunch(int shiftInThisMonthNumber, int startTimeInMin, int endTimeInMin, int dailyRes, int lunchDurationInMin, ShiftType type, LocalDate date) {
        super(shiftInThisMonthNumber, startTimeInMin, endTimeInMin, dailyRes, type,date);
        LunchDurationInMin = lunchDurationInMin;
    }

    @Override
    public int countDailyResultInMin(){
       int res =  (this.endTimeInMin - this.startTimeInMin - this.LunchDurationInMin);
       setDailyRes(res);
       return dailyRes;
    }

    @Override
    public String toString() {
        return "Смена №" + getShiftInThisMonthNumber() +
                " [" + type + "]" +
                " | Время: " + formatTime(getStartTimeInMin()) + " - " + formatTime(getEndTimeInMin()) +
                " (Обед: " + LunchDurationInMin + " мин.)" +
                " | Итого: " + (countDailyResultInMin() / 60) + " ч. " + (countDailyResultInMin() % 60) + " мин.";
    }
}
