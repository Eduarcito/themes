# Themes 0.2 · Pantalla de inicio para Android

[Descargar Themes.apk](https://github.com/Eduarcito/themes/releases/latest/download/Themes.apk) · [Recursos gráficos](https://github.com/Eduarcito/themes/releases/latest/download/Recursos.zip)

## Aplicar un tema a todas las apps

1. Instala el APK y abre Themes. Si ya tienes la versión 0.1, puedes actualizarla directamente.
2. Pulsa **Usar de inicio** y elige **Themes** como pantalla de inicio predeterminada. Puedes probar la cuadrícula sin cambiar la predeterminada.
3. Toca el nombre del tema arriba a la izquierda y elige un estilo. El fondo del lanzador y todos los iconos de la cuadrícula cambian juntos. Se conserva el símbolo de cada aplicación y se aplica un marco temático. Puntos también usa escala de grises.
4. Mantén pulsada una app para colocarla entre las favoritas o quitarla de allí. La barra de búsqueda filtra por nombre.
5. Para regresar al inicio anterior, abre **Opciones → Elegir pantalla de inicio** y selecciona el lanzador del fabricante. También puedes buscar Aplicaciones predeterminadas en Ajustes.

El lanzador usa una cuadrícula propia. No importa la disposición, las carpetas ni los widgets del inicio anterior. Los accesos antiguos permanecen en ese inicio. No modifica los iconos de Ajustes o notificaciones. El fondo del sistema y del bloqueo solo se cambia si lo eliges en Opciones.

## Compatibilidad

Android 8 o posterior con posibilidad de elegir [aplicación de inicio](https://developer.android.com/reference/androidx/core/role/RoleManagerCompat#ROLE_HOME). La cuadrícula incluye las actividades de inicio visibles del perfil actual. No incluye perfiles privados ni de trabajo separados. La app consulta la lista localmente y no pide permiso de Internet.

Probado en emulador Pixel con Android 17. Se verificaron actualización, selección de inicio, cambio conjunto de Navidad a Cyberpunk, apertura de Reloj y retorno a Themes. Pendiente de validar en HONOR X8b, Samsung, Xiaomi, Huawei con soporte APK y otras marcas. Si el equipo bloquea el cambio de lanzador, Themes solo se podrá usar abriendo la app.

## Recursos de diseño

Navidad, Liquid Glass, Puntos, Cyberpunk, Sakura y Órbita. La imagen muestra los fondos y los iconos ilustrados del ZIP. La cuadrícula de la versión 0.2 usa los símbolos reales de las apps con marcos a juego. Los tres fondos ilustrados se generaron con IA y los glifos del ZIP se adaptaron de [Lucide](LICENSE-lucide).

![Muestras del paquete gráfico](preview.jpg)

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

