package com.example.myapplication;

public class WorkoutRecord {

    private int id;
    private String exercise;
    private String category;
    private int duration;
    private String date;
    private String notes;

    public WorkoutRecord(int id, String exercise, String category, int duration, String date, String notes) {
        this.id = id;
        this.exercise = exercise;
        this.category = category;
        this.duration = duration;
        this.date = date;
        this.notes = notes;
    }

    public WorkoutRecord(String exercise, String category, int duration, String date, String notes) {
        this(-1, exercise, category, duration, date, notes);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getExercise() {
        return exercise;
    }

    public void setExercise(String exercise) {
        this.exercise = exercise;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
