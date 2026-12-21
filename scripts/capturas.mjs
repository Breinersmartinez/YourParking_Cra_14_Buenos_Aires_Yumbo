// Capturas de la app a 360 px (emulando un celular) y en escritorio, sobre el entorno de scripts/entorno-prueba.sh.
// Habla con Chrome por el protocolo de DevTools, sin dependencias. Las imágenes quedan fuera del repositorio.
//
// Uso: node scripts/capturas.mjs [--operador] [--claro] [/ruta ...]
//   Sin rutas, toma las pantallas principales. CAPTURAS_DIR cambia la carpeta (~/yourparking-capturas)
//   y CHROME el ejecutable.
import { spawn } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const APP = 'http://localhost:4200/#';
const PANTALLAS = [
  { nombre: '360', width: 360, height: 740, mobile: true },
  { nombre: 'escritorio', width: 1280, height: 800, mobile: false },
];

const argumentos = process.argv.slice(2);
const operador = argumentos.includes('--operador');
const claro = argumentos.includes('--claro');
let rutas = argumentos.filter((a) => !a.startsWith('--'));
if (!rutas.length) {
  rutas = [
    '/', '/login', '/admin/clientes', '/admin/clientes/nuevo', '/admin/usuarios', '/admin/tarifas', '/admin/configuracion',
  ];
}

const raiz = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const marca = new Date().toLocaleString('sv-SE').replace(/[: ]/g, '-');
const destino = path.resolve(process.env.CAPTURAS_DIR ?? path.join(os.homedir(), 'yourparking-capturas'), marca);
const desdeRaiz = path.relative(raiz, destino);
if (!desdeRaiz.startsWith('..') && !path.isAbsolute(desdeRaiz)) {
  console.error('Las capturas van fuera del repositorio: cambia CAPTURAS_DIR.');
  process.exit(1);
}

const perfil = fs.mkdtempSync(path.join(os.tmpdir(), 'yourparking-chrome-'));
const chrome = spawn(
  process.env.CHROME ?? 'google-chrome',
  ['--headless=new', '--remote-debugging-pipe', '--no-first-run', '--hide-scrollbars', `--user-data-dir=${perfil}`],
  // Con --remote-debugging-pipe, Chrome lee órdenes en el descriptor 3 y responde en el 4.
  { stdio: ['ignore', 'ignore', 'ignore', 'pipe', 'pipe'] },
);

const esperando = new Map();
const peticiones = new Set();
const consola = [];
let ultimoId = 0;
let resto = '';

function recibir(texto) {
  const { id, result, error, method, params } = JSON.parse(texto);
  if (id) {
    const { resolve, reject } = esperando.get(id);
    esperando.delete(id);
    if (error) reject(new Error(error.message));
    else resolve(result);
  } else if (method === 'Network.requestWillBeSent') {
    peticiones.add(params.requestId);
  } else if (method === 'Network.loadingFinished' || method === 'Network.loadingFailed') {
    peticiones.delete(params.requestId);
  } else if (method === 'Runtime.exceptionThrown') {
    consola.push(params.exceptionDetails.exception?.description?.split('\n')[0]);
  } else if (method === 'Runtime.consoleAPICalled' && ['error', 'warning'].includes(params.type)) {
    consola.push(params.args.map((a) => a.value ?? a.description?.split('\n')[0]).join(' '));
  } else if (method === 'Log.entryAdded' && params.entry.level === 'error') {
    consola.push(`${params.entry.text} ${params.entry.url ?? ''}`);
  }
}

chrome.stdio[4].setEncoding('utf8').on('data', (trozo) => {
  const mensajes = (resto + trozo).split('\0');
  resto = mensajes.pop();
  mensajes.forEach(recibir);
});
chrome.on('error', (e) => {
  console.error(`No se pudo abrir Chrome: ${e.message}`);
  process.exit(1);
});
chrome.on('exit', () => esperando.forEach(({ reject }) => reject(new Error('Chrome se cerró.'))));

function enviar(method, params = {}, sessionId) {
  return new Promise((resolve, reject) => {
    esperando.set(++ultimoId, { resolve, reject });
    chrome.stdio[3].write(JSON.stringify({ id: ultimoId, method, params, sessionId }) + '\0');
  });
}

const pausa = (ms) => new Promise((r) => setTimeout(r, ms));
let sesion;
const pagina = (method, params) => enviar(method, params, sesion);

async function evaluar(expression) {
  const r = await pagina('Runtime.evaluate', { expression, returnByValue: true });
  if (r.exceptionDetails) throw new Error(r.exceptionDetails.exception?.description ?? expression);
  return r.result.value;
}

// Lista: medio segundo con la ruta pintada, sin peticiones pendientes ni esqueletos de carga de shared/ui.
// La red sola no basta: recién levantado, ng serve deja huecos antes de que la app pida sus datos.
async function reposo() {
  const cargando = `!document.querySelector('router-outlet + *') || !!document.querySelector('.animate-pulse')`;
  let quieta = 0;
  for (let i = 0; i < 100 && quieta < 5; i++) {
    await pausa(100);
    quieta = peticiones.size || (await evaluar(cargando)) ? 0 : quieta + 1;
  }
  return quieta === 5;
}

async function abrir(ruta) {
  // Pasar por about:blank obliga a cargar de nuevo: con rutas en el hash, navegar no recarga la app.
  await pagina('Page.navigate', { url: 'about:blank' });
  peticiones.clear();
  await pagina('Page.navigate', { url: APP + ruta });
  return reposo();
}

async function emular({ width, height, mobile }) {
  await pagina('Emulation.setDeviceMetricsOverride', { width, height, mobile, deviceScaleFactor: 1 });
  await pagina('Emulation.setTouchEmulationEnabled', { enabled: mobile });
}

async function capturar(ruta, pantalla) {
  await emular(pantalla);
  consola.length = 0;
  const lista = await abrir(ruta);
  await pausa(500);
  const { cssContentSize } = await pagina('Page.getLayoutMetrics');
  const { data } = await pagina('Page.captureScreenshot', {
    format: 'png',
    captureBeyondViewport: true,
    clip: { x: 0, y: 0, width: pantalla.width, height: Math.max(pantalla.height, cssContentSize.height), scale: 1 },
  });
  const nombre = [pantalla.nombre, ruta.slice(1).replaceAll('/', '-') || 'inicio', operador && 'operador', claro && 'claro']
    .filter(Boolean)
    .join('-');
  fs.writeFileSync(path.join(destino, `${nombre}.png`), Buffer.from(data, 'base64'));

  const ancho = await evaluar('document.documentElement.scrollWidth');
  const actual = await evaluar('location.hash.slice(1)');
  console.log(
    nombre +
      (lista ? '' : ' · seguía cargando') +
      (ancho > pantalla.width ? ` · DESBORDE: ${ancho} px de ancho` : '') +
      (actual !== ruta ? ` · quedó en ${actual || '/'}` : ''),
  );
  [...new Set(consola)].forEach((linea) => console.log(`    consola: ${linea}`));
}

async function entrar() {
  const archivo = path.join(process.env.XDG_RUNTIME_DIR ?? '/tmp', 'yourparking-prueba', 'claves.json');
  if (!fs.existsSync(archivo)) throw new Error('No hay entorno de prueba: scripts/entorno-prueba.sh levantar');
  const claves = JSON.parse(fs.readFileSync(archivo, 'utf8'));
  await abrir('/login');
  for (const [selector, valor] of [['#email', operador ? claves.operador : claves.admin], ['#password', claves.clave]]) {
    await evaluar(`(() => { const e = document.querySelector('${selector}');
      e.value = ${JSON.stringify(valor)}; e.dispatchEvent(new Event('input', { bubbles: true })); })()`);
  }
  await evaluar(`document.querySelector('form button[type=submit]').click()`);
  for (let i = 0; i < 100; i++) {
    if (await evaluar(`location.hash.startsWith('#/admin')`)) return;
    await pausa(100);
  }
  throw new Error('No se pudo iniciar sesión.');
}

try {
  const { targetId } = await enviar('Target.createTarget', { url: 'about:blank' });
  ({ sessionId: sesion } = await enviar('Target.attachToTarget', { targetId, flatten: true }));
  for (const dominio of ['Page', 'Runtime', 'Log', 'Network']) await pagina(`${dominio}.enable`);
  // Sin animaciones, la captura no sale a medio aparecer.
  await pagina('Emulation.setEmulatedMedia', { features: [{ name: 'prefers-reduced-motion', value: 'reduce' }] });
  await pagina('Page.addScriptToEvaluateOnNewDocument', {
    source: `if (location.protocol.startsWith('http')) localStorage.setItem('yourparking-theme', '${claro ? 'light' : 'dark'}')`,
  });
  fs.mkdirSync(destino, { recursive: true });

  // Las públicas van antes de entrar, para verlas como las ve alguien sin sesión.
  const privadas = rutas.filter((r) => r.startsWith('/admin'));
  for (const ruta of rutas.filter((r) => !privadas.includes(r))) {
    for (const pantalla of PANTALLAS) await capturar(ruta, pantalla);
  }
  if (privadas.length) await entrar();
  for (const ruta of privadas) {
    for (const pantalla of PANTALLAS) await capturar(ruta, pantalla);
  }
  console.log(`Capturas en ${destino}`);
} finally {
  if (chrome.exitCode === null) {
    const cerrado = new Promise((r) => chrome.once('exit', r));
    await enviar('Browser.close').catch(() => chrome.kill());
    await cerrado;
  }
  fs.rmSync(perfil, { recursive: true, force: true, maxRetries: 5 });
}
