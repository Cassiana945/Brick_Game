package com.cassi.brick_game.view;


import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.media.MediaPlayer;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import com.cassi.brick_game.R;
import com.cassi.brick_game.activities.GameOverActivity;
import com.cassi.brick_game.hash.PontuacaoManager;
import com.cassi.brick_game.model.Brick;
import com.cassi.brick_game.model.Velocity;

import java.util.Random;

public class GameView extends View {

    Context context;
    float ballX, ballY;
    Velocity velocity = new Velocity(25, 32);
    Handler handler;
    final long UPDATE_MILLIS = 30;
    Runnable runnable;
    Paint textPaint = new Paint();
    Paint healthPaint = new Paint();
    Paint brickPaint = new Paint();
    float TEXT_SIZE = 120;
    float paddleX, paddleY;
    float oldX, oldPaddleX;
    int points = 0;
    int life = 3;
    Bitmap ball, paddle;
    int dWidth, dHeight;
    int ballWidth, ballHeight;
    MediaPlayer npHit, npMiss, npBreak;
    Random random;
    Brick[] bricks = new Brick[30];
    int numBricks = 0;
    int brokenricks = 0;
    boolean gameOver = false;

    public GameView(Context context) {
        super(context);
        this.context = context;



        handler = new Handler();
        runnable = new Runnable() {
            @Override
            public void run() {
                invalidate();
            }
        };
        npHit = MediaPlayer.create(context, R.raw.hit);
        npMiss = MediaPlayer.create(context, R.raw.miss);
        npBreak = MediaPlayer.create(context, R.raw.br);

        textPaint.setColor(Color.RED);
        textPaint.setTextSize(TEXT_SIZE);
        textPaint.setTextAlign(Paint.Align.LEFT);

        healthPaint.setColor(Color.GREEN);
        brickPaint.setColor(Color.argb(255, 249, 129, 0));

        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        DisplayMetrics metrics = new DisplayMetrics();
        display.getMetrics(metrics);
        dWidth = metrics.widthPixels;
        dHeight = metrics.heightPixels;

        // Novas dimensões Ball
        ball = BitmapFactory.decodeResource(getResources(), R.drawable.ball);
        int novaLarguraBall = dWidth / 20;
        int novaAlturaBall = (ball.getHeight() * novaLarguraBall) / ball.getWidth();
        ball = Bitmap.createScaledBitmap(ball, novaLarguraBall, novaAlturaBall, true);

        // Novas dimensões Padddle
        paddle = BitmapFactory.decodeResource(getResources(), R.drawable.paddle);
        int novaLarguraPaddle = dWidth / 3;
        int novaAlturaPaddle = (paddle.getHeight() * novaLarguraPaddle) / paddle.getWidth();
        paddle = Bitmap.createScaledBitmap(paddle, novaLarguraPaddle, novaAlturaPaddle, true);

        random = new Random();
        ballX = random.nextInt(dWidth - ball.getWidth());
        ballY = dHeight / 3;
        paddleY = (dHeight * 4) / 5;
        paddleX = dWidth / 2 - paddle.getWidth() / 2;
        ballWidth = ball.getWidth();
        ballHeight = ball.getHeight();
        createBricks();
    }

    private void createBricks() {
        int brickWidth = dWidth / 8;
        int brickHeight = dHeight / 16;
        for (int column = 0; column < 8; column++) {
            for (int row = 0; row < 3; row++) {
                bricks[numBricks] = new Brick(row, column, brickWidth, brickHeight);
                numBricks++;
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Limpa a tela
        canvas.drawColor(Color.BLACK);

        // Atualiza posição da bola
        ballX += velocity.getX();
        ballY += velocity.getY();

        // Colisão com as paredes laterais
        if ((ballX >= dWidth - ballWidth) || ballX <= 0) {
            velocity.setX(velocity.getX() * -1);
        }

        // Colisão com o teto
        if (ballY <= 0) {
            velocity.setY(velocity.getY() * -1);
        }


        if ((ballX + ballWidth >= paddleX)
                && (ballX <= paddleX + paddle.getWidth())
                && (ballY + ballHeight >= paddleY)
                && (ballY <= paddleY + paddle.getHeight())) {
            if (npHit != null) {
                npHit.start();
            }
            velocity.setX(velocity.getX() + 1);
            velocity.setY((velocity.getY() + 1) * -1);
        }


        if (ballY > paddleY + paddle.getHeight()) {
            ballX = 1 + random.nextInt(dWidth - ballWidth - 1);
            ballY = dHeight / 3;
            if (npMiss != null) {
                npMiss.start();
            }
            velocity.setX(xVelocity());
            velocity.setY(32);
            life--;

            if (life == 0) {
                gameOver = true;
                launchGameOver();
            }
        }


        canvas.drawBitmap(ball, ballX, ballY, null);
        canvas.drawBitmap(paddle, paddleX, paddleY, null);


        for (int i = 0; i < numBricks; i++) {
            if (bricks[i].getVisibility()) {
                canvas.drawRect(
                        bricks[i].column * bricks[i].width + 1,
                        bricks[i].row * bricks[i].height,
                        bricks[i].column * bricks[i].width + bricks[i].width - 1,
                        bricks[i].row * bricks[i].height + bricks[i].height - 1,
                        brickPaint
                );
            }
        }

        // Pontuação
        canvas.drawText("" + points, 20, TEXT_SIZE, textPaint);

        // Barra de vida
        if (life == 3) {
            healthPaint.setColor(Color.GREEN);
        } else if (life == 2) {
            healthPaint.setColor(Color.YELLOW);
        } else if (life == 1) {
            healthPaint.setColor(Color.RED);
        }
        canvas.drawRect(dWidth - 200, 30, dWidth - 200 + 60 * life, 80, healthPaint);

        // Colisão com tijolos
        for (int i = 0; i < numBricks; i++) {
            if (bricks[i].getVisibility()) {
                if (ballX + ballWidth >= bricks[i].column * bricks[i].width
                        && ballX <= bricks[i].column * bricks[i].width + bricks[i].width
                        && ballY + ballHeight >= bricks[i].row * bricks[i].height
                        && ballY <= bricks[i].row * bricks[i].height + bricks[i].height) {
                    if (npBreak != null) {
                        npBreak.start();
                    }
                    velocity.setY((velocity.getY()) * -1);
                    bricks[i].setInvisible();
                    points += 10;
                    brokenricks++;

                    if (brokenricks == 24) {
                        launchGameOver();
                    }
                }
            }
        }


        if (brokenricks == numBricks) {
            gameOver = true;
            launchGameOver();
        }

        if (!gameOver) {
            handler.postDelayed(runnable, UPDATE_MILLIS);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float touchX = event.getX();
        float touchY = event.getY();

        if (touchY >= paddleY) {
            int action = event.getAction();
            if (action == MotionEvent.ACTION_DOWN) {
                oldX = event.getX();
                oldPaddleX = paddleX;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                float shift = oldX - touchX;
                float newPaddleX = oldPaddleX - shift;
                if (newPaddleX <= 0) {
                    paddleX = 0;
                } else if (newPaddleX >= dWidth - paddle.getWidth()) {
                    paddleX = dWidth - paddle.getWidth();
                } else {
                    paddleX = newPaddleX;
                }
            }
        }
        return true;
    }

    private void launchGameOver() {
        handler.removeCallbacksAndMessages(null);
        Intent intent = new Intent(context, GameOverActivity.class);
        PontuacaoManager pontuacaoManager = PontuacaoManager.getInstance(context);
        pontuacaoManager.adicionarPontuacaoAtual(points);
        intent.putExtra("pontos", points);
        context.startActivity(intent);
        ((Activity) context).finish();
    }

    private int xVelocity() {
        int[] values = {-35, -30, -25, 25, 30, 35};
        int index = random.nextInt(6);
        return values[index];
    }
}