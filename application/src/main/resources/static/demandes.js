champSamy("panel-offres").innerHTML = `
      <div class="duo">
        <div class="dossier">
          <h2>Offres d’encadrement</h2>
          <p class="muted">Une candidature reste ouverte 14 jours. Un rappel est prévu deux jours avant son expiration.</p>
          <div id="offres"></div><output id="retour"></output>
        </div>
        <div class="dossier">
          <h2>Mes candidatures</h2>
          <p class="muted">Les réponses de l’encadrant sont simulées pour la démonstration.</p>
          <div id="suivi"></div>
        </div>
      </div>
    `;
function entree(parent, titre, precision) {
  const bloc = document.createElement("article");
  const texte = document.createElement("div");
  const info = document.createElement("small");
  texte.textContent = titre;
  info.textContent = precision;
  texte.append(info);
  bloc.append(texte);
  champSamy(parent).append(bloc);
  return bloc;
}

function action(bloc, libelle, url, matricule) {
  const bouton = document.createElement("button");
  bouton.textContent = libelle;
  if (libelle === "Postuler" || libelle === "Accepter") bouton.className = "btn btn-primary";
  bouton.onclick = async () => {
    if (matricule !== matriculeActif()) return;
    bouton.disabled = true;
    try {
      await requete(url + "&matricule=" + matricule, { method: "POST" });
      if (matricule === matriculeActif())
        signaler("retour", libelle === "Postuler" ? "Candidature envoyée." : "Décision enregistrée.");
    } catch (e) {
      if (matricule === matriculeActif()) signaler("retour", e.message, true);
    } finally {
      bouton.disabled = false;
      await chargerDemandes();
    }
  };
  bloc.append(bouton);
}

async function chargerDemandes() {
  const matricule = matriculeActif();
  const etats = {
    EN_ATTENTE: "En attente",
    ACCEPTEE: "Acceptée",
    REFUSEE: "Refusée",
    ANNULEE: "Annulée",
    EXPIREE: "Expirée"
  };
  try {
    const [offres, demandes] = await Promise.all([
      requete("encadrements"),
      requete("demandes?matricule=" + matricule)
    ]);
    if (matricule !== matriculeActif()) return;
    champSamy("offres").replaceChildren();
    champSamy("suivi").textContent = demandes.length ? "" : "Aucune candidature.";
    for (const offre of offres) {
      const bloc = entree(
        "offres",
        offre.titre,
        offre.credits +
          " crédits · Places libres : " +
          (offre.places - offre.demandesAcceptees) +
          " / " +
          offre.places
      );
      action(bloc, "Postuler", "demandes?idOffre=" + offre.id, matricule);
    }
    for (const demande of demandes.reverse()) {
      const nom = offres.find(offre => offre.id === demande.idOffre)?.titre || "Demande";
      const bloc = entree(
        "suivi",
        nom + " · " + etats[demande.statut],
        demande.credits + " crédits engagés · Échéance " + demande.dateExpiration
      );
      if (demande.statut === "EN_ATTENTE") {
        for (const [libelle, statut] of [
          ["Accepter", "ACCEPTEE"],
          ["Refuser", "REFUSEE"],
          ["Annuler", "ANNULEE"]
        ])
          action(bloc, libelle, "demandes/" + demande.id + "/reponse?statut=" + statut, matricule);
      }
    }
  } catch (e) {
    signaler("retour", e.message, true);
  }
}
