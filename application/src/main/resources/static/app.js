// ============================================================
// Planificateur de session — utilitaires partagés et navigation
// ============================================================

// Bascule entre les six cas d'utilisation
const tabs = document.querySelectorAll('.tab');
const panels = document.querySelectorAll('.panel');

tabs.forEach((tab) => {
  tab.addEventListener('click', () => {
    tabs.forEach((t) => t.classList.remove('active'));
    panels.forEach((p) => p.classList.remove('active'));
    tab.classList.add('active');
    document.getElementById('panel-' + tab.dataset.tab).classList.add('active');
  });
});

// Bandeau d'état de la source (Planifium ou copie datée)
function afficherSource(source, dateCopie, perimee) {
  const banniere = document.getElementById('sourceBanner');
  if (!source) {
    banniere.classList.add('hidden');
    return;
  }
  banniere.classList.remove('hidden');
  if (source === 'Planifium') {
    banniere.className = 'source-banner ok';
    banniere.textContent = 'Données en direct de l\u2019API Planifium.';
  } else {
    banniere.className = 'source-banner ' + (perimee ? 'warn' : 'ok');
    const mention = perimee
      ? ' — donnée périmée (plus de 24 h)'
      : '';
    banniere.textContent = 'Planifium injoignable : copie datée du '
      + (dateCopie || 'inconnue') + mention + '.';
  }
}

function echapperHtml(texte) {
  if (texte == null) return '';
  return String(texte)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;');
}
