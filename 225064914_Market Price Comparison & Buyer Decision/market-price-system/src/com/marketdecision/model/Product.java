package com.marketdecision.model;

import java.util.Objects;

public class Product {
    private final String id;
    private final String name;
    private final String category;
    private final Grade grade;

    public Product(String id, String name, String category, Grade grade) {
        this.id = requireNonBlank(id, "Product ID");
        this.name = requireNonBlank(name, "Product name");
        this.category = requireNonBlank(category, "Category");
        this.grade = Objects.requireNonNull(grade, "Grade must not be null");
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public Grade getGrade() { return grade; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}