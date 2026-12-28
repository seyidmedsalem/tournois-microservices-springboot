// Accès aux microservices, toujours à travers la gateway (/api).

export class ErreurApi extends Error {
  constructor(message, statut, champs = {}) {
    super(message);
    this.statut = statut;
    this.champs = champs;
  }
}

async function appeler(methode, chemin, corps) {
  let reponse;
  try {
    reponse = await fetch('/api' + chemin, {
      method: methode,
      headers: corps ? { 'Content-Type': 'application/json' } : {},
      body: corps ? JSON.stringify(corps) : undefined,
    });
  } catch {
    throw new ErreurApi('Le serveur ne répond pas.', 0);
  }
  if (reponse.status === 204) return null;
  const donnees = await reponse.json().catch(() => null);
  if (reponse.ok) return donnees;

  const champs = donnees?.erreurs ?? {};
  const message = Object.values(champs)[0] ?? donnees?.detail ?? {
    404: 'Cet élément n’existe plus.',
    503: 'Un service est arrêté ou démarre encore.',
  }[reponse.status] ?? `Erreur ${reponse.status}.`;
  throw new ErreurApi(message, reponse.status, champs);
}

const ressource = (chemin) => ({
  lister: () => appeler('GET', chemin),
  creer: (x) => appeler('POST', chemin, x),
  modifier: (id, x) => appeler('PUT', `${chemin}/${id}`, x),
  supprimer: (id) => appeler('DELETE', `${chemin}/${id}`),
});

export const equipes = ressource('/equipes');
export const tournois = ressource('/tournois');
export const matchs = {
  ...ressource('/matchs'),
  score: (id, scoreEquipe1, scoreEquipe2) => appeler('PATCH', `/matchs/${id}/score`, { scoreEquipe1, scoreEquipe2 }),
  calendrier: (demande) => appeler('POST', '/matchs/calendrier', demande),
  classement: (idTournois) => appeler('GET', `/matchs/classement/${idTournois}`),
};
