package org.example;

public record Type(String name) {
    @Override
    public String toString() {
        return name.toString();
    }
}
