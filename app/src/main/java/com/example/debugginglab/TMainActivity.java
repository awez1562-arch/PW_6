package com.example.debugginglab;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Timer;
import java.util.TimerTask;

public class TMainActivity extends AppCompatActivity {

    private static final String TAG = "Lab6"; // Требуемый тег для Logcat

    // Элементы интерфейса
    private TextView tvResult;
    private Button btnStart, btnStop;

    // Таймер и задача
    private Timer timer;
    private TimerTask timerTask;

    // Состояние расчёта
    private int currentX = -30;
    private boolean isRunning = false;

    // Параметры функции (выбраны произвольно, как разрешено в задании)
    private final double a = -2;
    private final double b = 3;
    private final double c = 4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tactivity_main);

        tvResult = findViewById(R.id.tvResult);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);

        // Запуск таймера
        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startCalculation();
            }
        });

        // Остановка таймера
        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopCalculation();
            }
        });
    }

    private void startCalculation() {
        if (isRunning) return;

        isRunning = true;
        currentX = -30; // Сброс диапазона
        btnStart.setEnabled(false);
        btnStop.setEnabled(true);
        tvResult.setText("Расчёт запущен...");
        Log.i(TAG, "Расчёт функции F(x) запущен. Параметры: a=" + a + ", b=" + b + ", c=" + c);

        timer = new Timer();
        timerTask = new TimerTask() {
            @Override
            public void run() {
                // Проверка выхода за границы диапазона
                if (currentX > 30) {
                    stopCalculation();
                    runOnUiThread(() -> {
                        tvResult.setText("Расчёт завершён! x дошёл до 30.");
                        Toast.makeText(TMainActivity.this, "Готово!", Toast.LENGTH_SHORT).show();
                    });
                    Log.i(TAG, "Расчёт завершён. Достигнут x = 30.");
                    return;
                }

                // Вычисление F(x)
                double fx = calculateFunction(currentX);
                String logMsg = String.format("x = %d | F(x) = %.4f", currentX, fx);

                // Логирование промежуточных значений (обязательное требование)
                Log.i(TAG, logMsg);

                // Обновление UI из фонового потока
                runOnUiThread(() -> tvResult.setText(logMsg));

                // Шаг 1 в секунду (инкремент x)
                currentX++;
            }
        };

        // schedule(задача, задержка_перед_стартом, период_повтора)
        timer.schedule(timerTask, 0, 1000);
    }

    private double calculateFunction(int x) {
        // F={ ax²+ b²x, при a< 0 и x ≠ 0;
        //    (x- a)/(x- c), при a> 0 и x= 0;
        //    1+ x/c в остальных случаях}

        if (a < 0 && x != 0) {
            return a * Math.pow(x, 2) + Math.pow(b, 2) * x;
        } else if (a > 0 && x == 0) {
            // Защита от деления на ноль (на случай, если c=0)
            if (x - c == 0) return Double.NaN;
            return (x - a) / (x - c);
        } else {
            if (c == 0) return Double.NaN;
            return 1 + (double) x / c;
        }
    }

    private void stopCalculation() {
        isRunning = false;
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        btnStart.setEnabled(true);
        btnStop.setEnabled(false);
    }

    // Очистка ресурсов при закрытии активности (предотвращает краш приложения)
    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopCalculation();
    }
}