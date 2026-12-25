// Guarda la app en el móvil para que abra rápido. Jugar necesita conexión.
// Al compilar, Gradle sustituye los dos valores siguientes (ver webApp/build.gradle.kts).
const VERSION = '5908844affe6';
const ARCHIVOS = ['./', '1e44fe7dc71b67b1aab8.wasm', '6c56c39d16176f79727d.wasm', 'apple-touch-icon.png', 'arranque.js', 'bingo.js', 'composeResources/bingo.recursos/font/outfit_negrita.ttf', 'composeResources/bingo.recursos/font/outfit_normal.ttf', 'composeResources/bingo.recursos/font/outfit_semi.ttf', 'icono-192.png', 'icono-512.png', 'index.html', 'manifest.webmanifest'];
const CACHE = 'bingo-' + VERSION;

self.addEventListener('install', (evento) => {
    // La versión nueva se usa la próxima vez que se abra la app: así no se corta una partida.
    evento.waitUntil(caches.open(CACHE).then((cache) => cache.addAll(ARCHIVOS.map((archivo) => new Request(archivo, { cache: 'reload' })))));
});

self.addEventListener('activate', (evento) => {
    evento.waitUntil((async () => {
        // Solo las versiones antiguas de esta app: el dominio puede tener otras webs.
        for (const clave of await caches.keys()) {
            if (clave.startsWith('bingo-') && clave !== CACHE) await caches.delete(clave);
        }
        await self.clients.claim();
    })());
});

self.addEventListener('fetch', (evento) => {
    if (evento.request.method !== 'GET' || !evento.request.url.startsWith(self.registration.scope)) return;
    // Al abrir la app se ignora lo que lleve la dirección detrás; las demás páginas (instalar.html) se sirven tal cual.
    const esLaApp = evento.request.mode === 'navigate' && new URL(evento.request.url).pathname === new URL(self.registration.scope).pathname;
    const buscado = esLaApp ? './' : evento.request;
    evento.respondWith(caches.open(CACHE)
        .then((cache) => cache.match(buscado, { ignoreVary: true }))
        .then((guardado) => guardado || fetch(evento.request)));
});
