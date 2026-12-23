const champSamy = id => document.getElementById(id);
const styleSamy = document.createElement("style");
styleSamy.textContent = `.duo {display:grid;grid-template-columns:1fr 1fr;gap:20px}
.dossier {background:var(--surface);padding:24px;border:1px solid var(--border);border-radius:var(--radius);box-shadow:var(--shadow);min-width:0;overflow:auto}
.dossier h2 {font-size:1.3rem;margin:0}
.dossier form,.dossier article {display:flex;align-items:center;gap:12px;flex-wrap:wrap;padding:14px 0;border-bottom:1px solid var(--border)}
.dossier article div {flex:auto}
.dossier small {display:block;color:var(--muted);margin:4px 0}
.dossier textarea,.dossier input,#identite select {border:1px solid #bdc8da;border-radius:9px;background:white;color:var(--ink);font-size:1rem;padding:10px}
.dossier textarea,.dossier input[type=file] {display:block;width:100%;margin:8px 0}
.dossier textarea {resize:vertical}
#identite {margin:0 0 16px}
#identite select {margin-left:8px}
.dossier button {cursor:pointer;border-radius:9px;border:1px solid var(--border);padding:9px 13px;font-weight:600}
.dossier output:not(:empty),.succes,.refus,.avis {display:block;padding:12px;border-radius:8px;margin-top:14px;background:var(--ok-bg);color:var(--ok)}
.dossier output.erreur:not(:empty),.refus {color:var(--bad);background:var(--bad-bg)}
.avis {background:var(--warn-bg);color:var(--warn)}
.dossier td {padding:10px}
@media(max-width:760px){.duo{grid-template-columns:1fr}.dossier{padding:16px}}
`;
document.head.append(styleSamy);
champSamy("tabs").insertAdjacentHTML(
  "afterend",
  `<div id="identite" hidden>
      <label>Profil de démonstration
        <select id="profilActif"><option value="20250001">Ana · 20250001</option><option value="2222222">Ben · 2222222</option></select>
      </label>
    </div>`
);
champSamy("panel-releve").innerHTML = `
      <div class="duo">
        <div class="dossier">
          <h2>Importer un relevé</h2>
          <p>Un sigle réussi par ligne ou un CSV avec les colonnes <b>sigle,note</b>.</p>
          <label for="texte">Cours à importer</label>
          <textarea id="texte" rows="5" placeholder="sigle,note&#10;IFT1015,A&#10;IFT1025,B+"></textarea>
          <input id="fichier" aria-label="Charger le relevé" type="file" accept=".txt,.csv">
          <p class="muted">L’import remplace la liste. Les notes E et F sont exclues des réussites.</p>
          <button class="btn btn-primary" id="importer">Enregistrer le relevé</button>
          <output id="etatImport"></output>
        </div>
        <div class="dossier">
          <h2>Cours réussis</h2><p class="muted">Sigles enregistrés dans ce profil.</p>
          <div id="reussites"></div>
        </div>
      </div>
    `;
const profilActif = document.getElementById("profilActif");
const matriculeActif = () => profilActif.value;

async function requete(url, options = {}) {
  const reponse = await fetch("/api/" + url, options);
  const objet = await reponse.json().catch(() => null);
  if (!reponse.ok) throw new Error(objet?.message || "Le serveur ne peut pas traiter cette demande.");
  return objet;
}

function signaler(id, texte, erreur = false) {
  const zone = document.getElementById(id);
  zone.classList.toggle("erreur", erreur);
  zone.textContent = texte;
}

async function chargerProfil(enregistrer = false) {
  const matricule = matriculeActif();
  try {
    const url = "profil/" + matricule;
    const profil = enregistrer
      ? await requete(url + "/releve", {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ texte: champSamy("texte").value })
        })
      : await requete(url);
    if (matricule !== matriculeActif()) return;
    const liste = champSamy("reussites");
    liste.textContent = profil.releve.length ? "" : "Aucun cours réussi enregistré.";
    for (const sigle of profil.releve) {
      const ligne = document.createElement("article");
      ligne.textContent = sigle;
      liste.append(ligne);
    }
    if (enregistrer) signaler("etatImport", "Relevé enregistré. Les cours réussis sont sauvegardés.");
  } catch (e) {
    if (matricule === matriculeActif()) signaler("etatImport", e.message, true);
  }
}

champSamy("fichier").onchange = async e => {
  const fichier = e.target.files[0];
  if (fichier) champSamy("texte").value = await fichier.text();
};
champSamy("importer").onclick = () => chargerProfil(true);
profilActif.onchange = () => {
  for (const id of ["texte", "fichier"]) champSamy(id).value = "";
  for (const id of ["etatImport", "reussites", "suivi", "retour"]) champSamy(id).replaceChildren();
  chargerProfil();
  chargerDemandes();
};
document.querySelectorAll(".tab").forEach(tab =>
  tab.addEventListener("click", () => {
    const onglet = tab.dataset.tab;
    champSamy("identite").hidden = !["releve", "offres"].includes(onglet);
    if (onglet === "releve") chargerProfil();
    if (onglet === "offres") chargerDemandes();
  })
);
