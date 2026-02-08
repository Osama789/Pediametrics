
package com.first.PediaMetrics;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class SplashScreenActivity extends AppCompatActivity {

    private static int SPLASH_TIME_OUT = 4000; // 4 seconds
    private ProgressBar progressBar;
    private int progressStatus = 0;
    private Handler handler = new Handler();
    private ImageView crawlingBaby;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        // Initialize progress bar and crawling baby gif
        progressBar = findViewById(R.id.progress_bar);
        crawlingBaby = findViewById(R.id.crawling_baby);

        // Apply animation to logo
        ImageView splashLogo = findViewById(R.id.splash_logo);
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        splashLogo.startAnimation(fadeIn);

        // Use Glide to load the crawling baby GIF
        Glide.with(this).asGif().load(R.drawable.baby_crawling).into(crawlingBaby);

        // Get the width of the progress bar to calculate the movement range for the crawling baby
        progressBar.post(new Runnable() {
            @Override
            public void run() {
                int progressBarWidth = progressBar.getWidth();
                animateBabyCrawl(progressBarWidth);
            }
        });
    }

    private void animateBabyCrawl(final int progressBarWidth) {
        // Update the progress bar and baby movement
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (progressStatus < 100) {
                    progressStatus += 1;

                    // Calculate the baby's X position relative to the progress
                    final float babyXPosition = (progressBarWidth * progressStatus) / 100.0f;

                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setProgress(progressStatus);
                            // Move the crawling baby GIF based on the progress
                            crawlingBaby.setTranslationX(babyXPosition);
                        }
                    });
                    try {
                        // Sleep for 50ms to update the progress slowly over 4 seconds (4000ms)
                        Thread.sleep(40);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                // Once progress is complete, launch MainActivity
                Intent intent = new Intent(SplashScreenActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        }).start();
    }
}



