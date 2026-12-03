# Moonlight Wheel â€” ATS v2

ModificaciÃ³n experimental de Moonlight Android por **Aaron Alvarado**: un volante tÃ¡ctil controla la direcciÃ³n del juego mediante el eje horizontal del joystick izquierdo; el joystick derecho sigue disponible para la cÃ¡mara.

**[APK de prueba y cÃ³digo de esta entrega](https://github.com/aaron09aa/moonlight-wheel-android/releases).** Requiere Android 5+. No es una versiÃ³n oficial de Moonlight ni un controlador para Logitech G27.

## Cambios de Wheel

- Volante tÃ¡ctil con giro continuo y retorno al centro al soltar.
- IntegraciÃ³n con los controles en pantalla y su editor; conserva joystick derecho y gatillos.
- La v2 ajusta el overlay y libera el eje vertical y entradas antiguas al cambiar de disposiciÃ³n para atender el desplazamiento reportado en ATS.
- AplicaciÃ³n de prueba separada: `com.limelight.wheel.debug`, etiqueta **Moonlight Wheel**.

El volante emite entrada de mando, no un dispositivo de volante fÃ­sico ni force feedback. Asigna la direcciÃ³n al eje X izquierdo en el juego. Conecta primero el cliente con un host compatible como Sunshine, activa los controles en pantalla y habilita el volante desde sus opciones de control. El resultado depende del mapeo y la sensibilidad del juego.

## Base y atribuciÃ³n

Base exacta: [`MuhamadRifkii/moonlight-android@4f294ea`](https://github.com/MuhamadRifkii/moonlight-android/commit/4f294ea86750112cf7b9530428669d4faa1caecf). Se conserva el historial, [README de la base y sus autores](README.upstream.md), [licencia GPLv3](LICENSE.txt) y los submÃ³dulos originales.

Las opciones de menÃº de juego, toque absoluto, resoluciones personalizadas, editor y alternancia de controles provienen del fork y de las contribuciones que este acredita. La aportaciÃ³n de esta entrega es la integraciÃ³n del volante y sus ajustes. [WHEEL_SOURCE_MANIFEST.json](WHEEL_SOURCE_MANIFEST.json) identifica los archivos modificados frente a esa base.

## Compilar

JDK 17, SDK Android 34, NDK `28.0.13004108` y Gradle 8.13 mediante wrapper. Define `ANDROID_HOME` para tu SDK; no copies configuraciones ni claves de otro equipo.

```sh
git clone --recurse-submodules https://github.com/aaron09aa/moonlight-wheel-android.git
cd moonlight-wheel-android
bash gradlew assembleNonRootDebug assembleNonRootDebugAndroidTest
```

En Windows usa `.\gradlew.bat` en lugar de `bash gradlew`. El APK queda en `app/build/outputs/apk/nonRoot/debug/`. La versiÃ³n Android heredada es **12.1 / 314**; **ATS v2** identifica esta modificaciÃ³n, no la versiÃ³n oficial de Moonlight.

En un emulador de desarrollo, instala el APK y su APK de pruebas y ejecuta:

```text
adb shell am instrument -w com.limelight.wheel.debug.test/com.limelight.SteeringWheelInstrumentation
```

El análisis estático se ejecuta aparte con `bash gradlew lintNonRootDebug`; actualmente tiene errores heredados documentados en [VALIDATION.md](VALIDATION.md).

## Estado

El ZIP de fuentes ATS v2 entregado coincide en sus 586 archivos con la carpeta de trabajo usada para publicar. Consulta [VALIDATION.md](VALIDATION.md) para resultados y lÃ­mites de las comprobaciones. El APK es una compilaciÃ³n de depuraciÃ³n; las claves de firma no se distribuyen. No se garantiza actualizar APK firmados por otra persona.
