# BinGO: diseño

Diseño del 22 de diciembre de 2026. Propuesta de la base aprobada por Raúl. Los estilos y las animaciones se añadieron después, en la versión 0.2.0.

## Qué se quiere y por qué

Un bingo para jugar en familia, cada uno con su móvil. Los cartones suelen ser de papel: lo importante es que los números salgan al azar y que todos los vean a la vez.

**Se busca**

- Crear una sala, unirse con un código y ver cada número en todos los móviles al momento.
- Que sea sencillo: sin cuentas, sin anuncios y con pocas pantallas.
- Que sea visual: animaciones y varios estilos.

**Queda fuera de la base**

- Sonido y voz. (La voz que canta los números se añadió en la versión 0.3.0.)
- Google Play, App Store y dinero o apuestas de cualquier tipo.

**Sería un fracaso si** se repitiera un número, si alguien que no es el anfitrión pudiera sacarlos, o si un móvil viera algo distinto a los demás.

## Opciones valoradas

| Opción | A favor | En contra |
|---|---|---|
| **Kotlin para Android y web, con Firebase (elegida)** | Un solo código, sin coste, sin servidor propio. Es la base de MarketList, ya probada | La versión web de Compose está en beta |
| Servidor propio | El servidor sacaría los números | Hay que pagarlo y mantenerlo |
| Jugar por wifi local | Sin Internet | No funciona desde la web del iPhone |

## Cómo se juega

1. **Inicio.** Se escribe el nombre y se crea una sala (números hasta el 99 o hasta el 90) o se entra con un código de 6 caracteres.
2. **Sala de espera.** Se ven el código y los jugadores. Cada uno elige jugar con cartón de papel o con uno de la app. El anfitrión puede añadir a quien no tiene móvil.
3. **Juego.** Se ven el último número, los anteriores y el tablero con huecos llenos y vacíos. Solo el anfitrión saca números y marca línea y bingo.
4. **Final.** Ganadores y su cartón. El anfitrión puede volver a la sala de espera con los mismos jugadores y reglas.

### Reglas

- Los números no se repiten en una partida.
- Hay una línea por partida. El anfitrión puede anularla si se equivoca.
- El bingo admite varios ganadores a la vez y termina la partida.
- El cartón de la app tiene 15 números en tres filas. Su número lo identifica: con el mismo número y las mismas reglas sale siempre el mismo cartón.
- El cartón de la app se marca a mano, como el de papel. Cuando alguien canta, todos ven la comprobación y el anfitrión decide. Solo él puede quitar un cante.
- El cartón no se puede cambiar con la partida en marcha.
- Si el anfitrión sale, se cierra la sala. Si solo pierde la conexión, puede volver.

## Cómo se construye

- `movil/shared`: reglas (`datos`), conexión (`red`) y pantallas (`ui`), comunes a Android y web.
- `movil/androidApp` y `movil/webApp`: lo mínimo para arrancar en cada sitio.
- `servidor`: reglas de seguridad de Firebase.

### Estilos

- Cada estilo de `ui/Estilos.kt` reúne colores, esquinas y dibujo del fondo. Para añadir uno se crea ahí y se apunta en la lista; una prueba comprueba que sus textos se lean bien.
- Se guarda en cada móvil y no se comparte con la sala.

### Animaciones

- **No pasan por el servidor.** Cada móvil compara la sala de antes con la de ahora (`datos/Sucesos.kt`) y deduce qué ha pasado: si un cante desaparece sin premio, no era correcto.
- **Solo adornan.** Nunca bloquean los botones ni retrasan el juego: si sale otra bola a mitad de un vuelo, la anterior se coloca al momento.
- Al entrar en una sala empezada no se repite lo que ya ha pasado.
- Se pueden quitar en el selector de estilo. No hay destellos.

### Voz

- Cada móvil dice el número con la voz del sistema, sin archivos de audio ni servidor.
- Si no se ha tocado el ajuste, solo suena el del anfitrión, para que no se pisen varios en la misma mesa.
- Al entrar en una sala empezada no se canta lo que ya salió.

### Datos de una sala

```
salas/<código>/
  info/       anfitrion, creadaEn, maximo, partida, estado
  jugadores/  <id>: nombre, entrada, carton, aMano
  bolas/      n42: momento en que salió
  cantes/     <id>: linea | bingo
  premios/    linea, bingo/<id>
```

El número es la clave de cada bola (`n42`), así que la base de datos no puede guardar dos iguales. El orden lo da la hora del servidor.

## Seguridad

- **Identidad anónima** de Firebase para cada móvil. No se piden correo ni contraseña.
- **Las reglas del servidor** comprueban quién es el anfitrión: no basta con esconder los botones.
- **Azar seguro** del sistema para los números y los códigos.
- **Caducidad:** una sala deja de poder leerse a las 24 horas.
- **La web** solo puede ejecutar su propio código y hablar con Firebase (CSP).
- **Android:** sin copias de seguridad de la identidad y solo conexiones cifradas.

**Límites conocidos.** Los números los saca el móvil del anfitrión: alguien que modificara la app podría elegirlos. Quien tenga el código puede entrar, y el anfitrión puede echarlo. Para un juego familiar sin dinero es suficiente.
