# Themes 0.5 · Iconos completos para Android

[Descargar Themes.apk](https://github.com/Eduarcito/themes/releases/latest/download/Themes.apk) · [Recursos gráficos](https://github.com/Eduarcito/themes/releases/latest/download/Recursos.zip)

Themes funciona como editor y vista previa. No se registra como pantalla de inicio. Si vienes de la versión 0.3, puedes seleccionar Inicio de HONOR en las aplicaciones predeterminadas antes de actualizar. Atrás y Salir cierran la vista principal.

Elige el tema arriba a la izquierda. Cada icono se genera localmente a partir del gráfico real que Android proporciona para esa aplicación. Se transforma la paleta y se añaden detalles temáticos. No se generan iniciales. Si varias apps usan el mismo gráfico de origen podrían verse iguales. Toca el icono para ampliarlo.
## Aplicar en HONOR sin reorganizar el escritorio

1. Mantén Inicio de HONOR como pantalla predeterminada. Elige un estilo en Themes y toca **Aplicar en HONOR**.
2. Solo la primera vez, concede acceso a **HONOR/Themes** de la memoria interna. Si falta, crea la carpeta HONOR y, dentro, Themes. El archivo se genera en el teléfono e incluye los nombres de paquete de las aplicaciones visibles. No lo compartas públicamente.
3. Themes guarda el .hnt e intenta abrirlo con Temas de HONOR. Si se abre la ficha, confirma el conjunto de iconos. Si se abre la portada, busca **Yo → Personalizar → Iconos** o **Mis descargas** y elige el conjunto correspondiente, por ejemplo Themes navidad.
4. Selecciona únicamente los iconos. Si el teléfono propone cambiar la distribución, restablecer el escritorio o aplicar un tema completo, cancela. Si el conjunto no aparece, puede que el dispositivo no admita esta vía. La guía técnica más abajo describe la alternativa por USB.

La aplicación recuerda la carpeta autorizada y reutiliza el archivo generado para cada estilo. En **Opciones → Carpeta de HONOR** puedes volver a elegirla. **Opciones → Exportar .hnt** conserva la exportación manual. El selector de Android restringe [Android/data](https://developer.android.com/training/data-storage/shared/documents-files).

Themes no cambia de lanzador, crea accesos ni escribe posiciones de aplicaciones, carpetas o widgets. Tampoco hace una copia de la distribución. La vista previa tiene su propio orden. El HNT experimental incluye iconos por paquete, dos previsualizaciones y metadatos. La compatibilidad de la carpeta compartida y la apertura directa dependen de MagicOS y de la aplicación de HONOR. Se consultó la experiencia del proyecto [Magic Themer](https://github.com/tzii/magic-themer). No se ha confirmado la importación ni el resultado en el X8b.

## Otros Android

Desde Android 8 puedes utilizar **PNG en ZIP** para guardar un icono por paquete visible en el perfil actual. El ZIP es privado y contiene los nombres de los paquetes. Su aplicación depende de las funciones de personalización del dispositivo. La vista previa no cambia por sí sola los iconos del sistema. En **Opciones → Aplicar fondo al sistema** puedes cambiar el fondo por separado.
## Actualizaciones desde GitHub

Instala Themes.apk y permite las notificaciones. La app consulta la última publicación estable de Eduarcito/themes al abrirse (como máximo una vez por hora en la comprobación automática) y solicita una revisión en segundo plano cada seis horas con conexión. Android puede retrasarla. Puedes consultar en **Opciones → Buscar actualizaciones** y administrar el permiso en **Avisos de actualizaciones**.

Al recibir el aviso, toca Descargar, abre Themes.apk desde el navegador y confirma la actualización en Android. Las consultas HTTPS no transmiten la lista de aplicaciones. GitHub recibe los datos de conexión habituales.

Para publicar una versión nueva, incrementa versionCode y versionName, conserva el identificador y la clave de firma y publica un release estable marcado como latest con etiqueta numérica como v0.4.0 y un adjunto llamado Themes.apk. Conserva la clave fuera de Git.

## Verificación

En emulador Android 17 se verificó la actualización desde 0.4, el permiso de carpeta, la segunda escritura sin duplicados, la apertura con un receptor de prueba y la lectura de los 26 iconos. Se verificó que el archivo carece de módulos de escritorio y bloqueo. La aplicación real de HONOR no está disponible en este emulador.

## Diseños

Navidad, Liquid Glass, Puntos, Cyberpunk, Sakura y Órbita. Los tres fondos ilustrados se generaron con IA y los glifos se adaptaron de [Lucide](LICENSE-lucide).

Las muestras del ZIP público ilustran los estilos originales. Los iconos exportados por la aplicación dependen de los gráficos que Android ofrece en tu teléfono.

![Muestras del paquete gráfico](preview.jpg)

## HONOR X8b con MagicOS 8.0

[HONOR Developers](https://developer.honor.com/en/doc/guides/100794) documenta el formato .hnt para temas. Su [guía internacional de pruebas](https://developer.honor.com/cn/kitdoc?category=content&docId=mobile1.md&kitId=11106&navigation=guides) menciona el X8 y el X8 5G pero no confirma el X8b. Este es el procedimiento para probar un paquete nativo.

1. Usa el archivo exportado o crea un proyecto con la [herramienta de HONOR](https://developer.honor.com/cn/docs/11106/guides/download), asigna los recursos a la plantilla y exporta un .hnt válido. Cambiar la extensión de un ZIP no genera un tema.
2. Actualizar Temas, iniciar sesión y conectar por USB con transferencia de archivos.
3. Copiar el .hnt desde la computadora a esta carpeta del almacenamiento interno si está disponible.

   Android/data/com.hihonor.android.thememanager/files/Download/Honor/Themes/

4. En Temas abrir **Yo → Mis descargas**, seleccionar el tema y probar **Aplicar**. Si la carpeta está restringida o el tema no aparece, la importación sigue sin verificarse. La guía describe una prueba, sin garantía de aplicación permanente.

La [función Personalizar](https://www.honor.com/co/support/content/es-us15876987/) de Temas 20.1.13.300 o posterior se refiere a recursos ya descargados. No confirma por sí sola la importación de temas externos. El APK genera el .hnt localmente.

## Compilación

En Windows con PowerShell 7.3+, JDK 21, Android SDK Platform 36.1 y Build Tools 36.0.0 en la ubicación predeterminada, ejecutar ./build.ps1 desde la raíz. Se usan los archivos existentes en packs. La firma se crea localmente en build y se debe conservar en privado para futuras actualizaciones. Una compilación con otra clave no actualiza la versión publicada.

Para regenerar los iconos, los tres fondos vectoriales y la vista previa con Node 22.14 o posterior, ejecutar npm ci y luego npm run build. Los otros tres fondos se conservan. La carpeta iconos contiene los primeros bocetos independientes.




