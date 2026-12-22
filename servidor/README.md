# Servidor de las salas

Es una base de datos de Firebase (Realtime Database, plan gratuito Spark). No hay programa propio que mantener: los móviles hablan con ella directamente y [`reglas.json`](reglas.json) dice qué puede hacer cada uno.

## Crearlo

1. Entra en [console.firebase.google.com](https://console.firebase.google.com) y crea un proyecto nuevo, separado del de MarketList. Google Analytics no hace falta.
2. En **Authentication**, pulsa **Comenzar** y, en **Método de acceso**, activa **Anónimo**. No actives ningún otro.
3. En **Realtime Database**, pulsa **Crear base de datos**. Elige **Bélgica (europe-west1)** y el **modo bloqueado**.
4. En la pestaña **Reglas**, sustituye todo por el contenido de [`reglas.json`](reglas.json) y pulsa **Publicar**.
5. Copia dos datos en [`Configuracion.kt`](../movil/shared/src/commonMain/kotlin/bingo/red/Configuracion.kt):
   - `DIRECCION_SERVIDOR`: la dirección de la pestaña **Datos** (`https://….europe-west1.firebasedatabase.app`).
   - `CLAVE_API`: la **clave de API web**, en **Configuración del proyecto > General**. Si no aparece, registra una app web ahí mismo.
6. Comprueba que las reglas funcionan:

```
python servidor/probar_reglas.py
```

Los dos datos van dentro de la app y no son secretos: por eso pueden estar en GitHub. Lo que nunca se sube es una **cuenta de servicio** (un archivo `.json` con `private_key`). Esta app no la necesita.

## Qué protege las salas

- Cada móvil tiene una identidad anónima. No se guarda ningún correo ni contraseña.
- Solo el anfitrión saca números, da premios, quita jugadores y cierra la sala.
- Un número que ya ha salido no se puede repetir ni borrar hasta la siguiente partida.
- Hace falta el código para ver una sala. Nadie puede ver la lista de salas.
- A las 24 horas la sala deja de poder leerse.

Solo se guardan los nombres que escribe cada uno y la partida. Al cerrar la sala se borra todo.

## Mantenimiento

- Sin tarjeta asociada no puede haber cargos: si se pasa el límite gratuito, deja de responder hasta que se renueva.
- Si se cambia `reglas.json`, hay que volver a publicarlo en la consola y pasar la comprobación. GitHub no lo hace.
- Si el anfitrión no cierra la sala, sus datos se quedan guardados aunque nadie pueda leerlos. Para borrarlos: pestaña **Datos**, `salas`.
