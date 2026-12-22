"""Comprueba las reglas de seguridad contra el proyecto de Firebase de verdad.

    python servidor/probar_reglas.py

Crea dos usuarios anónimos y una sala de prueba, intenta hacer trampas y lo borra todo al terminar.
Hace falta haber publicado reglas.json y rellenado Configuracion.kt. No necesita instalar nada.
"""
import json
import random
import re
import urllib.error
import urllib.request
from pathlib import Path

CONFIGURACION = Path(__file__).parent.parent / "movil/shared/src/commonMain/kotlin/bingo/red/Configuracion.kt"
AHORA = {".sv": "timestamp"}
LETRAS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
fallos = 0


def dato(nombre):
    return re.search(rf'{nombre} = "(.*)"', CONFIGURACION.read_text(encoding="utf-8")).group(1)


SERVIDOR, CLAVE = dato("DIRECCION_SERVIDOR").rstrip("/"), dato("CLAVE_API")


def pedir(metodo, url, cuerpo=None):
    """Devuelve (código de respuesta, contenido)."""
    datos = None if cuerpo is None else json.dumps(cuerpo).encode()
    peticion = urllib.request.Request(url, datos, {"Content-Type": "application/json"}, method=metodo)
    try:
        with urllib.request.urlopen(peticion, timeout=15) as respuesta:
            return respuesta.status, json.loads(respuesta.read() or "null")
    except urllib.error.HTTPError as error:
        return error.code, error.read().decode()


def usuario():
    codigo, r = pedir("POST", f"https://identitytoolkit.googleapis.com/v1/accounts:signUp?key={CLAVE}", {"returnSecureToken": True})
    if codigo != 200:
        raise SystemExit(f"No se puede crear un usuario anónimo. ¿Está activado en Authentication?\n{r}")
    return r["localId"], r["idToken"]


def probar(texto, permitido, metodo, permiso, ruta, cuerpo=None):
    global fallos
    codigo, _ = pedir(metodo, f"{SERVIDOR}/{ruta}.json" + (f"?auth={permiso}" if permiso else ""), cuerpo)
    bien = (codigo == 200) if permitido else (codigo in (400, 401, 403))
    fallos += not bien
    print(f"{'bien ' if bien else 'FALLO'}  {'puede   ' if permitido else 'no puede'}  {texto}" + ("" if bien else f"  (respuesta {codigo})"))


def sala_nueva(anfitrion, maximo=90):
    return {
        "info": {"anfitrion": anfitrion, "creadaEn": AHORA, "maximo": maximo, "partida": 1, "estado": "espera"},
        "jugadores": {anfitrion: {"nombre": "Ana", "entrada": AHORA}},
    }


def main():
    if not SERVIDOR or not CLAVE:
        raise SystemExit("Faltan DIRECCION_SERVIDOR y CLAVE_API en Configuracion.kt")
    ana, permiso_ana = usuario()
    luis, permiso_luis = usuario()
    sala = "salas/" + "".join(random.SystemRandom().choice(LETRAS) for _ in range(6))

    def a(texto, permitido, metodo, ruta="", cuerpo=None):
        probar("Anfitrión: " + texto, permitido, metodo, permiso_ana, sala + ruta, cuerpo)

    def j(texto, permitido, metodo, ruta="", cuerpo=None):
        probar("Jugador: " + texto, permitido, metodo, permiso_luis, sala + ruta, cuerpo)

    try:
        probar("Sin identidad: crear una sala", False, "PUT", None, sala, sala_nueva(ana))
        j("crear una sala a nombre de otro", False, "PUT", "", sala_nueva(ana))
        a("crear una sala con otro máximo", False, "PUT", "", sala_nueva(ana, 1000))
        a("crear la sala", True, "PUT", "", sala_nueva(ana))
        probar("Sin identidad: ver la sala", False, "GET", None, sala)
        probar("Ver la lista de salas", False, "GET", permiso_luis, "salas")
        probar("Ver toda la base de datos", False, "GET", permiso_ana, "")
        j("quedarse con una sala ocupada", False, "PUT", "", sala_nueva(luis))
        j("ver la sala con el código", True, "GET")
        j("unirse", True, "PATCH", "", {f"jugadores/{luis}/nombre": "Luis", f"jugadores/{luis}/entrada": AHORA})
        j("poner un nombre larguísimo", False, "PUT", f"/jugadores/{luis}/nombre", "x" * 21)
        j("cambiar el nombre de otro", False, "PUT", f"/jugadores/{ana}/nombre", "Tonta")
        j("añadir jugadores", False, "PUT", "/jugadores/otro", {"nombre": "Otro", "entrada": AHORA})
        a("añadir a alguien sin móvil", True, "PUT", "/jugadores/mano-1", {"nombre": "Abuela", "entrada": AHORA, "aMano": True})
        j("elegir cartón antes de empezar", True, "PUT", f"/jugadores/{luis}/carton", 7)
        j("elegir un cartón que no existe", False, "PUT", f"/jugadores/{luis}/carton", 1.5)
        j("empezar la partida", False, "PATCH", "", {"info/estado": "jugando"})
        j("hacerse anfitrión", False, "PUT", "/info/anfitrion", luis)
        a("sacar un número sin haber empezado", False, "PUT", "/bolas/n5", AHORA)
        a("empezar la partida", True, "PATCH", "", {"info/estado": "jugando"})
        a("sacar un número", True, "PUT", "/bolas/n42", AHORA)
        a("repetir un número", False, "PUT", "/bolas/n42", AHORA)
        a("borrar un número", False, "DELETE", "/bolas/n42")
        a("borrarlos todos a mitad de partida", False, "DELETE", "/bolas")
        a("sacar el 91 jugando hasta el 90", False, "PUT", "/bolas/n91", AHORA)
        a("sacar el 90 jugando hasta el 90", True, "PUT", "/bolas/n90", AHORA)
        a("falsear la hora de un número", False, "PUT", "/bolas/n6", 1)
        j("sacar un número", False, "PUT", "/bolas/n7", AHORA)
        j("cambiar de cartón durante la partida", False, "PUT", f"/jugadores/{luis}/carton", 8)
        j("cantar línea", True, "PUT", f"/cantes/{luis}", "linea")
        j("cantar por otro", False, "PUT", f"/cantes/{ana}", "bingo")
        j("darse el premio", False, "PUT", f"/premios/bingo/{luis}", {"nombre": "Luis", "carton": "7"})
        a("dar la línea", True, "PATCH", "", {"premios/linea": {"jugador": luis, "nombre": "Luis"}, f"cantes/{luis}": None})
        a("dar el bingo", True, "PATCH", "", {f"premios/bingo/{luis}": {"nombre": "Luis", "carton": "7"}, "info/estado": "terminada", "cantes": None})
        j("empezar otra partida", False, "PATCH", "", {"info/estado": "espera", "info/partida": 2, "bolas": None})
        a("empezar otra partida", True, "PATCH", "", {"info/estado": "espera", "info/partida": 2, "bolas": None, "premios": None, "cantes": None})
        a("guardar cosas que no son del juego", False, "PUT", "/otra", "hola")
        j("cerrar la sala", False, "DELETE")
        j("salir de la sala", True, "DELETE", f"/jugadores/{luis}")
        a("cerrar la sala", True, "DELETE")
    finally:
        pedir("DELETE", f"{SERVIDOR}/{sala}.json?auth={permiso_ana}")
        for permiso in (permiso_ana, permiso_luis):
            pedir("POST", f"https://identitytoolkit.googleapis.com/v1/accounts:delete?key={CLAVE}", {"idToken": permiso})

    print("\nTodo correcto." if fallos == 0 else f"\n{fallos} comprobaciones han fallado. No publiques la app hasta arreglarlo.")
    raise SystemExit(fallos != 0)


if __name__ == "__main__":
    main()
