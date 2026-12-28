import * as api from './api.js';
import { html } from './html.js';
import { ecu, couleur } from './ecu.js';
import { terrain } from './terrain.js';
import {
  lireDate, jourLong, jourCourt, heure, jour, mois, majuscule, pluriel, dansCombien, pourChamp,
} from './format.js';

const contenu = document.getElementById('contenu');
const dialogue = document.getElementById('dialogue');
const annonce = document.getElementById('annonce');

let donnees = { equipes: [], tournois: [], matchs: [] };
let filtre = 'tous';
let recherche = '';

const SPORTS = ['Football', 'Basketball', 'Handball', 'Volleyball', 'Tennis', 'Rugby'];

// ---------- Données ----------

async function charger() {
  const [equipes, tournois, matchs] = await Promise.all([
    api.equipes.lister(), api.tournois.lister(), api.matchs.lister(),
  ]);
  matchs.sort((a, b) => a.dateMatch.localeCompare(b.dateMatch) || a.idMatch - b.idMatch);
  tournois.sort((a, b) => a.dateDebut.localeCompare(b.dateDebut));
  equipes.sort((a, b) => a.nom.localeCompare(b.nom, 'fr'));
  donnees = { equipes, tournois, matchs };
}

const equipe = (id) => donnees.equipes.find((e) => e.idEquipe === id);
const tournoi = (id) => donnees.tournois.find((t) => t.idTournois === id);
const match = (id) => donnees.matchs.find((m) => m.idMatch === id);
const nomEquipe = (id) => equipe(id)?.nom ?? 'Équipe supprimée';
const matchsDuTournoi = (id) => donnees.matchs.filter((m) => m.idTournois === id);
const matchsDeLEquipe = (id) => donnees.matchs.filter((m) => m.idEquipe1 === id || m.idEquipe2 === id);
const couleurs = (m) => `--c1:${couleur(equipe(m.idEquipe1))};--c2:${couleur(equipe(m.idEquipe2))}`;
const joue = (m) => m.statut === 'TERMINE';

// ---------- Morceaux d'interface ----------

const vide = (titre, texte, bouton) => html`
  <div class="vide"><h2>${titre}</h2><p>${texte}</p>${bouton}</div>`;

const marque = (m) => (joue(m)
  ? html`<b>${m.scoreEquipe1}</b><i>–</i><b>${m.scoreEquipe2}</b>`
  : heure(lireDate(m.dateMatch)));

/** Le match à l'affiche, aux couleurs des deux équipes. */
function affiche() {
  const maintenant = new Date();
  const suivant = donnees.matchs.find((m) => !joue(m) && lireDate(m.dateMatch) >= maintenant);
  const m = suivant ?? donnees.matchs.filter(joue).at(-1);
  if (!m) return '';
  const d = lireDate(m.dateMatch);
  const cote = (id) => html`<div class="camp">${ecu(equipe(id), 150)}<strong>${nomEquipe(id)}</strong><span>${equipe(id)?.ville}</span></div>`;
  return html`
    <section class="affiche" style="${couleurs(m)}" aria-label="${suivant ? 'Prochain match' : 'Dernier résultat'}">
      <p class="affiche-titre">${suivant ? 'Prochain match' : 'Dernier résultat'}<a href="#/tournois/${m.idTournois}">${tournoi(m.idTournois)?.nom ?? 'Tournoi supprimé'}</a></p>
      ${cote(m.idEquipe1)}
      <div class="affiche-centre">
        <div class="grand-score">${marque(m)}</div>
        <p>${majuscule(jourLong(d))}<br>${majuscule(dansCombien(d))}</p>
        <button data-action="match" data-id="${m.idMatch}">${joue(m) ? 'Corriger le score' : 'Saisir le score'}</button>
      </div>
      ${cote(m.idEquipe2)}
    </section>`;
}

/** À gauche ce qui reste à faire, à droite les derniers résultats. */
function resultats() {
  if (!donnees.matchs.length) return '';
  const maintenant = new Date();
  const aJouer = donnees.matchs.filter((m) => !joue(m));
  const enRetard = aJouer.filter((m) => lireDate(m.dateMatch) < maintenant);
  const derniers = donnees.matchs.filter(joue).slice(-5).reverse();
  return html`
    <div class="deux resultats">
      <section><h2>${enRetard.length ? 'Scores à saisir' : 'Matchs à venir'}</h2>
        ${aJouer.length ? calendrier((enRetard.length ? enRetard : aJouer).slice(0, 5), true)
          : html`<p class="note">Tous les matchs sont joués.</p>`}</section>
      <section><h2>Derniers résultats</h2>
        ${derniers.length ? calendrier(derniers, true)
          : html`<p class="note">Aucun résultat pour le moment. Saisis le score d’un match : le classement se met à jour tout seul.</p>`}</section>
    </div>`;
}

/** Les quatre étapes d'un tournoi, des équipes au champion. */
function etapes(ms) {
  const n = ms.filter(joue).length;
  const faites = !ms.length ? 0 : n < ms.length ? 2 : 4;
  const noms = ['Équipes', 'Calendrier', ms.length ? `Scores ${n}/${ms.length}` : 'Scores', 'Champion'];
  return html`<ol class="etapes" aria-label="Avancée du tournoi">${noms.map((nom, i) => html`
    <li class="${i < faites ? 'faite' : ''}" ${i === faites ? html`aria-current="step"` : ''}>${nom}${i < faites && html`<span class="invisible"> (fait)</span>`}</li>`)}</ol>`;
}

function etatTournoi(ms) {
  const n = ms.filter(joue).length;
  if (!ms.length) return 'Calendrier à créer';
  if (n === ms.length) return 'Terminé';
  return n ? `${n} sur ${ms.length} matchs joués` : `${pluriel(ms.length, 'match')} à jouer`;
}

function ligneMatch(m, avecTournoi) {
  const [a, b] = [m.scoreEquipe1, m.scoreEquipe2];
  const cote = (id, autre, moi, sens) => html`
    <span class="cote ${sens} ${joue(m) && moi < autre ? 'battu' : ''}">${ecu(equipe(id), 34)}<span>${nomEquipe(id)}</span></span>`;
  const libelle = joue(m)
    ? `${nomEquipe(m.idEquipe1)} ${a}, ${nomEquipe(m.idEquipe2)} ${b}. Modifier le match`
    : `${nomEquipe(m.idEquipe1)} contre ${nomEquipe(m.idEquipe2)}, ${heure(lireDate(m.dateMatch))}. Saisir le score`;
  const issue = !joue(m) ? 'a-jouer' : a > b ? 'gagne1' : b > a ? 'gagne2' : 'nul';
  return html`
    <li><button class="match ${issue}" style="${couleurs(m)}" data-action="match" data-id="${m.idMatch}" aria-label="${libelle}">
      ${cote(m.idEquipe1, b, a, 'gauche')}
      <span class="resultat">${marque(m)}</span>
      ${cote(m.idEquipe2, a, b, 'droite')}
      ${avecTournoi && html`<small>${tournoi(m.idTournois)?.nom ?? 'Tournoi supprimé'}</small>`}
    </button></li>`;
}

function calendrier(ms, avecTournoi = false) {
  const jours = Map.groupBy
    ? Map.groupBy(ms, (m) => m.dateMatch.slice(0, 10))
    : ms.reduce((r, m) => r.set(m.dateMatch.slice(0, 10), [...(r.get(m.dateMatch.slice(0, 10)) ?? []), m]), new Map());
  return [...jours].map(([j, liste]) => html`
    <section class="journee"><h3>${majuscule(jourLong(lireDate(j)))}</h3><ul>${liste.map((m) => ligneMatch(m, avecTournoi))}</ul></section>`);
}

/** Les trois premiers, sur un podium à leurs couleurs. */
function podium(lignes, fini) {
  if (!lignes.some((l) => l.joues)) return '';
  const place = (l) => l && html`
    <li class="place${l.rang}" style="--c:${couleur(equipe(l.idEquipe))}" value="${l.rang}">
      ${ecu(equipe(l.idEquipe), l.rang === 1 ? 132 : 88)}
      <strong>${nomEquipe(l.idEquipe)}</strong>${l.rang === 1 && html`<em>${fini ? 'Champion' : 'En tête'}</em>`}
      <div class="marche"><b>${l.points}</b><span>${l.points > 1 ? 'points' : 'point'}</span></div>
    </li>`;
  return html`
    <section class="podium ${fini ? 'fini' : ''}" aria-label="Podium">
      ${fini && html`<div class="confettis" aria-hidden="true">${Array.from({ length: 48 }, (_, i) =>
        html`<i style="--x:${(i * 37) % 100}%;--r:${(i * 61) % 360}deg;--d:${((i * 13) % 20) / 10}s;--c:${['#ffd60a', '#ffffff', couleur(equipe(lignes[0].idEquipe))][i % 3]}"></i>`)}</div>`}
      <ol>${[lignes[1], lignes[0], lignes[2]].map(place)}</ol>
    </section>`;
}

function tableau(lignes) {
  return html`
    <div class="tableau"><table>
      <caption class="invisible">Classement du tournoi</caption>
      <thead><tr>
        <th scope="col"><span class="invisible">Rang</span></th><th scope="col">Équipe</th>
        <th scope="col"><abbr title="Matchs joués">J</abbr></th>
        <th scope="col"><abbr title="Gagnés">G</abbr></th>
        <th scope="col"><abbr title="Nuls">N</abbr></th>
        <th scope="col"><abbr title="Perdus">P</abbr></th>
        <th scope="col"><abbr title="Différence">Diff.</abbr></th>
        <th scope="col">Points</th>
      </tr></thead>
      <tbody>${lignes.map((l) => html`
        <tr>
          <td>${l.rang}</td>
          <th scope="row"><span>${ecu(equipe(l.idEquipe), 28)}${l.nomEquipe ?? nomEquipe(l.idEquipe)}</span></th>
          <td>${l.joues}</td><td>${l.gagnes}</td><td>${l.nuls}</td><td>${l.perdus}</td>
          <td>${l.difference > 0 ? '+' : ''}${l.difference}</td><td>${l.points}</td>
        </tr>`)}</tbody>
    </table></div>`;
}

// ---------- Pages ----------

function pageAccueil() {
  return html`
    <div class="but"><h1>Du premier match au champion.</h1>
      <p>Inscris les équipes, crée le calendrier et saisis les résultats. Le classement se calcule tout seul.</p>
      <div class="actions"><button class="principal" data-action="nouveau-tournoi">Nouveau tournoi</button><a class="bouton" href="#/matchs">Voir les matchs</a></div></div>
    ${affiche()}
    ${resultats()}
    <div class="titre"><h2>Les tournois</h2></div>
    ${donnees.tournois.length ? html`<ul class="tournois">${donnees.tournois.map((t) => {
      const d = lireDate(t.dateDebut);
      const ms = matchsDuTournoi(t.idTournois);
      return html`
        <li><a href="#/tournois/${t.idTournois}">
          ${terrain(t.sport)}
          <span class="date"><b>${jour(d)}</b> ${mois(d)}</span>
          <strong>${t.nom}</strong><span>${t.sport}</span>
          <span class="etat">${etatTournoi(ms)}</span>
          <span class="voyants" aria-hidden="true">${ms.slice(0, 40).map((m) => html`<i class="${joue(m) ? 'on' : ''}"></i>`)}</span>
        </a></li>`;
    })}</ul>` : vide('Aucun tournoi', 'Crée ton premier tournoi, puis choisis les équipes qui y participent.')}`;
}

async function pageTournoi(id) {
  const t = tournoi(id);
  if (!t) return introuvable('Ce tournoi n’existe pas ou a été supprimé.');
  const ms = matchsDuTournoi(id);
  const lignes = ms.length ? await api.matchs.classement(id) : [];
  const d = lireDate(t.dateDebut);
  const fini = ms.length > 0 && ms.every(joue);
  return html`
    <a class="retour" href="#/">Tous les tournois</a>
    <div class="titre grand">
      <div><h1>${t.nom}</h1><p>${t.sport}, début le ${jourCourt(d)}</p></div>
      <div class="actions">
        <button data-action="modifier-tournoi" data-id="${id}">Modifier</button>
        ${ms.length > 0 && html`<button class="principal" data-action="nouveau-match" data-id="${id}">Ajouter un match</button>`}
      </div>
    </div>
    ${etapes(ms)}
    ${podium(lignes, fini)}
    ${ms.length ? html`
      <div class="deux">
        <section><h2>Classement</h2>${tableau(lignes)}<p class="note">Victoire 3 points, match nul 1 point.</p></section>
        <section><h2>Calendrier</h2>${calendrier(ms)}</section>
      </div>` : vide('Pas encore de matchs', 'Choisis les équipes : toutes les rencontres seront créées d’un coup.',
        html`<button class="principal" data-action="calendrier" data-id="${id}">Créer le calendrier</button>`)}`;
}

function pageMatchs() {
  const filtres = { tous: 'Tous', PLANIFIE: 'À jouer', TERMINE: 'Terminés' };
  const ms = donnees.matchs.filter((m) => filtre === 'tous' || m.statut === filtre);
  return html`
    <div class="titre grand"><h1>Matchs</h1>
      <div class="filtres" role="group" aria-label="Filtrer les matchs">${Object.entries(filtres).map(([cle, nom]) =>
        html`<button data-action="filtre" data-id="${cle}" aria-pressed="${String(filtre === cle)}">${nom}</button>`)}</div>
    </div>
    ${ms.length ? html`<div class="etroit">${calendrier(ms, true)}</div>`
      : vide('Aucun match ici', 'Les matchs se créent depuis la page d’un tournoi.')}`;
}

/** Les cinq derniers résultats de l'équipe : V, N ou D. */
function forme(id) {
  const derniers = matchsDeLEquipe(id).filter(joue).slice(-5).map((m) => {
    const ecart = (m.scoreEquipe1 - m.scoreEquipe2) * (m.idEquipe1 === id ? 1 : -1);
    return ecart > 0 ? ['V', 'Victoire'] : ecart < 0 ? ['D', 'Défaite'] : ['N', 'Nul'];
  });
  return html`<span class="forme">${derniers.length ? derniers.map(([l, nom]) => html`<abbr class="${l}" title="${nom}">${l}</abbr>`) : 'Pas encore joué'}</span>`;
}

function listeEquipes() {
  const q = recherche.trim().toLocaleLowerCase('fr');
  const liste = donnees.equipes.filter((e) => [e.nom, e.ville, e.coach].some((x) => x?.toLocaleLowerCase('fr').includes(q)));
  return liste.length ? html`<ul class="equipes">${liste.map((e) => html`
    <li><button data-action="modifier-equipe" data-id="${e.idEquipe}" style="--c:${couleur(e)}">
      ${ecu(e, 120)}<strong>${e.nom}</strong><span>${e.ville || 'Ville non renseignée'}</span>
      <small>${e.coach ? `Entraîneur : ${e.coach}` : 'Sans entraîneur'}</small>
      ${forme(e.idEquipe)}
    </button></li>`)}</ul>`
    : donnees.equipes.length ? vide('Aucun résultat', `Aucune équipe ne correspond à « ${recherche} ».`)
      : vide('Aucune équipe', 'Ajoute au moins deux équipes pour organiser un tournoi.');
}

function pageEquipes() {
  return html`
    <div class="titre grand"><h1>Équipes</h1><div class="actions">
      <input type="search" id="recherche" placeholder="Nom, ville ou entraîneur" aria-label="Rechercher une équipe" value="${recherche}">
      <button class="principal" data-action="nouvelle-equipe">Nouvelle équipe</button></div></div>
    <div id="liste-equipes">${listeEquipes()}</div>`;
}

const introuvable = (texte) => vide('Page introuvable', texte, html`<a class="bouton" href="#/">Retour à l’accueil</a>`);

// ---------- Navigation ----------

let tour = 0;
let relance;

async function afficher({ garderPosition = false } = {}) {
  const moi = ++tour;
  clearTimeout(relance);
  const [, page = '', id] = location.hash.split('/');
  const nav = { '': 'accueil', tournois: 'accueil' }[page] ?? page;
  document.querySelectorAll('[data-nav]').forEach((a) =>
    a.dataset.nav === nav ? a.setAttribute('aria-current', 'page') : a.removeAttribute('aria-current'));
  let vue;
  try {
    await charger();
    if (page === '') vue = pageAccueil();
    else if (page === 'tournois') vue = await pageTournoi(Number(id));
    else if (page === 'matchs') vue = pageMatchs();
    else if (page === 'equipes') vue = pageEquipes();
    else vue = introuvable('Cette adresse ne mène nulle part.');
  } catch (e) {
    if (!(e instanceof api.ErreurApi)) throw e;
    if (moi !== tour) return;
    // Au démarrage, la gateway met quelques secondes à trouver les services : on réessaie seul.
    vue = vide('Connexion aux services', `${e.message} Nouvel essai automatique dans quelques secondes.`,
      html`<button class="principal" data-action="recharger">Réessayer maintenant</button>`);
    relance = setTimeout(afficher, 4000);
  }
  if (moi !== tour) return; // l'utilisateur a déjà changé de page
  contenu.classList.toggle('entree', !garderPosition); // les animations ne se jouent qu'en arrivant sur la page
  contenu.innerHTML = vue;
  document.title = page === '' ? 'Tournois' : `${contenu.querySelector('h1')?.textContent ?? 'Page introuvable'} · Tournois`;
  if (!garderPosition) window.scrollTo(0, 0);
}

function dire(texte) {
  annonce.textContent = texte;
  annonce.classList.add('visible');
  clearTimeout(dire.fin);
  dire.fin = setTimeout(() => annonce.classList.remove('visible'), 3500);
}

// ---------- Formulaires ----------

/** Ouvre un formulaire. `envoyer` reçoit les champs ; une erreur de l'API s'affiche dans la fenêtre. */
function ouvrir({ titre, corps, valider = 'Enregistrer', envoyer, supprimer }) {
  dialogue.innerHTML = html`
    <form method="dialog" novalidate>
      <h2 id="dialogue-titre">${titre}</h2>
      ${corps}
      <p class="erreur" role="alert"></p>
      <div class="pied">
        ${supprimer && html`<button type="button" class="danger" data-role="supprimer">Supprimer</button>`}
        <button type="button" data-role="fermer">Annuler</button>
        <button type="submit" class="principal">${valider}</button>
      </div>
    </form>`;
  const form = dialogue.querySelector('form');
  const erreur = form.querySelector('.erreur');
  const executer = async (action, message) => {
    const boutons = form.querySelectorAll('.pied button');
    boutons.forEach((b) => { b.disabled = true; });
    erreur.textContent = '';
    try {
      const suite = await action();
      dialogue.close();
      dire(message);
      if (suite && suite !== location.hash) location.hash = suite;
      else await afficher({ garderPosition: true });
    } catch (e) {
      erreur.textContent = e.message;
      boutons.forEach((b) => { b.disabled = false; });
    }
  };
  form.addEventListener('submit', (ev) => {
    ev.preventDefault();
    const invalide = [...form.elements].find((c) => c.willValidate && !c.checkValidity());
    if (invalide) {
      erreur.textContent = `${invalide.labels?.[0]?.firstChild.textContent.trim() ?? 'Un champ'} : ${invalide.validationMessage}`;
      invalide.focus();
      return;
    }
    executer(() => envoyer(new FormData(form)), 'Enregistré');
  });
  form.querySelector('[data-role=fermer]').addEventListener('click', () => dialogue.close());
  form.querySelector('[data-role=supprimer]')?.addEventListener('click', (ev) => {
    const b = ev.currentTarget;
    if (supprimer.interdit) { erreur.textContent = supprimer.interdit; return; }
    if (!b.dataset.sur) { // deuxième clic obligatoire
      b.dataset.sur = '1';
      b.textContent = 'Confirmer la suppression';
      erreur.textContent = supprimer.question;
      return;
    }
    executer(supprimer.action, 'Supprimé');
  });
  dialogue.showModal();
  return form;
}

const texte = (f, cle) => f.get(cle).trim();

function formEquipe(e) {
  const n = e ? matchsDeLEquipe(e.idEquipe).length : 0;
  ouvrir({
    titre: e ? 'Modifier l’équipe' : 'Nouvelle équipe',
    corps: html`
      <label>Nom<input name="nom" required maxlength="80" value="${e?.nom}" autofocus></label>
      <label>Ville<input name="ville" maxlength="80" value="${e?.ville}"></label>
      <label>Entraîneur<input name="coach" maxlength="80" value="${e?.coach}"></label>`,
    envoyer: async (f) => {
      const x = { nom: texte(f, 'nom'), ville: texte(f, 'ville'), coach: texte(f, 'coach') };
      await (e ? api.equipes.modifier(e.idEquipe, x) : api.equipes.creer(x));
    },
    supprimer: e && {
      interdit: n > 0 && `Cette équipe a ${pluriel(n, 'match')}. Supprime d’abord ses matchs.`,
      question: 'Cette équipe sera supprimée définitivement.',
      action: async () => { await api.equipes.supprimer(e.idEquipe); },
    },
  });
}

function formTournoi(t) {
  const ms = t ? matchsDuTournoi(t.idTournois) : [];
  ouvrir({
    titre: t ? 'Modifier le tournoi' : 'Nouveau tournoi',
    corps: html`
      <label>Nom<input name="nom" required maxlength="80" value="${t?.nom}" autofocus></label>
      <label>Sport<input name="sport" required maxlength="40" list="sports" value="${t?.sport}"></label>
      <datalist id="sports">${SPORTS.map((s) => html`<option value="${s}">`)}</datalist>
      <label>Date de début<input name="dateDebut" type="date" required value="${t?.dateDebut}"></label>`,
    envoyer: async (f) => {
      const x = { nom: texte(f, 'nom'), sport: texte(f, 'sport'), dateDebut: f.get('dateDebut') };
      if (t) { await api.tournois.modifier(t.idTournois, x); return null; }
      return `#/tournois/${(await api.tournois.creer(x)).idTournois}`;
    },
    supprimer: t && {
      question: ms.length ? `Le tournoi et ses ${pluriel(ms.length, 'match')} seront supprimés définitivement.` : 'Ce tournoi sera supprimé définitivement.',
      action: async () => {
        await Promise.all(ms.map((m) => api.matchs.supprimer(m.idMatch)));
        await api.tournois.supprimer(t.idTournois);
        return '#/';
      },
    },
  });
}

function formCalendrier(t) {
  if (donnees.equipes.length < 2) { dire('Ajoute d’abord au moins deux équipes.'); location.hash = '#/equipes'; return; }
  const form = ouvrir({
    titre: 'Créer le calendrier',
    valider: 'Créer les matchs',
    corps: html`
      <fieldset><legend>Équipes participantes</legend><div class="choix">${donnees.equipes.map((e) => html`
        <label><input type="checkbox" name="equipes" value="${e.idEquipe}" checked>${ecu(e, 24)}<span>${e.nom}</span></label>`)}</div></fieldset>
      <div class="cote-a-cote">
        <label>Première journée<input name="premiereJournee" type="datetime-local" required value="${t.dateDebut}T15:00"></label>
        <label>Jours entre deux journées<input name="intervalleJours" type="number" min="1" max="365" required value="7"></label>
      </div>
      <label class="case">Matchs aller et retour<input type="checkbox" role="switch" name="allerRetour"></label>
      <p class="resume" aria-live="polite"></p>`,
    envoyer: async (f) => {
      const ids = f.getAll('equipes').map(Number);
      if (ids.length < 2) throw new Error('Choisis au moins deux équipes.');
      await api.matchs.calendrier({
        idTournois: t.idTournois, idEquipes: ids, premiereJournee: f.get('premiereJournee'),
        intervalleJours: Number(f.get('intervalleJours')), allerRetour: f.has('allerRetour'),
      });
    },
  });
  const compter = () => {
    const f = new FormData(form);
    const n = f.getAll('equipes').length;
    const total = (n * (n - 1)) / (f.has('allerRetour') ? 1 : 2);
    form.querySelector('.resume').textContent = n < 2 ? 'Choisis au moins deux équipes.' : `${pluriel(total, 'match')} à créer pour ${n} équipes.`;
  };
  form.addEventListener('change', compter);
  compter();
}

function formNouveauMatch(t) {
  const options = (choisi) => donnees.equipes.map((e, i) => html`<option value="${e.idEquipe}" ${i === choisi ? html`selected` : ''}>${e.nom}</option>`);
  ouvrir({
    titre: 'Ajouter un match',
    corps: html`
      <div class="cote-a-cote">
        <label>Première équipe<select name="e1">${options(0)}</select></label>
        <label>Deuxième équipe<select name="e2">${options(1)}</select></label>
      </div>
      <label>Date et heure<input name="date" type="datetime-local" required value="${t.dateDebut}T15:00"></label>`,
    envoyer: async (f) => {
      if (f.get('e1') === f.get('e2')) throw new Error('Choisis deux équipes différentes.');
      await api.matchs.creer({ idTournois: t.idTournois, idEquipe1: Number(f.get('e1')), idEquipe2: Number(f.get('e2')), dateMatch: f.get('date') });
    },
  });
}

function formMatch(m) {
  const date = pourChamp(lireDate(m.dateMatch));
  const score = (id, nom, valeur) => html`
    <div class="score" style="--c:${couleur(equipe(id))}">${ecu(equipe(id), 84)}
      <label for="${nom}">${nomEquipe(id)}</label>
      <div class="compteur">
        <button type="button" data-pas="-1" aria-label="Moins un pour ${nomEquipe(id)}">−</button>
        <input id="${nom}" name="${nom}" type="number" min="0" max="999" inputmode="numeric" placeholder="–" value="${valeur}">
        <button type="button" data-pas="1" aria-label="Plus un pour ${nomEquipe(id)}">+</button>
      </div></div>`;
  const form = ouvrir({
    titre: joue(m) ? 'Modifier le match' : 'Saisir le score',
    corps: html`
      <div class="scores">${score(m.idEquipe1, 's1', m.scoreEquipe1)}${score(m.idEquipe2, 's2', m.scoreEquipe2)}</div>
      <label>Date et heure<input name="date" type="datetime-local" required value="${date}"></label>
      <p class="resume">Laisse les deux scores vides si le match n’est pas encore joué.</p>`,
    envoyer: async (f) => {
      const [s1, s2] = ['s1', 's2'].map((c) => (f.get(c) === '' ? null : Number(f.get(c))));
      if ((s1 === null) !== (s2 === null)) throw new Error('Remplis les deux scores, ou aucun.');
      if (s1 !== null && f.get('date') === date) await api.matchs.score(m.idMatch, s1, s2);
      else await api.matchs.modifier(m.idMatch, { ...m, statut: undefined, dateMatch: f.get('date'), scoreEquipe1: s1, scoreEquipe2: s2 });
    },
    supprimer: {
      question: 'Ce match sera supprimé définitivement.',
      action: async () => { await api.matchs.supprimer(m.idMatch); },
    },
  });
  form.querySelectorAll('[data-pas]').forEach((b) => b.addEventListener('click', () => {
    const champ = b.parentElement.querySelector('input');
    champ.value = champ.value === '' ? 0 : Math.min(999, Math.max(0, Number(champ.value) + Number(b.dataset.pas)));
  }));
}

// ---------- Événements ----------

const ACTIONS = {
  'nouveau-tournoi': () => formTournoi(),
  'modifier-tournoi': (id) => formTournoi(tournoi(id)),
  'nouvelle-equipe': () => formEquipe(),
  'modifier-equipe': (id) => formEquipe(equipe(id)),
  'nouveau-match': (id) => formNouveauMatch(tournoi(id)),
  calendrier: (id) => formCalendrier(tournoi(id)),
  match: (id) => formMatch(match(id)),
  filtre: (_, cle) => { filtre = cle; contenu.innerHTML = pageMatchs(); contenu.querySelector(`[data-id="${cle}"]`).focus(); },
  recharger: () => afficher(),
};

contenu.addEventListener('click', (ev) => {
  const b = ev.target.closest('[data-action]');
  if (b) ACTIONS[b.dataset.action](Number(b.dataset.id), b.dataset.id);
});
contenu.addEventListener('input', (ev) => {
  if (ev.target.id !== 'recherche') return;
  recherche = ev.target.value;
  document.getElementById('liste-equipes').innerHTML = listeEquipes();
});
dialogue.addEventListener('click', (ev) => { if (ev.target === dialogue) dialogue.close(); });
document.querySelector('.saut').addEventListener('click', (ev) => { ev.preventDefault(); contenu.focus(); });
window.addEventListener('hashchange', () => { dialogue.close(); afficher(); });

afficher();
