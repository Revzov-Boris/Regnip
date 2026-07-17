package com.demo.rgnip;

import javafx.scene.shape.Circle;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Ball {
    private Circle circle;
    private double xVel;
    private double yVel;

    public void setCoordinates(double x, double y) {
        circle.setCenterX(x);
        circle.setCenterY(y);
    }

    public void changeCoordinates(double dx, double dy) {
        circle.setCenterX(circle.getCenterX() + dx);
        circle.setCenterY(circle.getCenterY() + dy);
    }

    public void setVelocities(double x, double y) {
        xVel = x;
        yVel = y;
    }
}
