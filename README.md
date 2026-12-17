# pz9KuzminykhPR24102 — калькулятор на Jetpack Compose

Учебный проект к практической работе № 9 «Разработка калькулятора с помощью Jetpack Compose».

## Реализовано

- Интерфейс калькулятора в тёмной цветовой схеме.
- Ввод целых и дробных чисел.
- Сложение, вычитание, умножение и деление.
- Процентная функция `%`.
- Смена знака числа `±`.
- Полная очистка `AC`.
- Последовательное выполнение операций.
- Проверка деления на ноль с выводом сообщения об ошибке.
- Вычислительная логика вынесена отдельно от Compose UI.
- Unit-тесты основных сценариев калькулятора.
- Адаптивная иконка приложения и подпись приложения в манифесте.

## Запуск

1. Распаковать ZIP-архив.
2. Открыть папку `pz9KuzminykhPR24102` в Android Studio через **File → Open**.
3. Дождаться синхронизации Gradle. При первом запуске Gradle и зависимости будут загружены из сети.
4. Выбрать эмулятор или подключённое Android-устройство и нажать **Run**.

Требуется JDK 17 и Android SDK Platform 35. Минимальная версия Android — API 24.

Из терминала можно собрать debug APK командой:

```bash
./gradlew assembleDebug
```

В Windows:

```bat
gradlew.bat assembleDebug
```

APK после успешной сборки будет находиться в `app/build/outputs/apk/debug/app-debug.apk`.

## Проверка

Unit-тесты запускаются командой:

```bash
./gradlew test
```

## Структура

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/egorychbog/pz9calculator/
│   ├── MainActivity.kt          # Compose-интерфейс
│   ├── CalculatorEngine.kt      # логика вычислений и состояние
│   └── ui/theme/                # цвета и тёмная тема
└── res/                         # строки, тема и иконка
```

## Публикация в GitHub

Создать пустой репозиторий на GitHub, затем выполнить в папке проекта:

```bash
git init
git add .
git commit -m "Практическая работа 9: калькулятор на Jetpack Compose"
git branch -M main
git remote add origin https://github.com/<ваш-логин>/pz9KuzminykhPR24102.git
git push -u origin main
```

Заменить `<ваш-логин>` на имя своего GitHub-аккаунта.
