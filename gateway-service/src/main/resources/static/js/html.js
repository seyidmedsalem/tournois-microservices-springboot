// Petit moteur de gabarits : tout ce qui est inséré est échappé, sauf un autre gabarit.

class Html {
  constructor(texte) { this.texte = texte; }
  toString() { return this.texte; }
}

const ENTITES = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' };

function rendre(v) {
  if (v == null || v === false) return '';
  if (v instanceof Html) return v.texte;
  if (Array.isArray(v)) return v.map(rendre).join('');
  return String(v).replace(/[&<>"']/g, (c) => ENTITES[c]);
}

export const html = (morceaux, ...valeurs) =>
  new Html(morceaux.reduce((t, m, i) => t + rendre(valeurs[i - 1]) + m));
