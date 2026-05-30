package com.example.debugginglab;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private TextView tvTimer;
    private Button btnStartTimer;
    private Button btnToTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTimer = findViewById(R.id.tvTimer);
        btnStartTimer = findViewById(R.id.btnStartTimer);
        btnToTimer = findViewById(R.id.btnToTimer);

        btnStartTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startDelayedTask();
            }
        });

        btnToTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Запускаем активность секундомера
                Intent intent = new Intent(MainActivity.this, StopwatchActivity.class);
                startActivity(intent);
            }
        });
    }

    private void startDelayedTask() {
        tvTimer.setText("Таймер запущен, ждём 5 секунд...");
        Timer timer = new Timer();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                // Так как мы не в UI-потоке, нужно использовать runOnUiThread
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        tvTimer.setText("Прошло 5 секунд!");
                        Log.i(TAG, "Таймер сработал");
                    }
                });
            }
        };
        timer.schedule(task, 5000); // 5000 мс = 5 секунд
    }
}