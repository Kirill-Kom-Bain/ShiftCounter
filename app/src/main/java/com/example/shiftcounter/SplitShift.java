package com.example.shiftcounter;

import java.time.LocalDate;

public class SplitShift extends Shift{
    int MorningShiftEndTime, EveningShiftStartTime;

    public int getMorningShiftEndTime() {
        return MorningShiftEndTime;
    }

    public void setMorningShiftEndTime(int morningShiftEndTime) {
        MorningShiftEndTime = morningShiftEndTime;
    }

    public int getEveningShiftStartTime() {
        return EveningShiftStartTime;
    }

    public void setEveningShiftStartTime(int eveningShiftStartTime) {
        EveningShiftStartTime = eveningShiftStartTime;
    }

    public SplitShift(int shiftInThisMonthNumber, int startTimeInMin, int endTimeInMin, int dailyRes, int morningShiftEndTime, int eveningShiftStartTime, LocalDate date) {
        super(shiftInThisMonthNumber, startTimeInMin, endTimeInMin, dailyRes,ShiftType.Split,date);
        MorningShiftEndTime = morningShiftEndTime;
        EveningShiftStartTime = eveningShiftStartTime;
    }

    @Override
    public int countDailyResultInMin(){
        int res = ((MorningShiftEndTime-startTimeInMin)+(endTimeInMin-EveningShiftStartTime));
        setDailyRes(res);
        return dailyRes;
    }


    @Override
    public String toString() {
        return "Разрывная смена №" + getShiftInThisMonthNumber() +
                " [" + type + "]" +
                " | Утро: " + formatTime(getStartTimeInMin()) + "–" + formatTime(MorningShiftEndTime) +
                " | Вечер: " + formatTime(EveningShiftStartTime) + "–" + formatTime(getEndTimeInMin()) +
                " | Итого: " + (countDailyResultInMin() / 60) + " ч. " + (countDailyResultInMin() % 60) + " мин.";
    }

}
