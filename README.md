# Themes 0.6 · Iconos completos para Android

[Descargar Themes.apk](https://github.com/Eduarcito/themes/releases/latest/download/Themes.apk) · [Recursos gráficos](https://github.com/Eduarcito/themes/releases/latest/download/Recursos.zip)

Themes funciona como editor y vista previa. No se registra como pantalla de inicio. Si vienes de la versión 0.3, puedes seleccionar Inicio de HONOR en las aplicaciones predeterminadas antes de actualizar. Atrás y Salir cierran la vista principal.

Elige el tema arriba a la izquierda. Cada icono se genera localmente a partir del gráfico real que Android proporciona para esa aplicación. Se transforma la paleta y se añaden detalles temáticos. No se generan iniciales. Si varias apps usan el mismo gráfico de origen podrían verse iguales. Toca el icono para ampliarlo.
## Aplicar en HONOR sin reorganizar el escritorio

1. Mantén Inicio de HONOR como pantalla predeterminada. Elige un estilo en Themes y toca **Aplicar en HONOR**.
2. Solo la primera vez, concede acceso a **HONOR/Themes** de la memoria interna. Si falta, crea la carpeta HONOR y, dentro, Themes. El archivo se genera en el teléfono e incluye los nombres de paquete de las aplicaciones visibles. No lo compartas públicamente.
3. Themes genera el paquete, lo guarda y compara el archivo con el original. Si Temas de HONOR expone su página de entrada compatible, la vuelve a abrir desde cero para que pueda detectar temas locales. Esto cierra las pantallas abiertas de Temas de HONOR, así que termina antes cualquier edición pendiente en esa app. En otros casos intenta abrir el archivo con Temas o abrir su portada.
4. Espera unos segundos y busca **Themes navidad** (o el estilo elegido) en **Yo → Personalizar → Iconos** o en **Mis descargas**. Confirma únicamente los iconos. Cancela si se propone reorganizar el inicio.
5. Si no aparece, regresa a Themes y toca **¿No aparece en Temas? Probar otro formato → Usar HWT**. Se guarda una variante con título terminado en **Classic**. Esta opción recuerda el formato elegido. Puedes volver a HNT en el mismo diálogo. El último guardado verificado solo confirma el archivo, no que HONOR lo haya importado.
6. Si sigue sin aparecer, [HONOR recomienda reiniciar el teléfono](https://www.honor.com/ru/support/content/ru-ru15829525/) y revisar Mis descargas. Si ninguno aparece, la importación pública puede no estar disponible en ese equipo. No borres los datos de Inicio.

La reapertura de la actividad de entrada se basa en [pruebas publicadas con otro dispositivo y MagicOS 11](https://github.com/tzii/magic-themer/blob/main/docs/RESEARCH.md). No existe confirmación de que MagicOS 8 en el X8b responda igual.
La aplicación recuerda la carpeta autorizada y reutiliza el archivo generado para cada estilo. En **Opciones → Carpeta de HONOR** puedes volver a elegirla. **Opciones → Exportar .hnt** conserva la exportación manual. El selector de Android restringe [Android/data](https://developer.android.com/training/data-storage/shared/documents-files).

Themes no cambia de lanzador, crea accesos ni escribe posiciones de aplicaciones, carpetas o widgets. Tampoco hace una copia de la distribución. La vista previa tiene su propio orden. Los dos paquetes experimentales incluyen iconos por paquete, imágenes de vista previa y metadatos. El HNT se declara como conjunto de iconos y el HWT utiliza metadatos de tema clásico sin añadir módulos del escritorio. La compatibilidad de la carpeta compartida y la apertura directa dependen de MagicOS y de la aplicación de HONOR. Se consultó la experiencia del proyecto [Magic Themer](https://github.com/tzii/magic-themer). No se ha confirmado la importación ni el resultado en el X8b.

## Otros Android

Desde Android 8 puedes utilizar **PNG en ZIP** para guardar un icono por paquete visible en el perfil actual. El ZIP es privado y contiene los nombres de los paquetes. Su aplicación depende de las funciones de personalización del dispositivo. La vista previa no cambia por sí sola los iconos del sistema. En **Opciones → Aplicar fondo al sistema** puedes cambiar el fondo por separado.
## Actualizaciones desde GitHub

Instala Themes.apk y permite las notificaciones. La app consulta la última publicación estable de Eduarcito/themes al abrirse (como máximo una vez por hora en la comprobación automática) y solicita una revisión en segundo plano cada seis horas con conexión. Android puede retrasarla. Puedes consultar en **Opciones → Buscar actualizaciones** y administrar el permiso en **Avisos de actualizaciones**.

Al recibir el aviso, toca Descargar, abre Themes.apk desde el navegador y confirma la actualización en Android. Las consultas HTTPS no transmiten la lista de aplicaciones. GitHub recibe los datos de conexión habituales.

Para publicar una versión nueva, incrementa versionCode y versionName, conserva el identificador y la clave de firma y publica un release estable marcado como latest con etiqueta numérica como v0.4.0 y un adjunto llamado Themes.apk. Conserva la clave fuera de Git.

## Verificación

En emulador Android 17 se verificaron la actualización desde 0.5, la generación y lectura de ambos archivos, la reutilización del permiso y el arranque de una actividad simulada. Ambos archivos contenían 26 PNG y ninguna configuración del escritorio. No se ha probado en el dispositivo físico.
## Diseños

Navidad, Liquid Glass, Puntos, Cyberpunk, Sakura y Órbita. Los tres fondos ilustrados se generaron con IA y los glifos se adaptaron de [Lucide](LICENSE-lucide).

Las muestras del ZIP público ilustran los estilos originales. Los iconos exportados por la aplicación dependen de los gráficos que Android ofrece en tu teléfono.

![Muestras del paquete gráfico](preview.jpg)

## Compilación

En Windows con PowerShell 7.3+, JDK 21, Android SDK Platform 36.1 y Build Tools 36.0.0 en la ubicación predeterminada, ejecutar ./build.ps1 desde la raíz. Se usan los archivos existentes en packs. La firma se crea localmente en build y se debe conservar en privado para futuras actualizaciones. Una compilación con otra clave no actualiza la versión publicada.

Para regenerar los iconos, los tres fondos vectoriales y la vista previa con Node 22.14 o posterior, ejecutar npm ci y luego npm run build. Los otros tres fondos se conservan. La carpeta iconos contiene los primeros bocetos independientes.





