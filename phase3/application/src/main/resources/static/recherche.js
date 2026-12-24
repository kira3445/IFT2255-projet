// ============================================================
// Cas imposé : Chercher un cours et voir son détail (MHD)
// Endpoints : GET /api/cours?q=…  et  GET /api/cours/{sigle}
// ============================================================

const searchInput = document.getElementById('searchInput');
const searchBtn = document.getElementById('searchBtn');
const results = document.getElementById('results');
const fiche = document.getElementById('fiche');

searchBtn.addEventListener('click', rechercher);
searchInput.addEventListener('keydown', (e) => {
  if (e.key === 'Enter') rechercher();
});

async function rechercher() {
  const terme = searchInput.value.trim();
  if (!terme) return;
  searchBtn.disabled = true;
  searchBtn.textContent = 'Recherche…';
  results.innerHTML = '<div class="empty-state"><p>Recherche en cours…</p></div>';
  fiche.classList.add('hidden');

  try {
    const reponse = await fetch('/api/cours?q=' + encodeURIComponent(terme));
    const donnees = await reponse.json();

    afficherSource(donnees.source, donnees.dateCopie, donnees.perimee);

    if (!donnees.cours || donnees.cours.length === 0) {
      results.innerHTML = '<div class="empty-state"><p>Aucun cours ne correspond à « '
        + echapperHtml(terme) + ' ». Vérifiez le sigle ou essayez un autre mot-clé.</p></div>';
      return;
    }

    results.innerHTML = '';
    donnees.cours.forEach((cours) => {
      const carte = document.createElement('article');
      carte.className = 'card';
      carte.innerHTML =
        '<div class="code">' + echapperHtml(cours.code) + '</div>'
        + '<div class="title">' + echapperHtml(cours.titre) + '</div>'
        + '<div class="meta">' + cours.credits + ' crédits · '
        + (cours.prealables && cours.prealables.length
            ? 'Préalables : ' + echapperHtml(cours.prealables.join(', '))
            : (cours.prealables === null ? 'Préalables non fournis par l\u2019API' : 'Aucun préalable'))
        + '</div>';
      carte.addEventListener('click', () => ouvrirFiche(cours.code));
      results.appendChild(carte);
    });
  } catch (erreur) {
    results.innerHTML = '<div class="msg error">Le serveur est injoignable. Réessayez plus tard.</div>';
  } finally {
    searchBtn.disabled = false;
    searchBtn.textContent = 'Rechercher';
  }
}

async function ouvrirFiche(sigle) {
  fiche.classList.remove('hidden');
  fiche.innerHTML = '<div class="empty-state"><p>Chargement de ' + echapperHtml(sigle) + '…</p></div>';

  try {
    const reponse = await fetch('/api/cours/' + encodeURIComponent(sigle));

    if (reponse.status === 404) {
      fiche.innerHTML = '<div class="msg error">Sigle inconnu : « '
        + echapperHtml(sigle)
        + ' » ne figure pas dans le catalogue. Vérifiez l\u2019orthographe du sigle.</div>';
      return;
    }

    const c = await reponse.json();
    afficherSource(c.source, c.dateCopie, c.perimee);
    afficherFiche(c);
  } catch (erreur) {
    fiche.innerHTML = '<div class="msg error">Impossible de charger la fiche de '
      + echapperHtml(sigle) + '.</div>';
  }
}

function afficherFiche(c) {
  const prealables = c.prealables === null
    ? '<span class="chip none">Préalables non fournis par l\u2019API (non vérifié)</span>'
    : (c.prealables.length
        ? c.prealables.map((p) => '<span class="chip">' + echapperHtml(p) + '</span>').join('')
        : '<span class="chip none">Aucun</span>');

  const horaires = c.horaires && c.horaires.length
    ? '<table class="horaire"><thead><tr><th>Section</th><th>Jour</th><th>Début</th>'
      + '<th>Fin</th><th>Local</th><th>Places</th></tr></thead><tbody>'
      + c.horaires.map((h) =>
          '<tr><td>' + echapperHtml(h.id) + ' (' + echapperHtml(h.typeActivite) + ')</td>'
          + '<td>' + echapperHtml(h.jour) + '</td>'
          + '<td>' + echapperHtml(h.heureDebut) + '</td>'
          + '<td>' + echapperHtml(h.heureFin) + '</td>'
          + '<td>' + echapperHtml(h.local) + '</td>'
          + '<td>' + (h.complet ? 'Complet' : (h.places - h.inscrits) + ' / ' + h.places) + '</td></tr>'
        ).join('')
      + '</tbody></table>'
    : '<p class="hint">Aucun horaire publié pour cette session.</p>';

  fiche.innerHTML =
    '<div class="fiche-head">'
    + '<h2>' + echapperHtml(c.code) + ' — ' + echapperHtml(c.titre) + '</h2>'
    + '<div class="sub">' + c.credits + ' crédits</div>'
    + '</div>'
    + '<div class="fiche-body">'
    + '<div><h3>Préalables</h3><div class="chips">' + prealables + '</div>'
    + (c.description ? '<p style="margin-top:14px;">' + echapperHtml(c.description) + '</p>' : '')
    + '</div>'
    + '<div><h3>Horaire</h3>' + horaires + '</div>'
    + '</div>';
}
