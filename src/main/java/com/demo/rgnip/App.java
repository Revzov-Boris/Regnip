package com.demo.rgnip;

import com.demo.rgnip.enums.GameMode;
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
import javafx.scene.media.AudioClip;
import java.util.Random;
import static com.demo.rgnip.enums.GameMode.*;

public class App extends Application {
    public static Random random = new Random();

    // начинаем с нормального режима
    private GameMode gameMode = NORMAL;
    private GameMode nextGameMode = GameMode.values()[random.nextInt(1, values().length)];

    // общее время игры
    private double gameTime = 0;
    // время для игры в обычном режиме
    private double normaPeriod;
    // время игры в модифицированном
    private double modePeriod;
    // время, в которое нужно переключить режим
    private double timeToNextMode;

    private final double MIN_TIME_IN_NORMAL = 60.0;
    private final double MAX_TIME_IN_NORMAL = 90.0;
    private final double MIN_TIME_IN_MODE = 35.0;
    private final double MAX_TIME_IN_MODE = 45.0;

    private boolean rightIsRobot = true;
    // достиг ли робот своей цели
    private boolean isTargetHere = false;
    // определена координата, к которой нужно стремиться роботу
    private boolean isTargetCalculated = false;
    // координата по Y, к которой должен стремиться робот
    private double targetYForRobot;

    // ===== 1. ИГРОВЫЕ ОБЪЕКТЫ =====
    private int countForLog = 0;
    private Paddle leftPaddle;   // Левая ракетка
    private Paddle rightPaddle;  // Правая ракетка
    private Ball ball;

    // Линии разделения зон
    // отдёляет панель со счётом от игровой зоны
    private Line panelLine;
    //отделяют зоны, где можно двигаться ракеткам
    private Line leftZoneLine;
    private Line rightZoneLine;

    // ===== 2. ФЛАГИ КЛАВИШ =====
    private boolean wPressed = false;
    private boolean sPressed = false;
    private boolean aPressed = false;
    private boolean dPressed = false;

    private boolean upPressed = false;
    private boolean downPressed = false;
    private boolean leftPressed = false;
    private boolean rightPressed = false;

    // ===== 3. СКОРОСТИ =====
    private double PADDLE_SPEED_Y = 3.5;
    private double PADDLE_SPEED_X = 2.0;
    private double startBallSpeedX = 2.5;
    private double startBallSpeedY = 2.1;
    private double deltaBall = 0.1; // изменение скорости по Y при контакте с движущейся ракеткой

    private final double GRAVITATION_BOOST = 0.045;

    // ===== 4. РАЗМЕРЫ ИГРОВОЙ ЗОНЫ =====
    private final int WIDTH = 1200;
    private final int HEIGHT = 800;
    private final int PANEL = 50; // размер панели для счёта сверху
    // зона от бокового края, в которой ракетка может двигаться по оси X
    private final int MOVE_ZONE = 250;

    // Размеры ракеток
    private final int PADDLE_HEIGHT = 100;
    private final int PADDLE_WIDTH = 20;

    private Text leftCountGol = new Text(40,35, "0");
    private Text rightCountGol = new Text(WIDTH - 40, 35, "0");
    private Text speedOfBall = new Text(WIDTH/2, 25, speedString(calculateSpeed(startBallSpeedX, startBallSpeedY)));

    // Информация о смене режима
    private boolean showWarning = false;
    private boolean wasStartToShow = false;
    private Text changeModeWarning;

    AudioClip stenaShot;
    AudioClip backetShot;

    boolean wasTouch = false;

    Scene scene;

    @Override
    public void start(Stage primaryStage) {
        // ===== СОЗДАЕМ КОНТЕЙНЕР (Pane) =====
        Pane root = new Pane();

        // ===== СОЗДАЕМ РАКЕТКИ =====
        leftPaddle = new Paddle(new Rectangle(PADDLE_WIDTH, PADDLE_HEIGHT, Color.WHITE), 0, 0);
        leftPaddle.setX(30);
        leftPaddle.setY(HEIGHT / 2 - 50);

        rightPaddle = new Paddle(new Rectangle(PADDLE_WIDTH, PADDLE_HEIGHT, Color.WHITE), 0, 0);
        rightPaddle.setX(WIDTH - 50);
        rightPaddle.setY(HEIGHT / 2 - 50);

        // ===== СОЗДАЕМ МЯЧ =====
        Circle circle = new Circle(10, Color.WHITE);
        circle.setCenterX(WIDTH / 2);
        circle.setCenterY(HEIGHT / 2);
        ball = new Ball(circle, startBallSpeedX, startBallSpeedY);


        panelLine = new Line(0, PANEL, WIDTH, PANEL);
        leftZoneLine = new Line(MOVE_ZONE, PANEL, MOVE_ZONE, PANEL + HEIGHT);
        rightZoneLine = new Line(WIDTH - MOVE_ZONE, PANEL, WIDTH - MOVE_ZONE, PANEL + HEIGHT);

        // === СЧЁТ ===
        leftCountGol.setFill(Color.WHITE);
        leftCountGol.setTabSize(35);
        leftCountGol.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        rightCountGol.setFill(Color.WHITE);
        rightCountGol.setTabSize(35);
        rightCountGol.setFont(Font.font("Arial", FontWeight.BOLD, 30));

        //
        changeModeWarning = new Text("Смена режима");
        changeModeWarning.setFill(Color.YELLOW);
        changeModeWarning.setFont(Font.font("Arial", FontWeight.BOLD, 40));
        changeModeWarning.setX(WIDTH / 3);
        changeModeWarning.setY(HEIGHT / 2);
        changeModeWarning.setVisible(false);

        speedOfBall.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        speedOfBall.setFill(Color.YELLOW);

        normaPeriod = random.nextDouble(MIN_TIME_IN_NORMAL, MAX_TIME_IN_NORMAL);
        timeToNextMode = normaPeriod;

        // ===== ДОБАВЛЯЕМ ОБЪЕКТЫ В КОНТЕЙНЕР =====
        root.getChildren().addAll(leftPaddle.getRectangle(), rightPaddle.getRectangle(), ball.getCircle(),
                panelLine, leftZoneLine, rightZoneLine,
                leftCountGol, rightCountGol, speedOfBall, changeModeWarning);


        // ===== СОЗДАЕМ СЦЕНУ =====
        scene = new Scene(root, WIDTH, HEIGHT+PANEL, Color.color(0.1, 0.01, 0.23));

        // ===== ОБРАБОТКА КЛАВИШ (НАЖАТИЕ) =====
        scene.setOnKeyPressed(event -> {
            KeyCode key = event.getCode();
            switch (key) {
                case KeyCode.W       -> wPressed = true;
                case KeyCode.S       -> sPressed = true;
                case KeyCode.A       -> aPressed = true;
                case KeyCode.D       -> dPressed = true;
                case KeyCode.UP      -> upPressed = true;
                case KeyCode.DOWN    -> downPressed = true;
                case KeyCode.LEFT    -> leftPressed = true;
                case KeyCode.RIGHT   -> rightPressed = true;
            }
        });

        // ===== ОБРАБОТКА КЛАВИШ (ОТПУСКАНИЕ) =====
        scene.setOnKeyReleased(event -> {
            KeyCode key = event.getCode();
            switch (key) {
                case KeyCode.W      -> wPressed     = false;
                case KeyCode.S      -> sPressed     = false;
                case KeyCode.A      -> aPressed     = false;
                case KeyCode.D      -> dPressed     = false;
                case KeyCode.UP     -> upPressed    = false;
                case KeyCode.DOWN   -> downPressed  = false;
                case KeyCode.LEFT   -> leftPressed  = false;
                case KeyCode.RIGHT  -> rightPressed = false;
            }

        });

        stenaShot = new AudioClip(getClass().getResource("/audio/elektroshot.wav").toExternalForm());
        backetShot = new AudioClip(getClass().getResource("/audio/shortshot.wav").toExternalForm());

        resetBall();
        // ===== ИГРОВОЙ ЦИКЛ (60 FPS) =====
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                update();  // Обновляем состояние игры
            }
        };
        gameLoop.start();

        // ===== ПОКАЗЫВАЕМ ОКНО =====
        primaryStage.setTitle("Regnip Game");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);  // Фиксированный размер
        primaryStage.show();
    }

    // ===== МЕТОД ОБНОВЛЕНИЯ (ВЫЗЫВАЕТСЯ 60 РАЗ В СЕКУНДУ) =====
    private void update() {
        countForLog++;
        gameTime += 1.0 / 60;

        if (!wasStartToShow && (timeToNextMode - gameTime <= 3.0)) {
            wasStartToShow = true;
            showWarning = true;
            changeModeWarning.setText("РЕЖИМ\n" + nextGameMode.getRusName());
            changeModeWarning.setVisible(true);
        }

        if (gameTime >= timeToNextMode) {
            // отключаем надпись
            changeModeWarning.setVisible(false);
            showWarning = false;
            wasStartToShow = false;

            if (gameMode.equals(NORMAL)) {
                timeToNextMode += random.nextDouble(MIN_TIME_IN_MODE, MAX_TIME_IN_MODE);
                gameMode = nextGameMode;
                nextGameMode = NORMAL;
                if (gameMode == NINJA) {
                    rightPaddle.getRectangle().setFill(scene.getFill());
                    leftPaddle.getRectangle().setFill(scene.getFill());
                } else if (gameMode.equals(ACCURACY)) {
                    leftPaddle.getRectangle().setHeight(20);
                    rightPaddle.getRectangle().setHeight(20);
                    if (ball.getXVel() > 0) {
                        isTargetHere = false;
                        isTargetCalculated = false;
                    }
                }
            } else {
                if (gameMode == NINJA) {
                    rightPaddle.getRectangle().setFill(Color.WHITE);
                    leftPaddle.getRectangle().setFill(Color.WHITE);
                } else if (gameMode.equals(ACCURACY)) {
                    leftPaddle.getRectangle().setHeight(PADDLE_HEIGHT);
                    rightPaddle.getRectangle().setHeight(PADDLE_HEIGHT);
                } else if (gameMode.equals(RUSKOLBUS)) {
                    scene.setFill(Color.color(0.1, 0.01, 0.23));
                }
                gameMode = nextGameMode;
                nextGameMode = GameMode.values()[random.nextInt(1, values().length)];
                timeToNextMode += random.nextDouble(MIN_TIME_IN_NORMAL, MAX_TIME_IN_NORMAL);
            }
            System.out.println("НОВЫЙ РЕЖИМ: " + gameMode);
        }


        if (gameMode == GRAVITATION) {
            ball.setYVel(ball.getYVel() + GRAVITATION_BOOST);
            if (ball.getXVel() > 0) {
                isTargetHere = false;
                isTargetCalculated = false;
            }
        } else if (gameMode == RUSKOLBUS) {
            if (countForLog % 10 == 0) scene.setFill(Color.color(random.nextDouble(), random.nextDouble(), random.nextDouble()));
            leftPaddle.changeVelocities(0, Math.sin(gameTime * 5) * 1.8);
            rightPaddle.changeVelocities(0, Math.sin(gameTime * 5) * 1.8);
        }

        // ----- ДВИЖЕНИЕ РАКЕТОК -----
        // Левая ракетка (W/S)
        if (wPressed)
            leftPaddle.changeVelocities(0, -PADDLE_SPEED_Y);
        if (sPressed)
            leftPaddle.changeVelocities(0, PADDLE_SPEED_Y);
        if (aPressed)
            leftPaddle.changeVelocities(-PADDLE_SPEED_X, 0);
        if (dPressed)
            leftPaddle.changeVelocities(PADDLE_SPEED_X, 0);

        if (leftPaddle.newRightX() > MOVE_ZONE)
            leftPaddle.changeVelocities(-(leftPaddle.newRightX() - MOVE_ZONE), 0);
        else if (leftPaddle.newLeftX() < 0)
            leftPaddle.changeVelocities(-leftPaddle.newLeftX(), 0);

        if (leftPaddle.newTopY() < PANEL)
            leftPaddle.changeVelocities(0, (PANEL - leftPaddle.newTopY()));
        else if (leftPaddle.newDownY() > PANEL + HEIGHT)
            leftPaddle.changeVelocities(0, -(leftPaddle.newDownY() - (PANEL + HEIGHT)));
        leftPaddle.justMove();

        // Правая ракетка (Стрелки)
        if (upPressed)
            rightPaddle.changeVelocities(0, -PADDLE_SPEED_Y);
        if (downPressed)
            rightPaddle.changeVelocities(0, PADDLE_SPEED_Y);
        if (leftPressed)
            rightPaddle.changeVelocities(-PADDLE_SPEED_X, 0);
        if (rightPressed)
            rightPaddle.changeVelocities(PADDLE_SPEED_X, 0);

        if (rightPaddle.newLeftX() < WIDTH - MOVE_ZONE)
            rightPaddle.changeVelocities(((WIDTH - MOVE_ZONE) - rightPaddle.newLeftX()), 0);
        else if (rightPaddle.newRightX() > WIDTH)
            rightPaddle.changeVelocities(-(rightPaddle.newRightX() - WIDTH), 0);

        if (rightPaddle.newTopY() < PANEL)
            rightPaddle.changeVelocities(0, (PANEL - rightPaddle.newTopY()));
        else if (rightPaddle.newDownY() > PANEL + HEIGHT)
            rightPaddle.changeVelocities(0, -(rightPaddle.newDownY() - (PANEL + HEIGHT)));

        rightPaddle.justMove();

        // ----- ДВИЖЕНИЕ МЯЧА -----
        ball.changeCoordinates(ball.getXVel(), ball.getYVel());

        // ----- ОТСКОК ОТ ВЕРХНЕЙ/НИЖНЕЙ СТЕНЫ -----
        if (ball.getCircle().getCenterY() - ball.getCircle().getRadius() <= PANEL) {
            ball.getCircle().setCenterY(PANEL + ball.getCircle().getRadius());
            stenaShot.play();
            ball.setYVel(-ball.getYVel());  // Меняем направление по Y
            wasTouch = true;
        } else if (ball.getCircle().getCenterY() + ball.getCircle().getRadius() >= HEIGHT + PANEL) {
            ball.getCircle().setCenterY(PANEL + HEIGHT - ball.getCircle().getRadius());
            stenaShot.play();
            ball.setYVel(-ball.getYVel());  // Меняем направление по Y
            wasTouch = true;
        }

        // ----- 4. ОТСКОК ОТ РАКЕТОК -----
        double deltaSpeedX = 0.3;
        double newSpeedX;
        double newSpeedY;
        // Левая ракетка
        if (ball.getCircle().getCenterX() - ball.getCircle().getRadius() <= leftPaddle.getX() + leftPaddle.getRectangle().getWidth() &&
                ball.getCircle().getCenterX() + ball.getCircle().getRadius() >= leftPaddle.getX() &&
                ball.getCircle().getCenterY() >= leftPaddle.getRectangle().getY() &&
                ball.getCircle().getCenterY() <= leftPaddle.getRectangle().getY() + leftPaddle.getRectangle().getHeight()) {
            backetShot.play();
            newSpeedX = -ball.getXVel(); // Меняем направление по X
            newSpeedY = ball.getYVel();
            int deltaX = 0;
            if (leftPaddle.getXVel() > 0) {
                newSpeedX += deltaSpeedX;
                ball.getCircle().setFill(Color.ORANGE);
                deltaX = 4;
            } else if (leftPaddle.getXVel() < 0) {
                newSpeedX = 0.85 * newSpeedX;
                ball.getCircle().setFill(Color.BLUE);
                deltaX = 1;
            } else {
                ball.getCircle().setFill(Color.WHITE);
                newSpeedX = 0.98 * newSpeedX;
                deltaX = 2;
            }

            if (Math.abs(newSpeedX) < 0.01) {
                newSpeedX = 0.01 * (newSpeedX / Math.abs(newSpeedX));
            }

            if (wPressed) {
                newSpeedY -= deltaBall;
            } else if (sPressed) {
                newSpeedY += deltaBall;
            }

            ball.setVelocities(newSpeedX, newSpeedY);
            ball.getCircle().setCenterX(leftPaddle.getX() + leftPaddle.getRectangle().getWidth() + ball.getCircle().getRadius() + deltaX);
            isTargetHere = false;
            isTargetCalculated = false;
            wasTouch = true;
        }

        // Правая ракетка
        if (ball.getCircle().getCenterX() + ball.getCircle().getRadius() >= rightPaddle.getX() &&
                ball.getCircle().getCenterX() - ball.getCircle().getRadius() <= rightPaddle.getX() + rightPaddle.getRectangle().getWidth() &&
                ball.getCircle().getCenterY() >= rightPaddle.getRectangle().getY() &&
                ball.getCircle().getCenterY() <= rightPaddle.getRectangle().getY() + rightPaddle.getRectangle().getHeight()) {
            backetShot.play();
            newSpeedX = -ball.getXVel();
            newSpeedY = ball.getYVel();
            int deltaX = 0;
            if (rightPaddle.getXVel() < 0) {
                newSpeedX -= deltaSpeedX;
                ball.getCircle().setFill(Color.ORANGE);
                deltaX = 4;
            } else if (rightPaddle.getXVel() > 0) {
                newSpeedX = 0.85 * newSpeedX;
                ball.getCircle().setFill(Color.BLUE);
                deltaX = 1;
            } else {
                newSpeedX = 0.98 * newSpeedX;
                ball.getCircle().setFill(Color.WHITE);
                deltaX = 2;
            }
            if (Math.abs(newSpeedX) < 0.01) {
                newSpeedX = 0.01 * (newSpeedX / Math.abs(newSpeedX));
            }

            if (upPressed) {
                newSpeedY -= deltaBall;
            } else if (downPressed) {
                newSpeedY += deltaBall;
            }
            ball.setVelocities(newSpeedX, newSpeedY);  // Меняем направление по X
            ball.getCircle().setCenterX(rightPaddle.getX() - ball.getCircle().getRadius() - deltaX);
        }

        // сброс скоростей
        leftPaddle.setVelocities(0, 0);
        rightPaddle.setVelocities(0, 0);
        // ----- 5. ГОЛ -----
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

        if (rightIsRobot && !isTargetHere) {
            if (!isTargetCalculated) {
                targetYForRobot = findTarget();
                isTargetCalculated = true;
            }
            if (targetYForRobot < rightPaddle.getRectangle().getY() + 2*ball.getCircle().getRadius() && rightPaddle.getRectangle().getY() > PANEL) {
                upPressed = true;
            } else {
                upPressed = false;
            }
            if (targetYForRobot > rightPaddle.getRectangle().getY() + rightPaddle.getRectangle().getHeight() - 2*ball.getCircle().getRadius() && rightPaddle.getY() < PANEL + HEIGHT) {
                downPressed = true;
            } else {
                downPressed = false;
            }
            if (!downPressed && !upPressed) {
                isTargetHere = true;
            }
        }

        if (wasTouch || gameMode == GRAVITATION) {
            speedOfBall.setText(speedString(calculateSpeed(ball.getXVel(), ball.getYVel())));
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
        ball.setVelocities(startBallSpeedX, startBallSpeedY);
        ball.getCircle().setFill(Color.WHITE);
        if (ball.getXVel() > 0) {
            isTargetHere = false;
            isTargetCalculated = false;
        }
    }

    private double calculateSpeed(double x, double y) {
        return Math.pow(Math.pow(x, 2) + Math.pow(y, 2), 0.5);
    }

    private String speedString(double s) {
        return String.format("%.2f м/с", s);
    }

    private double findTarget() {
        double targetY = ball.getCircle().getCenterY(); // куда нужно стремиться, чтобы отбить мяч
        // сколько мячу лететь до уровня ракетки
        double timeToFly = (rightPaddle.getX() - ball.getCircle().getCenterX()) / ball.getXVel();
        // какое расстояние по оси Y успеет преодолеть мяч
        double lenOfYWay = Math.abs(ball.getYVel()) * timeToFly;
        // какую дистанцию останется лететь по оси Y после того, как пройдёт все периоды
        double delta = lenOfYWay % ((HEIGHT - PANEL) * 2);
        boolean isFlayUp = ball.getYVel() < 0;
        while (true) {
            if (delta <= 0) break;
            if (isFlayUp) {
                if (targetY - delta < PANEL) {
                    delta -= (targetY - PANEL);
                    isFlayUp = false;
                    targetY = PANEL;
                } else {
                    targetY -= delta;
                    break;
                }
            } else {
                if (targetY + delta > HEIGHT + PANEL) {
                    delta -= (HEIGHT + PANEL - targetY);
                    isFlayUp = true;
                    targetY = HEIGHT + PANEL;
                } else {
                    targetY += delta;
                    break;
                }
            }
        }
        return targetY;
    }

    public static void main(String[] args) {
        launch(args);
    }
}