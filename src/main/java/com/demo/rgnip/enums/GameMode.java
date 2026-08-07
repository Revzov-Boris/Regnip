package com.demo.rgnip.enums;

public enum GameMode {
    NORMAL ("Обычный"),
    NINJA("Ниндзя"),
    GRAVITATION("Гравитация"),
    ACCURACY("Точность"),
    RUSKOLBUS("Расколбас");

    private String name;

    GameMode(String str) {
        name = str;
    }

    public String getRusName() {
        return name;
    }
}
