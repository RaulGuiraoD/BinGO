# BinGO

**El bingo de la familia, cada uno desde su móvil.** Una persona crea la sala y saca los números; los demás se unen con un código y los ven a la vez. Con vuestros cartones de papel o con los de la app. Gratis, sin registro y sin anuncios.

[![App móvil](https://github.com/RaulGuiraoD/BinGO/actions/workflows/movil.yml/badge.svg?branch=main)](https://github.com/RaulGuiraoD/BinGO/actions/workflows/movil.yml)

## Pruébala

| | |
|---|---|
| **Sin instalar nada** | [Ábrela en el navegador](https://raulguiraod.github.io/BinGO/) |
| **Android** (8 o posterior) | [Descarga el APK](https://github.com/RaulGuiraoD/BinGO/releases/latest/download/BinGO.apk) |
| **iPhone** (iOS 18.2 o posterior) | [Ábrela en Safari](https://raulguiraod.github.io/BinGO/) y elige Compartir > Añadir a pantalla de inicio |

Para compartirla, envía la [página de instalación](https://raulguiraod.github.io/BinGO/instalar.html), que explica los pasos según el móvil.

### Cómo se juega

1. El anfitrión escribe su nombre, elige números hasta el 99 o hasta el 90 y pulsa **Crear sala**.
2. Los demás entran con el código de 6 caracteres.
3. El anfitrión pulsa **Sacar número**. El tablero enseña los que han salido y los que faltan.
4. Cuando alguien canta, todos ven cómo se comprueba su cartón y el anfitrión decide si es correcto.
5. **Jugar otra vez** repite con los mismos jugadores y reglas. Si el anfitrión sale, se cierra la sala.

## Qué hace

- **Números al azar y sin repetir.** El servidor rechaza un número que ya ha salido.
- **Todos a la vez.** Cada número aparece en todos los móviles al momento.
- **Cartones de papel o de la app.** Los de la app se marcan tocando, y al cantar se comprueban solos.
- **También para quien no tiene móvil.** El anfitrión lo añade a mano y puede ganar como los demás.
- **Cinco estilos.** Clásico, Navidad, Verbena, Neón y Papel. Cada móvil elige el suyo.
- **Con voz.** El móvil del anfitrión canta cada número. Se puede activar o quitar en cada móvil.
- **Animada.** La bola cae y vuela al tablero, los cartones se comprueban número a número y hay confeti para quien gana. Se puede quitar.
- **Si se corta la conexión,** se vuelve a la misma partida.

## Cómo está hecha

| Parte | Tecnología |
|---|---|
| Lenguaje e interfaz | Kotlin y Compose Multiplatform |
| Android | App nativa, distribuida como APK firmado |
| iPhone y navegador | Kotlin/Wasm, como web instalable |
| Salas | Firebase Realtime Database, por su API REST y avisos en directo (SSE) |
| Integración continua | GitHub Actions: pruebas, compilación y publicación |

Algunas decisiones:

- **Las reglas están separadas de las pantallas.** Son funciones puras y se prueban sin móvil.
- **La seguridad está en el servidor.** Cada móvil tiene una identidad anónima y solo el anfitrión puede sacar números, aunque alguien modifique la app.
- **Los estilos están en un solo archivo,** para poder añadir más sin tocar las pantallas.

El razonamiento completo está en el [documento de diseño](docs/diseno.md).

## Estructura

| Carpeta | Contenido |
|---|---|
| [`movil/`](movil) | La app. Cómo compilarla y publicarla, en su [README](movil/README.md) |
| [`servidor/`](servidor) | Reglas de seguridad de las salas y cómo crear la base de datos |
| [`docs/`](docs) | Diseño |

## Autor

Raúl Guirao Díaz, [@RaulGuiraoD](https://github.com/RaulGuiraoD)

Letra [Outfit](https://github.com/Outfitio/Outfit-Fonts) (SIL OFL 1.1).
