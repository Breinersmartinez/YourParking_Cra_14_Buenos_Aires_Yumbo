// Menú y barra superior del panel; ?rol=operador simula al OPERATOR (D53(2)); body[data-nav] marca la entrada activa.
// El cuaderno va primero porque /admin lo abre (D44(6)).
const qs=new URLSearchParams(location.search);
const operador=qs.get('rol')==='operador';
const nav=document.body.dataset.nav||'cuaderno';
const on=n=>nav===n?' class="on"':'';
const rol=operador?'&rol=operador':'';
document.body.insertAdjacentHTML('afterbegin',`
<aside><div class="side-top"><span data-logo="32"></span>YourParking</div>
<nav><a${on('cuaderno')} href="cuaderno.html?${rol}">Cuaderno</a><a href="#">Clientes</a><a href="#">Tarifas</a><a href="#">Usuarios</a>${operador?'':`<a${on('config')} href="config.html">Configuración</a>`}</nav></aside>`);
document.querySelector('.main').insertAdjacentHTML('afterbegin',`
<div class="topbar"><div style="display:flex;align-items:center;gap:8px">
 <button class="btn btn-ghost icon-btn menu" aria-label="Abrir el menú"><svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><path d="M4 6h16M4 12h16M4 18h16"/></svg></button>
 <span style="font-weight:600;font-size:15px">Panel de administración</span></div>
 <button class="btn btn-outline" style="min-height:40px">Salir</button></div>`);
if(operador)document.querySelectorAll('[data-admin]').forEach(e=>e.remove());
