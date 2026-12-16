# Themes para Android

Seis colecciones para la pantalla de inicio. Cada una incluye un fondo vertical de 1080 × 2412 y 32 iconos PNG de 192 × 192 con transparencia. Los fondos ilustrados de Navidad, Sakura y Órbita se generaron con IA. Los glifos se adaptaron de [Lucide](LICENSE-lucide).

[Descargar APK](https://github.com/Eduarcito/themes/releases/latest/download/Themes.apk) · [Descargar fondos e iconos](https://github.com/Eduarcito/themes/releases/latest/download/Recursos.zip)

![Simulación de las seis pantallas](preview.jpg)

De izquierda a derecha, Navidad, Liquid Glass y Puntos (inspirado en Nothing OS). Abajo, Cyberpunk, Sakura y Órbita. El reloj de la simulación ilustra la composición. Los efectos de cristal son gráficos estáticos.

## Cómo probarlo

1. Descarga Themes.apk desde las publicaciones de este repositorio y abre el archivo en Android. Si prefieres evitar la instalación, descomprime Recursos.zip y elige un JPG desde Galería.
2. Abre Themes y desliza horizontalmente los nombres para ver las seis colecciones. Pulsa **Aplicar fondo** y elige inicio, bloqueo o ambas pantallas.
3. Toca un icono, selecciona la aplicación y confirma en el lanzador. Por ejemplo, usa el globo de chat para WhatsApp. Repite con las demás aplicaciones.
4. Para deshacerlo, mantén pulsado el acceso y elige **Quitar**. Vuelve a elegir tu fondo anterior desde Galería. La app no guarda una copia del fondo previo.

El APK requiere Android 8 o posterior. La pantalla de inicio debe admitir [accesos fijados](https://developer.android.com/reference/android/content/pm/ShortcutManager#isRequestPinShortcutSupported()). El lanzador decide la forma, el borde y la insignia. Los iconos del cajón, ajustes y notificaciones siguen iguales. No incluye widgets ni modifica el sistema.

La app consulta localmente las aplicaciones que se pueden abrir y solicita permiso para aplicar fondos. No requiere conexión ni permisos de accesibilidad.

## Compatibilidad

Probado en un emulador Pixel con Android 17. Se verificó el fondo de inicio navideño y se abrió Reloj desde un acceso personalizado. Falta probar los equipos físicos siguientes.

| Entorno | Opción |
| --- | --- |
| HONOR MagicOS, Samsung One UI, Xiaomi HyperOS, OPPO ColorOS, Motorola, Pixel y otros Android | Probar el APK. Si el lanzador no permite fijar accesos, usar el JPG y los PNG en un lanzador que acepte imágenes individuales. |
| Huawei EMUI y HarmonyOS con compatibilidad APK | Usar el mismo procedimiento si admite las funciones de Android necesarias. |
| HarmonyOS sin soporte para APK | Usar el fondo JPG desde Galería. |
| Lanzador con edición de iconos | Extraer los archivos, mantener pulsado el icono, elegir editar y seleccionar el PNG si ofrece esa opción. |

El ZIP contiene recursos gráficos. No se importa directamente en Galaxy Themes, Temas de Huawei, Xiaomi ni HONOR.

## HONOR X8b con MagicOS 8.0

[HONOR Developers](https://developer.honor.com/en/doc/guides/100794) documenta el formato .hnt para temas. Su [guía internacional de pruebas](https://developer.honor.com/cn/kitdoc?category=content&docId=mobile1.md&kitId=11106&navigation=guides) menciona el X8 y el X8 5G pero no confirma el X8b. Este es el procedimiento para probar un futuro paquete nativo.

1. Crear un proyecto con la [herramienta de HONOR](https://developer.honor.com/cn/docs/11106/guides/download), asignar los recursos a la plantilla y exportar un .hnt válido. Cambiar la extensión de un ZIP no genera un tema.
2. Actualizar Temas, iniciar sesión y conectar por USB con transferencia de archivos.
3. Copiar el .hnt desde la computadora a esta carpeta del almacenamiento interno si está disponible.

   Android/data/com.hihonor.android.thememanager/files/Download/Honor/Themes/

4. En Temas abrir **Yo → Mis descargas**, seleccionar el tema y probar **Aplicar**. Si la carpeta está restringida o el tema no aparece, la importación sigue sin verificarse. La guía describe una prueba, sin garantía de aplicación permanente.

La [función Personalizar](https://www.honor.com/co/support/content/es-us15876987/) de Temas 20.1.13.300 o posterior se refiere a recursos ya descargados. No confirma por sí sola la importación de temas externos. Esta entrega incluye el APK y los recursos, sin paquete .hnt.

## Compilación

En Windows con PowerShell 7.3+, JDK 21, Android SDK Platform 36.1 y Build Tools 36.0.0 en la ubicación predeterminada, ejecutar ./build.ps1 desde la raíz. Se usan los archivos existentes en packs. La firma se crea localmente en build y se debe conservar en privado para futuras actualizaciones. Una compilación con otra clave no actualiza la versión publicada.

Para regenerar los iconos, los tres fondos vectoriales y la vista previa con Node 22.14 o posterior, ejecutar npm ci y luego npm run build. Los otros tres fondos se conservan. La carpeta iconos contiene los primeros bocetos independientes.
