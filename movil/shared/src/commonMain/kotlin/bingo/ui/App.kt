package bingo.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bingo.datos.Estado
import bingo.datos.Jugador
import bingo.red.Mesa
import kotlinx.coroutines.launch

private const val PAGINA_INSTALAR = "https://raulguiraod.github.io/BinGO/instalar.html"

/**
 * La pantalla que se ve depende solo del estado de la sala, así todos los móviles cambian a la vez.
 * [pintarBarras] ajusta lo que rodea a la app: la barra de la hora en Android y el navegador en la web.
 * [decir] lee un texto en voz alta.
 * [compartir] abre el menú de compartir del móvil. [mantenerEncendida] evita que se apague durante la partida.
 */
@Composable
fun App(mesa: Mesa, decir: (String) -> Unit, compartir: (String) -> Unit, mantenerEncendida: (Boolean) -> Unit, pintarBarras: (Estilo) -> Unit) {
    val estado by mesa.estado.collectAsState()
    val alcance = rememberCoroutineScope()
    val avisos = remember { SnackbarHostState() }
    val sala = estado.sala
    val elegido = estiloDe(estado.estilo)
    var eligiendoEstilo by remember { mutableStateOf(false) }
    var saliendo by remember { mutableStateOf(false) }
    var quitando by remember { mutableStateOf<Jugador?>(null) }

    fun hacer(accion: suspend Mesa.() -> Unit) {
        alcance.launch { mesa.accion() }
    }

    LaunchedEffect(estado.aviso) {
        estado.aviso?.let {
            avisos.showSnackbar(it)
            mesa.avisoVisto()
        }
    }
    val enSala = estado.codigo != null
    LaunchedEffect(enSala) { mantenerEncendida(enSala) }
    LaunchedEffect(elegido) { pintarBarras(elegido) }

    TemaBingo(elegido, estado.animaciones) {
        Fondo {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    Cabecera(estado.codigo, sala != null && !estado.conectada, { eligiendoEstilo = true }) { saliendo = true }
                },
                snackbarHost = { SnackbarHost(avisos) { Snackbar(it, shape = esquinas, containerColor = estilo.aviso, contentColor = estilo.sobreAviso) } },
            ) { margen ->
                // Cada pantalla guarda el último estado con el que se vio, para poder irse sin quedarse en blanco.
                AnimatedContent(
                    estado,
                    Modifier.fillMaxSize().padding(margen).consumeWindowInsets(margen),
                    transitionSpec = {
                        if (!estado.animaciones) EnterTransition.None togetherWith ExitTransition.None
                        else (fadeIn(tween(300)) + scaleIn(tween(300), 0.92f)) togetherWith (fadeOut(tween(200)) + scaleOut(tween(200), 1.06f))
                    },
                    contentKey = { if (it.codigo == null) "inicio" else it.sala?.estado?.name ?: "entrando" },
                ) { estado ->
                    val sala = estado.sala
                    when {
                        estado.codigo == null -> PantallaInicio(
                            estado.nombre, estado.ocupado,
                            crear = { nombre, maximo -> hacer { crearSala(nombre, maximo) } },
                            unirse = { codigo, nombre -> hacer { unirse(codigo, nombre) } },
                        )
                        sala == null -> Column(
                            Modifier.fillMaxSize(), Arrangement.spacedBy(16.dp, Alignment.CenterVertically), Alignment.CenterHorizontally,
                        ) {
                            CircularProgressIndicator(color = estilo.sobreFondo)
                            Text("Entrando en la sala…", color = estilo.sobreFondo)
                        }
                        sala.estado == Estado.ESPERA -> PantallaEspera(
                            estado, sala,
                            compartir = { compartir("Juega conmigo a BinGO. Código de la sala: ${sala.codigo}\n$PAGINA_INSTALAR") },
                            empezar = { hacer { empezar() } },
                            elegirCarton = { hacer { elegirCarton(it) } },
                            anadirJugador = { hacer { anadirJugador(it) } },
                            quitarJugador = { quitando = it },
                        )
                        sala.estado == Estado.JUGANDO -> PantallaJuego(
                            estado, sala,
                            sacarNumero = { hacer { sacarNumero() } },
                            darLinea = { hacer { darLinea(it) } },
                            anularLinea = { hacer { anularLinea() } },
                            darBingo = { hacer { darBingo(it) } },
                            cantar = { hacer { cantar(it) } },
                            descartar = { hacer { descartarCante(it) } },
                            marcar = mesa::marcar,
                        )
                        else -> PantallaFinal(estado, sala) { hacer { otraPartida() } }
                    }
                }
            }
            Anuncios(sala)
            VozDeLasBolas(sala, estado.sonido, decir)
        }

        if (eligiendoEstilo) {
            SelectorEstilo(elegido, estado.animaciones, estado.sonido, mesa::cambiarAspecto, mesa::cambiarSonido) { eligiendoEstilo = false }
        }
        if (saliendo && enSala) {
            Confirmacion(
                "¿Salir de la sala?",
                if (estado.soyAnfitrion) "Eres el anfitrión: la sala se cerrará para todos." else "Podrás volver con el mismo código.",
                "Salir", { hacer { salir() } },
            ) { saliendo = false }
        }
        quitando?.let { jugador ->
            Confirmacion("¿Quitar a ${jugador.nombre}?", "Dejará de estar en la sala.", "Quitar", { hacer { quitarJugador(jugador.id) } }) { quitando = null }
        }
    }
}

@Composable
private fun Cabecera(codigo: String?, sinConexion: Boolean, elegirEstilo: () -> Unit, salir: () -> Unit) {
    Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp, 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(if (codigo != null) "Sala $codigo" else "", Modifier.weight(1f), color = estilo.sobreFondo, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            BotonSecundario("Estilo", sobreFondo = true, alPulsar = elegirEstilo)
            if (codigo != null) BotonSecundario("Salir", sobreFondo = true, alPulsar = salir)
        }
        if (sinConexion) {
            Surface(Modifier.fillMaxWidth(), color = estilo.aviso, contentColor = estilo.sobreAviso) {
                Text("Sin conexión. Volviendo a conectar…", Modifier.padding(16.dp, 8.dp))
            }
        }
    }
}
