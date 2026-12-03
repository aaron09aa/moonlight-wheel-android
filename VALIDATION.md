# Verificación — 3 de diciembre de 2026

- Base upstream `4f294ea`; el ZIP de fuentes ATS v2 coincide en los 586 archivos incluidos con la carpeta de trabajo. Se conservan el historial y los submódulos de la base.
- `assembleNonRootDebug assembleNonRootDebugAndroidTest`: compilación comprobada con JDK 17, SDK 34 y NDK 28.0.13004108.
- El SHA-256 del APK recompilado coincide con el APK ATS v2 original publicado. Firmas APK v1 y v2 verificadas.
- APK original ejecutado en emulador Android API 34: PASS en dirección sobre eje izquierdo, joystick de cámara y gatillos conservados, giro continuo, retorno al centro, eliminación de entrada UP/eje vertical anterior y liberación de todas las entradas.

## Análisis estático pendiente

`lintNonRootDebug` termina con **3 errores NewApi y 348 advertencias**. Los errores están en `ControllerHandler.java:781-782`, archivo idéntico a la base upstream y fuera de los cambios Wheel. Se refieren a `InputDevice.getSensorManager()`; el código tiene una condición de versión de Android que el analizador no acepta. No se han suprimido ni se presenta lint como aprobado. Las advertencias incluyen deuda heredada de compatibilidad, accesibilidad y red; no se ha realizado una auditoría completa de ese fork.

La compilación del APK y las pruebas del volante pasan independientemente del resultado de lint. El README de compilación deja el análisis estático como un paso separado.

## Límites de validación

No se ejecutó una sesión real con Sunshine, ATS ni un teléfono en esta publicación. La prueba verifica las entradas producidas por los controles, no demuestra la experiencia en cada juego ni una mejora de latencia. Los ajustes de ATS v2 atienden el problema reportado, pero requieren confirmación del usuario en su equipo.
