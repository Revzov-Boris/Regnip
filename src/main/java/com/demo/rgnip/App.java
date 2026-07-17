package com.demo.rgnip;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.control.Label;

import java.nio.file.Files;

public class App extends Application {

    // ===== 1. ИГРОВЫЕ ОБЪЕКТЫ =====
    private Rectangle leftPaddle;   // Левая ракетка
    private Rectangle rightPaddle;  // Правая ракетка
    private Ball ball;

    // ===== 2. ФЛАГИ КЛАВИШ =====
    private boolean wPressed = false;
    private boolean sPressed = false;
    private boolean upPressed = false;
    private boolean downPressed = false;

    // ===== 3. СКОРОСТИ =====
    private final double PADDLE_SPEED = 3.5;
    private double startBallSpeedX = 1.8;
    private double startBallSpeedY = 2.1;

    // ===== 4. РАЗМЕРЫ ИГРОВОЙ ЗОНЫ =====
    private final int WIDTH = 1000;
    private final int HEIGHT = 700;
    private final int PANEL = 50; // размер панели для счёта сверху

    private Line line = new Line(0, PANEL, WIDTH, PANEL);

    private Text leftCountGol = new Text(40,35, "0");
    private Text rightCountGol = new Text(WIDTH - 40, 35, "0");


    @Override
    public void start(Stage primaryStage) {
        // ===== СОЗДАЕМ КОНТЕЙНЕР (Pane) =====
        Pane root = new Pane();

        // ===== СОЗДАЕМ РАКЕТКИ =====
        leftPaddle = new Rectangle(20, 100, Color.WHITE);
        leftPaddle.setX(30);
        leftPaddle.setY(HEIGHT / 2 - 50);

        rightPaddle = new Rectangle(20, 100, Color.WHITE);
        rightPaddle.setX(WIDTH - 50);
        rightPaddle.setY(HEIGHT / 2 - 50);

        // ===== СОЗДАЕМ МЯЧ =====
        Circle circle = new Circle(10, Color.WHITE);
        circle.setCenterX(WIDTH / 2);
        circle.setCenterY(HEIGHT / 2);
        ball = new Ball(circle, startBallSpeedX, startBallSpeedY);



        leftCountGol.setFill(Color.WHITE);
        leftCountGol.setTabSize(35);
        leftCountGol.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        rightCountGol.setFill(Color.WHITE);
        rightCountGol.setTabSize(35);
        rightCountGol.setFont(Font.font("Arial", FontWeight.BOLD, 30));

        // ===== ДОБАВЛЯЕМ ОБЪЕКТЫ В КОНТЕЙНЕР =====
        root.getChildren().addAll(leftPaddle, rightPaddle, ball.getCircle(), line, leftCountGol, rightCountGol);

        // ===== СОЗДАЕМ СЦЕНУ =====
        Scene scene = new Scene(root, WIDTH, HEIGHT+PANEL, Color.color(0.1, 0.01, 0.23));

        // ===== ОБРАБОТКА КЛАВИШ (НАЖАТИЕ) =====
        scene.setOnKeyPressed(event -> {
            KeyCode key = event.getCode();
            switch (key) {
                case KeyCode.W -> wPressed = true;
                case KeyCode.S -> sPressed = true;
                case KeyCode.UP -> upPressed = true;
                case KeyCode.DOWN -> downPressed = true;
            }
        });

        // ===== ОБРАБОТКА КЛАВИШ (ОТПУСКАНИЕ) =====
        scene.setOnKeyReleased(event -> {
            KeyCode key = event.getCode();
            if (key == KeyCode.W) wPressed = false;
            if (key == KeyCode.S) sPressed = false;
            if (key == KeyCode.UP) upPressed = false;
            if (key == KeyCode.DOWN) downPressed = false;
        });

        // ===== ИГРОВОЙ ЦИКЛ (60 FPS) =====
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                update();  // Обновляем состояние игры
            }
        };
        gameLoop.start();

        // ===== ПОКАЗЫВАЕМ ОКНО =====
        primaryStage.setTitle("Pong Game");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);  // Фиксированный размер
        primaryStage.show();
    }

    // ===== МЕТОД ОБНОВЛЕНИЯ (ВЫЗЫВАЕТСЯ 60 РАЗ В СЕКУНДУ) =====
    private void update() {
        // ----- 1. ДВИЖЕНИЕ РАКЕТОК -----
        // Левая ракетка (W/S)
        if (wPressed && leftPaddle.getY() > PANEL) {
            leftPaddle.setY(leftPaddle.getY() - PADDLE_SPEED);
        }
        if (sPressed && leftPaddle.getY() < HEIGHT + PANEL - leftPaddle.getHeight()) {
            leftPaddle.setY(leftPaddle.getY() + PADDLE_SPEED);
        }

        // Правая ракетка (Стрелки)
        if (upPressed && rightPaddle.getY() > PANEL) {
            rightPaddle.setY(rightPaddle.getY() - PADDLE_SPEED);
        }
        if (downPressed && rightPaddle.getY() < HEIGHT + PANEL - rightPaddle.getHeight()) {
            rightPaddle.setY(rightPaddle.getY() + PADDLE_SPEED);
        }

        // ----- 2. ДВИЖЕНИЕ МЯЧА -----
        ball.changeCoordinates(ball.getXVel(), ball.getYVel());

        // ----- 3. ОТСКОК ОТ ВЕРХНЕЙ/НИЖНЕЙ СТЕНЫ -----
        if (ball.getCircle().getCenterY() - ball.getCircle().getRadius() <= PANEL ||
                ball.getCircle().getCenterY() + ball.getCircle().getRadius() >= HEIGHT + PANEL) {
            ball.setYVel(-ball.getYVel());  // Меняем направление по Y
        }

        // ----- 4. ОТСКОК ОТ РАКЕТОК -----
        // Левая ракетка
        if (ball.getCircle().getCenterX() - ball.getCircle().getRadius() <= leftPaddle.getX() + leftPaddle.getWidth() &&
                ball.getCircle().getCenterX() + ball.getCircle().getRadius() >= leftPaddle.getX() &&
                ball.getCircle().getCenterY() >= leftPaddle.getY() &&
                ball.getCircle().getCenterY() <= leftPaddle.getY() + leftPaddle.getHeight()) {
            ball.setXVel(-ball.getXVel());  // Меняем направление по X
            ball.getCircle().setCenterX(leftPaddle.getX() + leftPaddle.getWidth() + ball.getCircle().getRadius());
        }

        // Правая ракетка
        if (ball.getCircle().getCenterX() + ball.getCircle().getRadius() >= rightPaddle.getX() &&
                ball.getCircle().getCenterX() - ball.getCircle().getRadius() <= rightPaddle.getX() + rightPaddle.getWidth() &&
                ball.getCircle().getCenterY() >= rightPaddle.getY() &&
                ball.getCircle().getCenterY() <= rightPaddle.getY() + rightPaddle.getHeight()) {
            ball.setXVel(-ball.getXVel());  // Меняем направление по X
            ball.getCircle().setCenterX(rightPaddle.getX() - ball.getCircle().getRadius());
        }

        // ----- 5. ГОЛ (ВЫХОД ЗА ЛЕВУЮ/ПРАВУЮ ГРАНИЦУ) -----
        if (ball.getCircle().getCenterX() - ball.getCircle().getRadius() < 0) {
            // Правый игрок забил
            rightCountGol.setText(String.valueOf(Long.parseLong(rightCountGol.getText()) + 1));
            resetBall();
        }
        if (ball.getCircle().getCenterX() + ball.getCircle().getRadius() > WIDTH) {
            // Левый игрок забил
            leftCountGol.setText(String.valueOf(Long.parseLong(leftCountGol.getText()) + 1));

            resetBall();
        }
    }

    // ===== СБРОС МЯЧА В ЦЕНТР =====
    private void resetBall() {
        ball.getCircle().setCenterX(WIDTH / 2);
        ball.getCircle().setCenterY(HEIGHT / 2);
        startBallSpeedX = -startBallSpeedX;  // Меняем направление
        // Немного рандомизируем начальный угол
        startBallSpeedY = (Math.random() - 0.5) * 4;
        if (startBallSpeedY == 0) startBallSpeedY += 0.1;
        ball.setVelocities(-ball.getXVel(), startBallSpeedY);
    }

    public static void main(String[] args) {
        launch(args);
    }
}