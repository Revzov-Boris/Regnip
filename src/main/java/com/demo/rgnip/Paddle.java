package com.demo.rgnip;

import javafx.scene.shape.Rectangle;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class Paddle {
    private Rectangle rectangle;
    private double xVel;
    private double yVel;

    public void setX(double x) {
        rectangle.setX(x);
    }

    public void setY(double y) {
        rectangle.setY(y);
    }

    public double getX() {
        return rectangle.getX();
    }

    public double getY() {
        return rectangle.getY();
    }

    public double newRightX() {
        return getX() + xVel + rectangle.getWidth();
    }

    public double newLeftX() {
        return getX() + xVel;
    }

    public double newTopY() {
        return getY() + yVel;
    }

    public double newDownY() {
        return getY() + yVel + rectangle.getHeight();
    }

    public void changeVelocities(double x, double y) {

        xVel += x;
        yVel += y;
    }

    public void setVelocities(double x, double y) {
        xVel = x;
        yVel = y;
    }

    public void justMove() {
        rectangle.setX(rectangle.getX() + xVel);
        rectangle.setY(rectangle.getY() + yVel);
    }
}
