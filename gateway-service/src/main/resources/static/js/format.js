const date = (options) => {
  const f = new Intl.DateTimeFormat('fr-FR', options);
  return (d) => f.format(d).replace(/(^|\s)1(?= \p{L})/u, '$11er');
};

// Les dates du serveur n'ont pas de fuseau : elles sont lues à l'heure locale.
export const lireDate = (texte) => new Date(texte.length === 10 ? texte + 'T00:00' : texte.slice(0, 16));

export const jourLong = date({ weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
export const jourCourt = date({ day: 'numeric', month: 'long', year: 'numeric' });
export const heure = date({ hour: '2-digit', minute: '2-digit' });
export const jour = (d) => d.getDate();
export const mois = date({ month: 'short' });

export const majuscule = (t) => t.charAt(0).toUpperCase() + t.slice(1);
export const pluriel = (n, mot) => `${n} ${mot}${n > 1 ? 's' : ''}`;

const minuit = (d) => new Date(d.getFullYear(), d.getMonth(), d.getDate());

export function dansCombien(d, maintenant = new Date()) {
  const jours = Math.round((minuit(d) - minuit(maintenant)) / 864e5);
  if (jours === 0) return 'aujourd’hui';
  if (jours === 1) return 'demain';
  if (jours === -1) return 'hier';
  return jours > 0 ? `dans ${jours} jours` : `il y a ${-jours} jours`;
}

/** Valeur pour un champ datetime-local. */
export const pourChamp = (d) =>
  new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
