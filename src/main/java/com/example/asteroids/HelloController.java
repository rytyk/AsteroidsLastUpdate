package com.example.asteroids;

import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class HelloController {

    @FXML
    private ImageView bg1, bg2, rocket;

    @FXML
    private Group groupRocket;

    @FXML
    private Label lblGameOver, lblScore, lblStart;

    private AnchorPane root;

    private double offset = 0;
    private double velocityY = 0;

    private double rotation = 0;

    private final double gravity = 0.06;
    private final double jumpForce = -3;

    private double speed = 2;

    private int score = 0;

    private boolean gameStarted = false;
    private boolean gameOver = false;

    private static final double SCREEN_WIDTH = 900;
    private static final double SCREEN_HEIGHT = 600;

    private static final double PIPE_WIDTH = 50;
    private static final double PIPE_HEIGHT = 1000;
    private static final double GAP_SIZE = 200;

    private final List<PipePair> pipes = new ArrayList<>();

    private AnimationTimer timer;

    static class PipePair {
        ImageView top;
        ImageView bottom;

        double x;
        double gapY;

        boolean scored;
    }

    @FXML
    public void initialize() {

        root = (AnchorPane) groupRocket.getParent();

        Image bg = new Image(getClass().getResourceAsStream("/images/background.png"));
        Image rocketImg = new Image(getClass().getResourceAsStream("/images/rocket.png"));
        Image pipeImg = new Image(getClass().getResourceAsStream("/images/tube.png"));

        bg1.setImage(bg);
        bg2.setImage(bg);

        bg2.setLayoutX(SCREEN_WIDTH);

        rocket.setImage(rocketImg);

        lblGameOver.setVisible(false);
        lblScore.setText("0");

        startCountdown();
        createPipes(pipeImg);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {

                if (!gameStarted || gameOver)
                    return;

                updateRocket();
                updateBackground();
                updatePipes();

                lblScore.setText(String.valueOf(score));
                checkBorders();
            }
        };

        timer.start();
    }

    private void startCountdown() {

        lblStart.setText("3");

        Timeline countdown = new Timeline(
                new KeyFrame(Duration.seconds(1),
                        e -> lblStart.setText("2")),

                new KeyFrame(Duration.seconds(2),
                        e -> lblStart.setText("1")),

                new KeyFrame(Duration.seconds(3),
                        e -> lblStart.setText("GO")),

                new KeyFrame(Duration.seconds(4),
                        e -> {
                            lblStart.setVisible(false);
                            gameStarted = true;
                        })
        );

        countdown.play();
    }

    private void createPipes(Image pipeImg) {

        for (int i = 0; i < 3; i++) {

            PipePair pipe = new PipePair();

            ImageView topPipe = new ImageView(pipeImg);
            ImageView bottomPipe = new ImageView(pipeImg);

            topPipe.setFitWidth(PIPE_WIDTH);
            topPipe.setFitHeight(PIPE_HEIGHT);

            bottomPipe.setFitWidth(PIPE_WIDTH);
            bottomPipe.setFitHeight(PIPE_HEIGHT);

            topPipe.setScaleY(-1);

            pipe.top = topPipe;
            pipe.bottom = bottomPipe;

            pipe.x = SCREEN_WIDTH + i * 420;
            pipe.gapY = randomGap();

            updatePipePosition(pipe);

            pipes.add(pipe);

            root.getChildren().addAll(topPipe, bottomPipe);
        }
    }

    private double randomGap() {
        return 160 + Math.random() * 200;
    }

    private void updatePipePosition(PipePair pipe) {

        pipe.top.setLayoutX(pipe.x);
        pipe.bottom.setLayoutX(pipe.x);

        pipe.top.setLayoutY(pipe.gapY - PIPE_HEIGHT);
        pipe.bottom.setLayoutY(pipe.gapY + GAP_SIZE);
    }

    private void updateRocket() {

        velocityY += gravity;
        groupRocket.setLayoutY(groupRocket.getLayoutY() + velocityY);

        rotation += 1.2;
        if (rotation > 90) rotation = 90;

        rocket.setRotate(rotation);
    }

    private void updateBackground() {

        offset -= speed;

        if (offset <= -SCREEN_WIDTH)
            offset = 0;

        bg1.setLayoutX(offset);
        bg2.setLayoutX(offset + SCREEN_WIDTH);
    }

    private void updatePipes() {

        double rocketX = groupRocket.getLayoutX() + 100;

        for (PipePair pipe : pipes) {

            pipe.x -= speed;

            if (pipe.x + PIPE_WIDTH < 0) {
                pipe.x = SCREEN_WIDTH + 420;
                pipe.gapY = randomGap();
                pipe.scored = false;
            }

            if (!pipe.scored && rocketX > pipe.x + PIPE_WIDTH) {
                pipe.scored = true;
                score++;
                speed += 0.01;
            }

            updatePipePosition(pipe);
        }

        if (checkCollision()) {
            endGame();
        }
    }

    private boolean checkCollision() {

        double rocketX = groupRocket.getLayoutX() + 100;
        double rocketY = groupRocket.getLayoutY() + 250;

        double rocketWidth = 60;
        double rocketHeight = 60;

        for (PipePair pipe : pipes) {

            boolean overlapX =
                    rocketX + rocketWidth > pipe.x &&
                            rocketX < pipe.x + PIPE_WIDTH;

            if (!overlapX)
                continue;

            boolean hitTop = rocketY < pipe.gapY;

            boolean hitBottom =
                    rocketY + rocketHeight > pipe.gapY + GAP_SIZE;

            if (hitTop || hitBottom)
                return true;
        }

        return false;
    }

    private void checkBorders() {

        double y = groupRocket.getLayoutY() + 250;

        if (y < 0 || y + 60 > SCREEN_HEIGHT) {
            endGame();
        }
    }

    private void endGame() {

        gameOver = true;
        lblGameOver.setVisible(true);
        timer.stop();
    }

    public void handleKeyPressed(KeyEvent event) {

        if (!gameStarted || gameOver)
            return;

        if (event.getCode() == KeyCode.SPACE) {

            velocityY = jumpForce;

            rotation = -15;
            rocket.setRotate(rotation);
        }
    }

    public void handleKeyReleased(KeyEvent event) {
    }
}