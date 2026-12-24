// Marca YP con el pin: el boceto la inserta en cada [data-logo]
const MARK = `<svg class="mark" viewBox="0 0 64 64" aria-hidden="true" width="SIZE" height="SIZE">
 <g fill="none" stroke-width="7" stroke-linecap="round" stroke-linejoin="round">
  <path class="y" d="M9 20 L21 34 L33 20 M21 34 V56"/>
  <path class="p" d="M33 56 V34 H43 a8 8 0 0 1 0 16 H33"/>
 </g>
 <ellipse class="shadow" cx="43" cy="34" rx="5" ry="1.6"/>
 <g class="pin-g"><path class="pin" d="M43 4 a9 9 0 0 1 9 9 c0 7 -9 18 -9 18 s-9 -11 -9 -18 a9 9 0 0 1 9 -9z"/><circle class="hole" cx="43" cy="13" r="3.4"/></g>
</svg>`;
document.querySelectorAll('[data-logo]').forEach(el=>{el.innerHTML=MARK.replaceAll('SIZE',el.dataset.logo)});
const q=new URLSearchParams(location.search);
if(q.get('theme')==='light') document.documentElement.dataset.theme='light';
// t=ms congela las animaciones en ese instante (para la tira del boceto)
if(q.has('t')){const t=+q.get('t');document.querySelectorAll('*').forEach(e=>{e.style.animationDelay=`-${t}ms`});document.documentElement.classList.add('paused')}
