// Valider un choix de cours et retirer un cours.
(() => {
  const { el, appeler, url, cle, choixSession, afficherPlan, message, rafraichir } = Plan;
  const LIBELLES = { VALIDE: 'valide', AVERTISSEMENT: 'avertissement', BLOQUANT: 'bloquant', NON_VERIFIE: 'non vérifié' };
  const CLASSES = { VALIDE: 'succes', AVERTISSEMENT: 'avis', BLOQUANT: 'refus', NON_VERIFIE: 'avis' };

  function panneau(id, titre) {
    const boite = el('div', undefined, 'dossier');
    boite.append(el('h2', titre), choixSession());
    document.getElementById(id).append(boite);
    return boite;
  }

  // ---- Valider un choix --------------------------------------------------
  const valider = panneau('panel-valider', 'Valider un choix de cours');
  const planValider = el('div');
  const bouton = el('button', 'Valider mon choix', 'btn btn-primary');
  const regles = el('div');
  valider.append(planValider, bouton, regles);

  bouton.onclick = async () => {
    const demande = cle();
    try {
      const lignes = await appeler(`${url()}/validation`);
      if (demande !== cle()) return;
      regles.replaceChildren(...lignes.map(l => {
        const bloc = el('div');
        message(bloc, `${l.regle} : ${LIBELLES[l.etat]}`, l.messages, CLASSES[l.etat]);
        return bloc;
      }));
    } catch (e) {
      message(regles, 'Validation impossible', [e.message], 'refus');
    }
  };

  rafraichir.valider = () => {
    regles.replaceChildren();
    regles.className = '';
    afficherPlan(planValider).catch(e => message(planValider, 'Plan non affiché', [e.message], 'refus'));
  };

  // ---- Retirer un cours --------------------------------------------------
  const retirer = panneau('panel-retirer', 'Retirer un cours');
  const planRetirer = el('div');
  const confirmation = el('div');
  retirer.append(planRetirer, confirmation);
  const oublier = () => { confirmation.replaceChildren(); confirmation.className = ''; };
  const erreur = e => message(confirmation, 'Impossible', [e.message], 'refus');

  function boutonRetirer(cours) {
    const b = el('button', 'Retirer', 'btn');
    b.onclick = () => montrerConsequences(cours).catch(erreur);
    return b;
  }

  // Les conséquences sont montrées avant de retirer quoi que ce soit.
  async function montrerConsequences(cours) {
    const demande = cle();
    const adresse = `${url()}/cours/${encodeURIComponent(cours.code)}`;
    const r = await appeler(`${adresse}/apercu-retrait`);
    if (demande !== cle()) return;
    const bloque = r.etat === 'BLOQUANT';
    message(confirmation, bloque ? `${cours.code} ne peut pas être retiré` : `Retirer ${cours.code} ?`,
      r.messages, bloque ? 'refus' : 'avis');
    const fermer = el('button', bloque ? 'Fermer' : 'Annuler', 'btn');
    fermer.onclick = oublier;
    if (!bloque) {
      const confirmer = el('button', 'Confirmer le retrait', 'btn btn-primary');
      confirmer.onclick = () => retirerCours(cours, adresse, demande).catch(erreur);
      confirmation.append(confirmer, ' ');
    }
    confirmation.append(fermer);
  }

  async function retirerCours(cours, adresse, demande) {
    if (demande !== cle()) return oublier();
    const r = await appeler(adresse, { method: 'DELETE' });
    const refus = r.etat === 'BLOQUANT';
    message(confirmation, refus ? `${cours.code} non retiré` : `${cours.code} a été retiré`,
      refus ? r.messages : [], refus ? 'refus' : 'succes');
    await afficherPlan(planRetirer, boutonRetirer);
  }

  rafraichir.retirer = () => {
    oublier();
    afficherPlan(planRetirer, boutonRetirer).catch(erreur);
  };
})();
