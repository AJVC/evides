# EviDes: evidencias de despacho

App móvil para registrar y organizar las fotos y videos de evidencia de cada contenedor que sale de una planta, organizados por número de CI (control interno), con ubicación en mapa y filtros de búsqueda.

## Integrantes

Allen Vargas Cousin (proyecto individual)

## Cómo funciona

1. El usuario escribe solo el número del CI (el prefijo "CI-" ya viene puesto).
2. Si el CI no existe, la app pregunta si se desea crear la carpeta y, al confirmar, la crea en la base de datos local y empieza a guardar ahí las evidencias.
3. Si el CI ya existe (aunque sea de días atrás), la app pregunta si se desea abrir esa carpeta para agregar más fotos o videos, sin crear una nueva.
4. La creación, consulta, edición y eliminación de evidencias se hace a nivel interno de la app, con base de datos local (Room), sin conexión a servidores externos.

## Video de demostración

[Ver video de demostración](https://drive.google.com/file/d/13ukzWqD_i9OJ1Av-fbchG3OJ5568gmst/view?usp=drive_link)

## Funcionalidades implementadas

- CRUD completo de evidencias en una actividad (crear, ver, editar y eliminar).
- Diálogos Sí/No para confirmar la actualización y la eliminación.
- Búsqueda de notas en modo edición, con filtrado mientras se escribe.
- Base de datos con Room: los datos persisten al cerrar la app.
- Captura de fotos y videos con la cámara; los archivos se guardan en el almacenamiento interno.
- Miniaturas, vista grande de la foto y reproducción del video.
- Filtros por tipo (Todos, Fotos, Videos) con contador de evidencias.
- Reemplazo de foto con confirmación Sí/No.
- Al eliminar una evidencia también se borra su archivo.
- Textos en inglés y español.
- Nuevo ícono de la app.

## Funcionalidades pendientes

- Mapa con los lugares donde se tomaron las evidencias (GPS).
- Reemplazar videos.
- Filtro por fecha.
- Envío automático a una unidad compartida (FSx) para almacenamiento a largo plazo.

PEGAR_AQUI_LA_SECCION_MOCKUPS

## Visión a futuro (tentativa)

En una versión posterior, las evidencias se enviarían automáticamente a una unidad compartida (FSx), con una carpeta por CI, cuando el curso avance a ese nivel.

## Avance semanal

- Semana 1: definición de la idea, mockups de las 6 pantallas y protección de la rama main.
- Semana 6: CRUD de evidencias con base de datos Room, captura de fotos y videos, filtros por tipo, búsqueda en vivo y video de demostración.

## Mockups

Diseñados con Material Design 3 para Android (Android Studio). Los CI y las evidencias que se muestran son datos de ejemplo.

| 1. Inicio | 2. CI ya existe | 3. Carpeta del CI |
|---|---|---|
| <img src="mockups/1Inicio.png" width="220"> | <img src="mockups/2DialogoCI.png" width="220"> | <img src="mockups/3CarpetadelCI.png" width="220"> |

| 4. Agregar evidencia | 5. Mapa | 6. Confirmar eliminar |
|---|---|---|
| <img src="mockups/4Agregarevidencia.png" width="220"> | <img src="mockups/5Mapadeevidencias.png" width="220"> | <img src="mockups/6Confirmareliminar.png" width="220"> |
