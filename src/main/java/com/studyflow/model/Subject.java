
package com.studyflow.model;

public class Subject {

    private int id;
    private String name;
    private String color;

    // Constructor for creating a new subject
    public Subject(String name, String color) {
        this.name = name;
        this.color = color;
    }

    // Constructor for loading an existing subject
    public Subject(int id, String name, String color) {
        this.id = id;
        this.name = name;
        this.color = color;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}
