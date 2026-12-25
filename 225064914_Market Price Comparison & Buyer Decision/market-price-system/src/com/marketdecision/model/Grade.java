package com.marketdecision.model;

public enum Grade {
    GRADE_A("Grade A"),
    GRADE_B("Grade B"),
    GRADE_C("Grade C");

    private final String label;

    Grade(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}