import { html } from './html.js';

// Chaque équipe reçoit une couleur et un emblème, toujours les mêmes, à partir de son identifiant.
// Ce sont des blasons génériques, pas les logos officiels des clubs.
const COULEURS = [
  ['#ff8a2b', '#c24a00'], ['#2fa36b', '#0c5c38'], ['#4a8dff', '#1747b5'], ['#f05a5f', '#a01c2c'],
  ['#8f7bff', '#4a35b8'], ['#e0a92e', '#8a5a00'], ['#2fb3c4', '#0c6474'], ['#ee6aa7', '#a3265f'],
];
const EMBLEMES = [
  'M50 26 57 44 77 45 61 57 67 76 50 65 33 76 39 57 23 45 43 44z',              // étoile
  'M20 76 40 40 49 55 60 34 82 76z',                                           // dunes
  'M56 24 30 58h16l-7 26 32-37H53z',                                           // éclair
  'M22 38 36 52 50 30 64 52 78 38 73 72H27zM28 77h44v6H28z',                    // couronne
  'M50 22C57 37 74 43 70 62 67 76 58 82 50 82S33 76 30 62C28 52 36 48 38 38 44 42 46 48 46 54 52 46 53 35 50 22z', // flamme
  'M50 44 16 28C18 50 30 61 44 63L38 80 50 71 62 80 56 63C70 61 82 50 84 28z',  // ailes
  'M50 24 76 52 50 82 24 52zM50 39 38 52 50 66 62 52z',                         // losange
];
const CONTOUR = 'M50 5C62 13 76 16 91 16V62C91 88 72 104 50 115 28 104 9 88 9 62V16C24 16 38 13 50 5z';

export const couleur = (equipe) => (equipe ? COULEURS[(equipe.idEquipe - 1) % COULEURS.length][0] : '#7c7c82');

const initiales = (nom) => {
  const tous = nom.trim().split(/[\s-]+/);
  const mots = tous.filter((m) => !/^(de|du|des|la|le|les|d|l|et|fc|asc?|sc|ac)$/i.test(m));
  const [a, b] = mots.length > 1 ? mots : tous; // « FC Nouadhibou » donne FN, pas NO
  return (b ? a[0] + b[0] : a.slice(0, 2)).toUpperCase();
};

let compteur = 0;

export function ecu(equipe, taille = 40) {
  const [clair, fonce] = equipe ? COULEURS[(equipe.idEquipe - 1) % COULEURS.length] : ['#7c7c82', '#48484a'];
  const cle = `ecu${++compteur}`;
  // En petit, les initiales sont plus lisibles qu'un emblème.
  const dessin = taille < 56
    ? html`<text x="50" y="74" text-anchor="middle" font-size="40" fill="#fff">${equipe ? initiales(equipe.nom) : '?'}</text>`
    : html`<path d="${EMBLEMES[(equipe?.idEquipe ?? 0) % EMBLEMES.length]}" fill="#fff" fill-rule="evenodd"/>`;
  return html`<svg class="ecu" width="${taille}" height="${Math.round(taille * 1.2)}" viewBox="0 0 100 120" aria-hidden="true">
    <defs>
      <linearGradient id="${cle}" x1="0" y1="0" x2="0" y2="1"><stop stop-color="${clair}"/><stop offset="1" stop-color="${fonce}"/></linearGradient>
      <clipPath id="${cle}c"><path d="${CONTOUR}"/></clipPath>
    </defs>
    <path d="${CONTOUR}" fill="url(#${cle})"/>
    ${taille >= 56 && html`<path clip-path="url(#${cle}c)" d="M50 0h50v120H50z" fill="#000" opacity=".12"/>`}
    ${dessin}
    <path clip-path="url(#${cle}c)" d="${CONTOUR}" fill="none" stroke="#fff" stroke-opacity=".35" stroke-width="4"/>
  </svg>`;
}
