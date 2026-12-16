# Themes 0.4 · Iconos completos para Android

[Descargar Themes.apk](https://github.com/Eduarcito/themes/releases/latest/download/Themes.apk) · [Recursos gráficos](https://github.com/Eduarcito/themes/releases/latest/download/Recursos.zip)

Themes funciona como editor y vista previa. No se registra como pantalla de inicio. Si vienes de la versión 0.3, puedes seleccionar Inicio de HONOR en las aplicaciones predeterminadas antes de actualizar. Atrás y Salir cierran la vista principal.

Elige el tema arriba a la izquierda. Cada icono se genera localmente a partir del gráfico real que Android proporciona para esa aplicación. Se transforma la paleta y se añaden detalles temáticos. No se generan iniciales. Si varias apps usan el mismo gráfico de origen podrían verse iguales. Toca el icono para ampliarlo.
## Conservar el inicio de HONOR

1. Instala el APK y abre Themes. Si usabas Themes como inicio, vuelve al original desde Opciones → Ajustes de inicio de Android → Inicio de HONOR.
2. Elige un estilo y toca **Exportar HONOR → Guardar .hnt**. Guarda en Honor/Themes si está disponible o en Descargas. El archivo contiene nombres de paquetes instalados en tu perfil y se genera en el dispositivo. Mantenlo privado.
3. Busca el conjunto en la aplicación de HONOR, en **Temas → Yo → Personalizar → Iconos** o **Mis descargas**. Si aparece, selecciona el conjunto y pulsa Aplicar.
4. Si no aparece, prueba la ruta USB de la sección técnica. Si Temas no lo reconoce, no hay garantía de importación local. No hace falta cambiar el inicio para intentar la exportación.

El exportador experimental crea un paquete de iconos con un archivo interno icons, metadatos y previsualizaciones. Se consultó el formato de archivos de [Magic Themer](https://github.com/tzii/magic-themer). No es un tema de tienda certificado. Cada versión de Temas decide si lo acepta y qué aplicaciones personaliza.

## Otros Android

Desde Android 8 puedes utilizar **PNG en ZIP** para guardar un icono por paquete visible en el perfil actual. El ZIP es privado y contiene los nombres de los paquetes. Su aplicación depende de las funciones de personalización del dispositivo. La vista previa no cambia por sí sola los iconos del sistema. En **Opciones → Aplicar fondo al sistema** puedes cambiar el fondo por separado.
## Actualizaciones desde GitHub

Instala Themes.apk y permite las notificaciones. La app consulta la última publicación estable de Eduarcito/themes al abrirse (como máximo una vez por hora en la comprobación automática) y solicita una revisión en segundo plano cada seis horas con conexión. Android puede retrasarla. Puedes consultar en **Opciones → Buscar actualizaciones** y administrar el permiso en **Avisos de actualizaciones**.

Al recibir el aviso, toca Descargar, abre Themes.apk desde el navegador y confirma la actualización en Android. Las consultas HTTPS no transmiten la lista de aplicaciones. GitHub recibe los datos de conexión habituales.

Para publicar una versión nueva, incrementa versionCode y versionName, conserva el identificador y la clave de firma y publica un release estable marcado como latest con etiqueta numérica como v0.4.0 y un adjunto llamado Themes.apk. Conserva la clave fuera de Git.

## Verificación

En emulador Android 17 se actualizó desde la versión 0.3 configurada como inicio. Se verificó la vuelta a Pixel Launcher, la salida con Atrás y Salir y la coincidencia de los 26 PNG exportados en ZIP y HNT. Queda pendiente probar la importación en un HONOR físico.
## Diseños

Navidad, Liquid Glass, Puntos, Cyberpunk, Sakura y Órbita. Los tres fondos ilustrados se generaron con IA y los glifos se adaptaron de [Lucide](LICENSE-lucide).

Las muestras del ZIP público ilustran los estilos originales. Los iconos exportados por la aplicación dependen de los gráficos que Android ofrece en tu teléfono.

![Muestras del paquete gráfico](preview.jpg)

## HONOR X8b con MagicOS 8.0

[HONOR Developers](https://developer.honor.com/en/doc/guides/100794) documenta el formato .hnt para temas. Su [guía internacional de pruebas](https://developer.honor.com/cn/kitdoc?category=content&docId=mobile1.md&kitId=11106&navigation=guides) menciona el X8 y el X8 5G pero no confirma el X8b. Este es el procedimiento para probar un paquete nativo.

1. Crear un proyecto con la [herramienta de HONOR](https://developer.honor.com/cn/docs/11106/guides/download), asignar los recursos a la plantilla y exportar un .hnt válido. Cambiar la extensión de un ZIP no genera un tema.
2. Actualizar Temas, iniciar sesión y conectar por USB con transferencia de archivos.
3. Copiar el .hnt desde la computadora a esta carpeta del almacenamiento interno si está disponible.

   Android/data/com.hihonor.android.thememanager/files/Download/Honor/Themes/

4. En Temas abrir **Yo → Mis descargas**, seleccionar el tema y probar **Aplicar**. Si la carpeta está restringida o el tema no aparece, la importación sigue sin verificarse. La guía describe una prueba, sin garantía de aplicación permanente.

La [función Personalizar](https://www.honor.com/co/support/content/es-us15876987/) de Temas 20.1.13.300 o posterior se refiere a recursos ya descargados. No confirma por sí sola la importación de temas externos. El APK genera el .hnt localmente.

## Compilación

En Windows con PowerShell 7.3+, JDK 21, Android SDK Platform 36.1 y Build Tools 36.0.0 en la ubicación predeterminada, ejecutar ./build.ps1 desde la raíz. Se usan los archivos existentes en packs. La firma se crea localmente en build y se debe conservar en privado para futuras actualizaciones. Una compilación con otra clave no actualiza la versión publicada.

Para regenerar los iconos, los tres fondos vectoriales y la vista previa con Node 22.14 o posterior, ejecutar npm ci y luego npm run build. Los otros tres fondos se conservan. La carpeta iconos contiene los primeros bocetos independientes.



