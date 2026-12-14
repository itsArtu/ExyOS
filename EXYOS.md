# ExyOS 0.8 R1 Alpha

Independent experimental fork of iDroid v0.8 (upstream commit 5513f0fb126205b2e983ee9810548dd8be78907d). GPL-3.0-or-later; original license, attribution and trademark notice retained. Not endorsed by upstream. Target: Samsung SM-S721B, Exynos 2400e, Xclipse 940, Android 17 / One UI 9.

## Cambios R1
- Identidad Android dev.exyos.panel; referencias Java, JNI, proveedores y scripts adaptados.
- Icono geométrico y animación de inicio independientes, provisionales.
- Actualización automática y beta de upstream desactivadas; información del origen conservada.
- Parche experimental de pacing durante arrastre a 60 Hz solo en SM-S721B cuando las frecuencias coinciden; métricas de latencia adicionales.
- APK objetivo build/apk/exyos.apk; versión 0.8-exyos-r1-alpha, código 1; firma de depuración separada.
- Automatizaciones originales desactivadas (archivos .yml.disabled) para evitar publicar o ejecutar acciones del fork con identidad original. No hay repositorio remoto propio configurado.

## Compilación
No es un APK. Consultar README.md, gpu/README.md, scripts/build-apk.sh y .github/workflows/apk.yml.disabled para el orden y las dependencias exactas. El flujo original combina compilaciones macOS/Xcode y Android SDK/NDK; las dependencias GPU externas están fijadas en gpu/sources.lock y no están incluidas en este archivo. No activar el workflow original sin adaptar y auditar publicación, firma y permisos. Una vez generados todos los binarios previos, scripts/build-apk.sh empaqueta el APK. Para distribución se requiere una clave privada propia y un procedimiento de firma de producción; la firma debug no es apropiada para publicación.

## Validación local
- ScrollPacingTest Java: ejecutado, salida 0.
- framehinttest C++: 33 comprobaciones OK.
- 46 XML Android analizados sintácticamente.
- scripts/build-apk.sh: sintaxis shell OK.
- Traducciones originales: japonés 432/434, chino 434/434; los textos nuevos de identidad/feedback son ingleses.

## Límites
No se ha compilado la app Android completa ni ejecutado en el dispositivo. No se ha resuelto TwoPlaneBlend ni probado que el pacing reduzca tirones. Los identificadores internos del protocolo/guest y nombres de componentes upstream se conservan para evitar romper compatibilidad; la identidad visual del asistente guest y demás materiales históricos requieren revisión antes de publicación. El sitio original se conserva como referencia, no para desplegar. No incluye firmware ni registros privados del usuario. La nueva identidad Android implica datos privados separados: no desinstalar iDroid y no esperar que ExyOS herede automáticamente su firmware o aplicaciones.
