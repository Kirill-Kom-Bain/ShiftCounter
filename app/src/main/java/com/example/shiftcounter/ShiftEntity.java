package com.example.shiftcounter;

import androidx.room.Entity;
import androidx.room.PrimaryKey;


@Entity(tableName = "shifts")
public class ShiftEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private int shiftNumber;
    private String shiftType;
    private int year;
    private int month;
    private int day;
    private int startTimeInMin;
    private int endTimeInMin;
    private int lunchDuration;
    private int morningShiftEndTime;
    private int eveningShiftStartTime;
    private int dailyRes;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getShiftType() {
        return shiftType;
    }

    public void setShiftType(String shiftType) {
        this.shiftType = shiftType;
    }

    public int getShiftNumber() {
        return shiftNumber;
    }

    public void setShiftNumber(int shiftNumber) {
        this.shiftNumber = shiftNumber;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public int getStartTimeInMin() {
        return startTimeInMin;
    }

    public void setStartTimeInMin(int startTimeInMin) {
        this.startTimeInMin = startTimeInMin;
    }

    public int getEndTimeInMin() {
        return endTimeInMin;
    }

    public void setEndTimeInMin(int endTimeInMin) {
        this.endTimeInMin = endTimeInMin;
    }

    public int getLunchDuration() {
        return lunchDuration;
    }

    public void setLunchDuration(int lunchDuration) {
        this.lunchDuration = lunchDuration;
    }

    public int getMorningShiftEndTime() {
        return morningShiftEndTime;
    }

    public void setMorningShiftEndTime(int morningShiftEndTime) {
        this.morningShiftEndTime = morningShiftEndTime;
    }

    public int getEveningShiftStartTime() {
        return eveningShiftStartTime;
    }

    public void setEveningShiftStartTime(int eveningShiftStartTime) {
        this.eveningShiftStartTime = eveningShiftStartTime;
    }

    public int getDailyRes() {
        return dailyRes;
    }

    public void setDailyRes(int dailyRes) {
        this.dailyRes = dailyRes;
    }

    public ShiftEntity(long id, String shiftType, int shiftNumber, int year, int month,
                       int day, int startTimeInMin, int endTimeInMin, int lunchDuration,
                       int morningShiftEndTime, int eveningShiftStartTime, int dailyRes) {
        this.id = id;
        this.shiftType = shiftType;
        this.shiftNumber = shiftNumber;
        this.year = year;
        this.day = day;
        this.month = month;
        this.startTimeInMin = startTimeInMin;
        this.endTimeInMin = endTimeInMin;
        this.lunchDuration = lunchDuration;
        this.morningShiftEndTime = morningShiftEndTime;
        this.eveningShiftStartTime = eveningShiftStartTime;
        this.dailyRes = dailyRes;
    }

    public ShiftEntity() {
    }
}
