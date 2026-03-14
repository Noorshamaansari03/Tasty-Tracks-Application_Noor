package com.example.tastytracks;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;


/** @noinspection CallToPrintStackTrace*/
@SuppressLint("CustomSplashScreen")
    public class splashSreen_activity extends AppCompatActivity {

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_splash_sreen);

            if (getSupportActionBar() != null) {
                getSupportActionBar().hide();
            }


            Thread thread = new Thread() {
                public void run() {
                    try {
                        sleep(4000);

                    } catch (Exception e) {
                        e.printStackTrace();

                    } finally {
                        Intent intent = new Intent(splashSreen_activity.this, startActivity.class);

                        startActivity(intent);

                    }
                }
            };thread.start();
        }
}