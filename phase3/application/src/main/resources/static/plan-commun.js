// Outils partagés des onglets « Ajouter », « Valider » et « Retirer ».
const Plan = (() => {
  const ONGLETS = ['ajouter', 'valider', 'retirer'];
  const rafraichir = {};
  let session = 'H27';

  function el(balise, texte, classe) {
    const e = document.createElement(balise);
    if (texte !== undefined) e.textContent = texte;
    if (classe) e.className = classe;
    return e;
  }

  async function appeler(url, options) {
    let reponse;
    try {
      reponse = await fetch(url, options);
    } catch {
      throw new Error('Le serveur ne répond pas.');
    }
    const corps = await reponse.json().catch(() => null);
    // 409 et 422 : refus prévus, avec leurs motifs
    if (!reponse.ok && reponse.status !== 409 && reponse.status !== 422) {
      throw new Error(corps?.message || (reponse.status === 404 ? 'Introuvable.' : `Erreur ${reponse.status}.`));
    }
    return corps;
  }

  const url = () => `/api/plans/${encodeURIComponent(matriculeActif())}/${session}`;
  const cle = () => `${matriculeActif()}/${session}`;

  function choixSession() {
    const label = el('label', 'Session ');
    const select = el('select', undefined, 'choix-session');
    select.append(new Option('Hiver 2027', 'H27'), new Option('Automne 2026', 'A26'));
    select.value = session;
    select.onchange = () => {
      session = select.value;
      document.querySelectorAll('.choix-session').forEach(s => { s.value = session; });
      actualiser();
    };
    label.append(select);
    return label;
  }

  // Liste des cours du plan ; action(cours) peut ajouter un bouton à chaque ligne.
  async function afficherPlan(zone, action) {
    const demande = cle();
    const plan = await appeler(`/api/plan?matricule=${encodeURIComponent(matriculeActif())}&session=${session}`);
    if (demande !== cle()) return; // le profil ou la session a changé entre-temps
    zone.replaceChildren(el('h3', `Mon plan : ${plan.credits} crédits`));
    if (!plan.cours.length) zone.append(el('p', 'Aucun cours. Ajoutez-en dans l’onglet « Ajouter un cours ».', 'muted'));
    for (const c of plan.cours) {
      const ligne = el('article', `${c.code} ${c.titre} (${c.credits} cr.) · ${c.horaire.join(', ')} `);
      if (action) ligne.append(action(c));
      zone.append(ligne);
    }
  }

  function message(zone, titre, textes, classe) {
    zone.className = classe;
    zone.replaceChildren(el('strong', titre), ...textes.map(t => el('div', t)));
  }

  function actualiser() {
    const onglet = document.querySelector('.tab.active').dataset.tab;
    if (rafraichir[onglet]) rafraichir[onglet]();
  }

  // Ce script est chargé après profil.js : le choix du profil reste visible sur nos onglets.
  document.querySelectorAll('.tab').forEach(tab => tab.addEventListener('click', () => {
    if (!ONGLETS.includes(tab.dataset.tab)) return;
    document.getElementById('identite').hidden = false;
    actualiser();
  }));
  document.getElementById('profilActif').addEventListener('change', actualiser);

  return { el, appeler, url, cle, choixSession, afficherPlan, message, rafraichir, session: () => session };
})();
