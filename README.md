---
project: Beeper
created: 2026-09-24
related: "[[10-projects/index|index]]"
title: Пищалка 30мин. (README)
---
# Beeper (vscraft)

Beeper — это фоновое Android-приложение, которое периодически воспроизводит звуковой сигнал (`tick.wav`) по заданному расписанию. Приложение работает как Foreground Service (с уведомлением) и использует точные будильники (Exact Alarms), чтобы работать максимально точно даже при выключенном экране.

## Конфигурация
В приложении настроены два профиля сборки (Debug и Release/Stable), каждый из которых имеет свой собственный файл конфигурации:
* **Debug-версия:** `app/src/debug/assets/config.json` (для разработки и тестирования)
* **Stable-версия:** `app/src/release/assets/config.json` (для повседневного использования)

Пример содержимого (Stable):
```json
{
  "BP_PERIOD_MINUTES": 15,
  "BP_WEEKDAYS": [1, 2, 5, 7], // 1 - Понедельник, 7 - Воскресенье
  "BP_BEGIN_TIME": "09:00",
  "BP_FINISH_TIME": "18:00",
  "BP_DBUG": false, // Если true, первый тик сработает моментально при запуске
  "BP_VOLUME": 0.2  // Громкость воспроизведения tick.wav
}
```
**Важно:** Для изменения настроек необходимо изменить `config.json` в соответствующей папке и пересобрать приложение нужного типа (`assembleDebug` или `assembleRelease`). Также не забудьте положить свой `tick.wav` в общую папку `app/src/main/assets/`.

## Установка через ADB

Соберите APK-файл (например, через Android Studio или выполнив `./gradlew assembleDebug`). После этого подключите ваше устройство по USB с включенной отладкой по USB (USB Debugging) и выполните установку:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
Флаг `-r` используется для переустановки/обновления приложения с сохранением данных.



## Сборка Release версии

### Подписание и сборка

Для сборки готового Release APK:

```bash
# Собрать и подписать Release версию
./gradlew assembleRelease
```

APK появится здесь:
```
app/build/outputs/apk/release/app-release.apk
```

**Важно:** Убедитесь, что у вас настроено подписание в `app/build.gradle.kts` или через `keystore.properties` с параметрами:
- `storeFile` — путь к файлу keystore
- `storePassword` — пароль к keystore
- `keyAlias` — имя ключа
- `keyPassword` — пароль к ключу

## Релизы на GitHub

Чтобы загрузить APK на GitHub Releases:

1. **Собрите Release APK:**
   ```bash
   ./gradlew assembleRelease
   ```

2. **Создайте тег и push:**
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```

3. **Используйте GitHub Actions** (опционально) для автоматической сборки и загрузки, или загрузите вручную через веб-интерфейс GitHub на странице Releases.

- `app-release.apk` — готовое подписанное приложение для установки на устройства

## Скрипт сборки

Для автоматической сборки (на windows) и загрузки собранного APK на Linux хост создан скрипт `bld.bat`. Чтобы получить собранное приложение в каталоге, из которого можно запустить `adb install` выполните:

```bash
bld.bat Release
```

адрес для копирования apk указывается в третей строке скрипта (scpTARGET), например:

```cmd
set "scpTARGET=username@192.168.100.34:/tmp"
set "scpPRM=-P 9022 -i %USERPROFILE%\.ssh\id_ed25519"
```

пример запуска:

```cmd
PS > .\bld.bat release                                                                                                         
Running: gradlew assemblerelease log in file build-release.log

[SUCCESS] Build completed.
APK file(s) location:
D:\folder\project\beeper-apk\app\build\outputs\apk\release\app-release.apk done.
scp -P 22 -i C:\Users\me\.ssh\id_ed25519 app\build\outputs\apk\Release\app-release.apk me@192.168.100.116:/tmp
app-release.apk                                                                                                                     100%  246KB   6.9MB/s   00:00    
Copied app-release.apk ==> me@192.168.100.116:/tmp
```

## Разрешения и запуск

Приложение спроектировано для работы в фоне, поэтому системе Android требуется дать на это разрешение:

1. **Запуск приложения:** После установки обязательно запустите приложение вручную с иконки Beeper хотя бы один раз.
2. **Уведомления:** При первом запуске приложение попросит разрешение на отправку уведомлений (на Android 13+). Обязательно разрешите, иначе Foreground Service не сможет работать, и система убьет приложение.
3. **Автозапуск:** Приложение самостоятельно стартует после перезагрузки телефона. Однако на некоторых оболочках (Xiaomi/MIUI, Huawei, Samsung, и др.) нужно зайти в настройки приложения и вручную разрешить ему **Автозапуск (Auto-start)**.
4. **Работа в фоне / Экономия заряда:** Для того чтобы расписание не сбивалось во время глубокого сна устройства, настоятельно рекомендуется зайти в *Настройки -> Приложения -> Beeper -> Батарея* и выбрать режим **Не ограничивать** (Unrestricted).

## Особенности
* Звук воспроизводится через аудиоканал Будильника (`ALARM`), поэтому `tick.wav` будет звучать даже если телефон находится в беззвучном режиме.
