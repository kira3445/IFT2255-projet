// Ajouter un cours à une session.
(() => {
  const { el, appeler, url, cle, choixSession, afficherPlan, message, rafraichir, session } = Plan;
  const panneau = document.getElementById('panel-ajouter');
  const boite = el('div', undefined, 'dossier');
  const sigle = el('input');
  sigle.placeholder = 'Sigle : IFT2255';
  const chercher = el('button', 'Voir les sections', 'btn btn-primary');
  const suggerer = el('button', 'Suggérer des cours', 'btn');
  const barre = el('form');
  barre.append(choixSession(), sigle, chercher, suggerer);
  suggerer.type = 'button';
  const retour = el('div');
  const sections = el('div');
  const plan = el('div');
  boite.append(el('h2', 'Ajouter un cours'), barre, retour, sections, plan);
  panneau.append(boite);

  const groupe = id => id.slice(0, id.lastIndexOf('-') < 0 ? id.length : id.lastIndexOf('-'));
  const oublier = () => { retour.replaceChildren(); retour.className = ''; sections.replaceChildren(); };
  let affiche = '';

  function actualiser() {
    if (affiche !== cle()) oublier();
    affiche = cle();
    afficherPlan(plan).catch(erreur);
  }
  const erreur = e => message(retour, 'Impossible', [e.message], 'refus');

  async function ajouter(code, idSection) {
    const demande = cle();
    const parametres = new URLSearchParams({ codeCours: code, idSection });
    const r = await appeler(`${url()}/cours?${parametres}`, { method: 'POST' });
    if (demande !== cle()) return;
    const refus = r.etat === 'BLOQUANT';
    message(retour, `${code} ${refus ? 'refusé' : 'ajouté'}`, r.messages,
      refus ? 'refus' : r.etat === 'VALIDE' ? 'succes' : 'avis');
    await afficherPlan(plan);
  }

  function ligne(code, titre, idSection, horaire) {
    const article = el('article', `${code} ${titre} · ${horaire} `);
    const bouton = el('button', 'Ajouter', 'btn btn-primary');
    bouton.onclick = () => ajouter(code, idSection).catch(erreur);
    article.append(bouton);
    sections.append(article);
  }

  barre.onsubmit = async e => {
    e.preventDefault();
    oublier();
    const code = sigle.value.replace(/\s/g, '').toUpperCase();
    if (!code) return;
    const demande = cle();
    try {
      const fiche = await appeler(`/api/cours/${encodeURIComponent(code)}?session=${session()}`);
      if (demande !== cle()) return;
      afficherSource(fiche.source, fiche.dateCopie, fiche.perimee);
      const groupes = new Map();
      for (const s of fiche.horaires) {
        const g = groupe(s.id);
        if (!groupes.has(g)) groupes.set(g, []);
        groupes.get(g).push(s);
      }
      if (!groupes.size) {
        message(retour, `Aucune section pour ${fiche.code}`,
          ['Le cours n’est pas offert à cette session, ou l’horaire est indisponible (Planifium injoignable).'], 'avis');
      }
      for (const seances of groupes.values()) {
        const texte = seances.map(s => `${s.jour} ${s.heureDebut}-${s.heureFin} (${s.typeActivite})`).join(', ');
        ligne(fiche.code, fiche.titre, seances[0].id,
          `${texte} · ${seances[0].inscrits}/${seances[0].places} inscrits`);
      }
    } catch (x) {
      erreur(x.message === 'Introuvable.' ? new Error(`Aucun cours « ${code} ».`) : x);
    }
  };

  suggerer.onclick = async () => {
    oublier();
    const demande = cle();
    try {
      const liste = await appeler(`${url()}/suggestions`);
      if (demande !== cle()) return;
      if (!liste.length) message(retour, 'Aucune suggestion', ['Aucun cours des blocs sans problème détecté.'], 'avis');
      const vus = new Set();
      for (const s of liste) {
        if (!vus.has(s.code)) ligne(s.code, s.titre, s.idSection, s.horaire);
        vus.add(s.code);
      }
    } catch (x) {
      erreur(x);
    }
  };

  rafraichir.ajouter = actualiser;
})();
