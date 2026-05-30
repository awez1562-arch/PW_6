<div align="center">

# Отчёт

</div>

<div align="center">

## Практическая работа №6

</div>

<div align="center">

## Отладка приложений. Использование Logcat и таймеров

</div>

**Выполнил:** Деревянко Артём Владимирович<br>
**Курс:** 2<br>
**Группа:** ИНС-б-о-24-2<br>
**Направление:** 09.03.02 Информационные системы и технологии<br>
**Проверил:** Потапов Иван Романович

---

### Цель работы
Изучить инструменты отладки Android-приложений. Научиться использовать Logcat для логирования сообщений различных уровней, а также применять таймеры (Timer, Chronometer) для выполнения отсроченных и периодических задач.

### Ход работы
#### Задание 1: Знакомство с Logcat
1. Был открыт Android Studio и создан новый проект с шаблоном **Empty Views Activity**. Проекту дано имя `DebuggingLab`.
2. В методе `onCreate()` добавлено несколько сообщений с разными уровнями логирования.
##### Код для `MainActivity.java`
```java
package com.example.debugginglab;

import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.v(TAG, "Verbose: детальная отладочная информация");
        Log.d(TAG, "Debug: отладочное сообщение");
        Log.i(TAG, "Info: приложение запущено");
        Log.w(TAG, "Warning: это предупреждение");
        Log.e(TAG, "Error: искусственная ошибка");

        try {
            int result = 10 / 0; // Деление на ноль
        } catch (ArithmeticException e) {
            Log.e(TAG, "Ошибка арифметики", e);
        }
    }
}
```
3. Приложение было запущено. Открыто окно Logcat (`View` → `Tool Windows` → `Logcat`).
4. Были найдены сообщения. Фильтрация включена:
- по уровню логирования
- по тегу `MainActivity`
- Поиск по тексту ("искусственная")<br>
![](images/image_1.png)<br>
![](images/image_2.png)<br>
![](images/image_3.png)

#### Задание 2: Использование точек останова (Breakpoints)
1. Установлена точка останова на строке с `Log.d(TAG, "Debug: отладочное сообщение");`.
2. Приложение было запущено в режиме отладки.
3. Когда выполнение остановилось, была использована панель отладки (Debugger):
- Нажато **Step Over** (F8) для выполнения текущей строки и перехода к следующей.
- Изучена панель **Variables**, чтобы увидеть значения переменных.
- Нажата **Resume Program** (F9), чтобы продолжить выполнение.<br>
![](images/image_4.png)<br>
![](images/image_5.png)

#### Задание 3: Работа с Timer (отложенное выполнение)
1. Модицфицирован `activity_main.xml`. Добавлены TextView с id `tvTimer` для отображения результата и кнопка для запуска таймера.
##### Содержимое `activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/tvTimer"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Ожидание..."
        android:textSize="18sp"
        android:layout_gravity="center_horizontal"
        android:layout_marginBottom="32dp"/>

    <Button
        android:id="@+id/btnStartTimer"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Запустить таймер"
        android:layout_gravity="center_horizontal"/>

</LinearLayout>
```
2. В `MainActivity.java` реализован запуск таймера, который через 5 секунд изменит текст в TextView.
##### Содержимое `MainActivity.java`
```java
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTimer = findViewById(R.id.tvTimer);
        btnStartTimer = findViewById(R.id.btnStartTimer);

        btnStartTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startDelayedTask();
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
```
3. Приложение было запущено. Была нажата кнопка и текст изменился через 5 секунд.<br>
![](images/image_6.png)<br>
![](images/image_7.png)<br>
![](images/image_8.png)

#### Задание 4: Создание секундомера с Chronometer
1. В проект была добавлена новая Empty Activity с названием `StopwatchActivity`.
2. В `activity_stopwatch.xml` создан интерфейс секундомера
##### Содержимое `activity_stopwatch.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:gravity="center_horizontal"
    android:padding="16dp">

    <Chronometer
        android:id="@+id/chronometer"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textSize="40sp"
        android:layout_marginBottom="32dp"/>

    <Button
        android:id="@+id/btnStart"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Старт"/>

    <Button
        android:id="@+id/btnStop"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Стоп"
        android:layout_marginTop="8dp"/>

    <Button
        android:id="@+id/btnReset"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Сброс"
        android:layout_marginTop="8dp"/>

</LinearLayout>
```
3. В `MainActivity` добавлена вторая кнопка для перехода к секундомеру
4. Реализована логика `StopwatchActivity.java`
##### Содержимое `StopwatchActivity.java`
```java
package com.example.debugginglab;

import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.Chronometer;
import androidx.appcompat.app.AppCompatActivity;

public class StopwatchActivity extends AppCompatActivity {

    private Chronometer chronometer;
    private Button btnStart, btnStop, btnReset;
    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stopwatch);

        chronometer = findViewById(R.id.chronometer);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);
        btnReset = findViewById(R.id.btnReset);

        // Устанавливаем базовое время на текущее
        chronometer.setBase(SystemClock.elapsedRealtime());

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isRunning) {
                    chronometer.start();
                    isRunning = true;
                }
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isRunning) {
                    chronometer.stop();
                    isRunning = false;
                }
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chronometer.setBase(SystemClock.elapsedRealtime());
            }
        });
    }
}
```
![](images/image_9.png)<br>
![](images/image_10.png)

#### Задания для самостоятельного выполнения
**Вариант 9.** Используйте Timer (или CountDownTimer) для выполнения периодических задач и выводите результаты в Logcat (с помощью Log.i()), а также отображайте текущее значение на экране (в TextView).<br>
**Общие требования:**
- Создать приложение с одной Activity.
- Добавить TextView для отображения текущего значения/результата.
- Добавить кнопку "Старт", запускающую таймер.
- Все промежуточные вычисления должны логироваться в Logcat с тегом "Lab6".
- Период обновления (шаг) - 1 секунда.<br>
![](images/image_11.png)<br>
##### Результат
![](images/image_11.png)
![](images/image_12.png)
##### Логи
![](images/image_13.png)

### Вывод
В результате выполнения практической работы были изучены инструменты отладки Android-приложений. Получены навыки использовния Logcat для логирования сообщений различных уровней, а также применять таймеры (Timer, Chronometer) для выполнения отсроченных и периодических задач.

### Ответы на контрольные вопросы
1. **Какие уровни логирования существуют в Android? Для каких целей используется каждый из них?**
- `Log.v()` (Verbose) — подробная отладочная информация, не включается в релизную сборку
- `Log.d()` (Debug) — отладочные сообщения для разработчиков
- `Log.i()` (Info) — информационные сообщения о нормальной работе приложения
- `Log.w()` (Warning) — предупреждения о потенциально опасных ситуациях
- `Log.e()` (Error) — сообщения об ошибках в приложении

---

2. **Как открыть окно Logcat в Android Studio? Как отфильтровать сообщения только по тегу и только по уровню Error?**<br>
Открывается через `View` → `Tool Windows` → `Logcat`.<br>
**Фильтрация:**
- По тегу: в поле фильтра ввести `tag:YourTag` (например, `tag:MainActivity`)
- По уровню Error: выбрать в выпадающем списке уровень **Error**

---

3. **В чем разница между методами `Log.e()` и `Log.w()`? Приведите примеры использования.**
- `Log.e()` — для **ошибок** (критические сбои, исключения)
- `Log.w()` — для **предупреждений** (не критично, но может стать проблемой)<br>
**Примеры:**
```java
Log.w(TAG, "Файл не найден, используем значение по умолчанию");
Log.e(TAG, "Ошибка подключения к базе данных: " + e.getMessage());
```

---

4. **Что такое точка останова (breakpoint)? Как запустить приложение в режиме отладки?**<br>
**Breakpoint** — маркер в коде, на котором выполнение приложения приостанавливается для анализа переменных и пошаговой отладки.<br>
**Запуск в режиме отладки:**
- Установить точку останова (клик слева от номера строки)
- Нажать кнопку **Debug** (зелёный жучок) или **Shift+F9**
- Использовать **Step Over (F8)**, **Step Into (F7)**, **Resume (F9)**

---

5. **Как выполнить код с задержкой в Android? Назовите не менее двух способов.**
1. **Timer/TimerTask:**
```java
Timer timer = new Timer();
timer.schedule(new TimerTask() {
    public void run() { /* код */ }
}, 3000); // 3 секунды
```
2. **Handler.postDelayed():**
```java
new Handler().postDelayed(() -> { /* код */ }, 3000);
```
3. **CountDownTimer** (для обратного отсчёта)

---

6. **В чем проблема обновления UI из задачи, выполняемой в `TimerTask`? Как её решить?**<br>
**Проблема:** Код в `TimerTask.run()` выполняется в фоновом потоке, а UI можно обновлять только из **UI-потока**.<br>
**Решение:** Использовать `runOnUiThread()`:
```java
TimerTask task = new TimerTask() {
    public void run() {
        runOnUiThread(new Runnable() {
            public void run() {
                textView.setText("Обновление UI");
            }
        });
    }
};
```

---

7. **Для чего используется класс `Chronometer`? Какие основные методы у него есть?**<br>
**Chronometer** — готовый виджет для отображения секундомера.<br>
**Основные методы:**
- `setBase(long base)` — установить базовое время (обычно `SystemClock.elapsedRealtime()`)
- `start()` — запустить отсчёт
- `stop()` — остановить отсчёт
- `setFormat(String format)` — задать формат отображения

---

8. **Чем `CountDownTimer` отличается от `Timer`? В каких случаях удобнее использовать `CountDownTimer`?**<br>
**Отличия:**
- `CountDownTimer` — обратный отсчёт до нуля, работает в UI-потоке
- `Timer` — периодическое или отложенное выполнение, работает в фоновом потоке<br>
CountDownTimer удобнее, когда нужно:
- Реализовать таймер обратного отсчёта (например, "осталось 30 секунд")
- Обновлять UI без `runOnUiThread()`
- Получить callback на каждый тик (`onTick()`) и завершение (`onFinish()`)<br>
**Пример:**
```java
new CountDownTimer(30000, 1000) {
    public void onTick(long millis) { /* обновление каждую секунду */ }
    public void onFinish() { /* завершение */ }
}.start();
```
