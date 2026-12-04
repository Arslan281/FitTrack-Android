
package com.example.myapplication;

public class WorkoutItem {

    private String name;
    private String category;
    private String duration;
    private String description;

    public WorkoutItem(String name, String category,
                       String duration, String description) {
        this.name = name;
        this.category = category;
        this.duration = duration;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getDuration() {
        return duration;
    }

    public String getDescription() {
        return description;
    }

    public void setName(String name) {
        this.name = name;
    }
}
