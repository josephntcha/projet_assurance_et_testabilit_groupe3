/* Université virtuelle : un peu de JavaScript pour le confort. Aucune règle de gestion ici : le serveur décide. */
(() => {
  'use strict';
  const un = (selecteur, dans = document) => dans.querySelector(selecteur);
  const tous = (selecteur, dans = document) => [...dans.querySelectorAll(selecteur)];

  /* Afficher le mot de passe */
  tous('[data-voir]').forEach((caseVoir) => {
    const champ = document.getElementById(caseVoir.dataset.voir);
    caseVoir.addEventListener('change', () => { champ.type = caseVoir.checked ? 'text' : 'password'; });
  });

  /* Ouvrir et fermer un panneau de confirmation */
  const montrer = (id, visible) => { const e = document.getElementById(id); if (e) e.hidden = !visible; };
  tous('[data-bascule]').forEach((bouton) => bouton.addEventListener('click', () => {
    const panneau = document.getElementById(bouton.dataset.bascule);
    panneau.hidden = !panneau.hidden;
    bouton.setAttribute('aria-expanded', String(!panneau.hidden));
    if (bouton.dataset.cacher) montrer(bouton.dataset.cacher, false);
    if (!panneau.hidden) (un('textarea', panneau) || un('button', panneau)).focus();
  }));
  tous('[data-fermer]').forEach((bouton) => bouton.addEventListener('click', () => {
    montrer(bouton.dataset.fermer, false);
    if (bouton.dataset.montrer) montrer(bouton.dataset.montrer, true);
    const ouvreur = un(`[data-bascule="${bouton.dataset.fermer}"]`);
    ouvreur.setAttribute('aria-expanded', 'false');
    ouvreur.focus();
  }));

  /* Inscription : les diplômes ne concernent que l'enseignant */
  const inscription = un('[data-inscription]');
  if (inscription) {
    const adapter = () => {
      const role = un('input[name=role]:checked', inscription).value.toLowerCase();
      un('[data-diplomes]', inscription).hidden = role !== 'enseignant';
      un('#dip', inscription).required = role === 'enseignant';
      un('#dip', inscription).disabled = role !== 'enseignant'; // un fichier refusé ne bloque plus un étudiant
      tous('[data-texte-etudiant]', inscription).forEach((e) => { e.textContent = e.getAttribute('data-texte-' + role); });
    };
    tous('input[name=role]', inscription).forEach((choix) => choix.addEventListener('change', adapter));
    adapter();
  }

  /* Fichiers : un PDF trop lourd se dit tout de suite, sans perdre la saisie. Le serveur vérifie aussi. */
  tous('input[type=file]').forEach((champ) => champ.addEventListener('change', () => {
    const mo = 1024 * 1024, fichiers = [...champ.files];
    const lourd = fichiers.find((fichier) => fichier.size > 10 * mo);
    const total = fichiers.reduce((somme, fichier) => somme + fichier.size, 0);
    champ.setCustomValidity(lourd ? `« ${lourd.name} » est trop lourd. Choisissez un PDF de 10 Mo au maximum.`
      : total > 40 * mo ? 'Ces fichiers sont trop lourds ensemble. Choisissez 40 Mo au maximum.' : '');
    champ.reportValidity();
  }));
  /* Un champ refusé dans une section repliée : on l'ouvre, sinon le navigateur bloque l'envoi sans rien montrer */
  document.addEventListener('invalid', (evenement) => { const section = evenement.target.closest('details'); if (section) section.open = true; }, true);

  /* QCM : une question à la fois, avec un avertissement avant d'envoyer des réponses vides */
  tous('[data-qcm]').forEach((formulaire) => {
    const questions = tous('fieldset.question', formulaire);
    const avancee = un('[data-avancee]', formulaire), manque = un('[data-manque]', formulaire);
    const precedente = un('[data-precedente]', formulaire), suivante = un('[data-suivante]', formulaire), terminer = un('[data-terminer]', formulaire);
    let ici = 0, averti = false;
    const vides = () => questions.filter((q) => !un('input:checked', q)).length;
    const afficher = () => {
      questions.forEach((q, i) => { q.hidden = i !== ici; });
      avancee.hidden = false;
      un('[data-rang]', avancee).textContent = `Question ${ici + 1} sur ${questions.length}`;
      un('[data-info]', avancee).textContent = questions[ici].dataset.info;
      un('.jauge>span', avancee).style.width = `${Math.round((ici + 1) / questions.length * 100)}%`;
      precedente.hidden = false; precedente.disabled = ici === 0;
      suivante.hidden = ici === questions.length - 1; terminer.hidden = !suivante.hidden;
    };
    const aller = (pas) => { ici = Math.min(questions.length - 1, Math.max(0, ici + pas)); afficher(); (un('input:checked', questions[ici]) || un('input', questions[ici])).focus(); };
    precedente.addEventListener('click', () => aller(-1));
    suivante.addEventListener('click', () => aller(1));
    formulaire.addEventListener('change', () => { averti = false; manque.hidden = true; });
    formulaire.addEventListener('submit', (evenement) => {
      const nombre = vides();
      if (ici < questions.length - 1) { evenement.preventDefault(); aller(1); } // touche Entrée avant la fin
      else if (nombre > 0 && !averti) {
        evenement.preventDefault(); averti = true; manque.hidden = false;
        un('strong', manque).textContent = nombre > 1 ? `${nombre} questions sans réponse` : '1 question sans réponse';
      }
    });
    afficher();
  });

  /* Choisir un créneau : il se remplit et le résumé se met à jour */
  const creneaux = un('[data-creneaux]');
  if (creneaux) {
    const boutons = tous('.creneau:not(:disabled)', creneaux);
    boutons.forEach((bouton) => bouton.addEventListener('click', () => {
      boutons.forEach((b) => b.setAttribute('aria-pressed', String(b === bouton)));
      creneaux.elements.plage.value = bouton.dataset.plage;
      creneaux.elements.debut.value = bouton.dataset.debut;
      un('[data-resume-choisi]', creneaux).textContent = bouton.dataset.resume;
      un('[data-confirmer]', creneaux).disabled = false;
    }));
    // Réseau lent : un créneau cliqué avant l'arrivée de ce script est choisi maintenant
    if (boutons.includes(document.activeElement)) document.activeElement.click();
  }

  /* Disponibilités : aperçu des créneaux avant de publier */
  const plage = un('[data-publier]');
  if (plage) {
    const minutes = (texte) => { const [h, m] = (texte || '0:0').split(':').map(Number); return h * 60 + m; };
    const apercu = () => {
      const ponctuelle = plage.elements.ponctuelle.value === 'true', duree = Number(plage.elements.duree.value);
      const heures = [];
      for (let t = minutes(plage.elements.de.value); t + duree <= minutes(plage.elements.a.value); t += duree) heures.push(`${Math.floor(t / 60)} h ${String(t % 60).padStart(2, '0')}`);
      un('[data-jour]', plage).hidden = ponctuelle;
      un('[data-libelle-date]', plage).textContent = ponctuelle ? 'Date' : 'Jusqu’au';
      un('[data-apercu]', plage).textContent = heures.length === 0 ? 'Aucun créneau avec ces heures'
        : `${heures.length} ${heures.length > 1 ? 'créneaux seront créés' : 'créneau sera créé'}${ponctuelle ? '' : ' chaque semaine'}`;
      un('[data-heures]', plage).replaceChildren(...heures.map((texte) => Object.assign(document.createElement('span'), { className: 'etat info num', textContent: texte })));
    };
    plage.addEventListener('input', apercu);
    apercu();
  }

  /* Écrire une question : ajouter une réponse */
  const reponses = un('[data-reponses]');
  if (reponses) {
    const bouton = un('[data-ajouter-reponse]', reponses);
    const adapter = () => { bouton.hidden = tous('.rang', reponses).length >= Number(reponses.dataset.reponses); };
    adapter();
    bouton.addEventListener('click', () => {
      const lignes = tous('.rang', reponses), copie = lignes[0].cloneNode(true), rang = lignes.length;
      const [choix, texte] = tous('input', copie);
      choix.value = rang; choix.checked = false; choix.setAttribute('aria-label', `La réponse ${rang + 1} est la bonne`);
      texte.value = ''; texte.setAttribute('aria-label', `Réponse ${rang + 1}`);
      bouton.before(copie); texte.focus(); adapter();
    });
  }

  /* Ordre des cours : monter et descendre, utilisables au clavier */
  const ordre = un('[data-ordre]');
  if (ordre) {
    const liste = un('ol', ordre);
    const numeroter = () => [...liste.children].forEach((ligne, i) => {
      un('[data-position]', ligne).textContent = i + 1;
      un('[data-monter]', ligne).disabled = i === 0;
      un('[data-descendre]', ligne).disabled = i === liste.children.length - 1;
    });
    liste.addEventListener('click', (evenement) => {
      const bouton = evenement.target.closest('[data-monter],[data-descendre]');
      if (!bouton) return;
      const ligne = bouton.closest('li');
      if ('monter' in bouton.dataset) ligne.previousElementSibling.before(ligne); else ligne.nextElementSibling.after(ligne);
      numeroter();
      un('[data-annonce]', ordre).textContent = `${ligne.dataset.titre} est maintenant en position ${[...liste.children].indexOf(ligne) + 1}.`;
      (bouton.disabled ? un('button:not(:disabled)', ligne) : bouton).focus();
    });
    numeroter();
  }

  /* Le bouton de la salle s'active à l'heure. Le délai vient du serveur : l'horloge du poste ne compte pas. */
  tous('[data-ouvre-dans]').forEach((bouton) => {
    const delai = Number(bouton.dataset.ouvreDans);
    if (delai < 0 || delai > 86400000) return;
    setTimeout(() => {
      if (!bouton.dataset.adresse) { location.reload(); return; }
      const lien = Object.assign(document.createElement('a'), { className: bouton.className, href: bouton.dataset.adresse, textContent: 'Rejoindre' });
      const annonce = Object.assign(document.createElement('span'), { className: 'cache' });
      annonce.setAttribute('role', 'status');
      bouton.after(annonce); annonce.textContent = 'La salle est ouverte';
      const texte = un('[data-ouverture]', bouton.closest('.panneau') || document); if (texte) texte.remove();
      bouton.replaceWith(lien);
    }, delai + 1000);
  });

  /* Pendant l'envoi, le bouton se bloque pour éviter un double clic */
  document.addEventListener('submit', (evenement) => {
    if (evenement.defaultPrevented || evenement.target.method === 'get') return;
    const bouton = evenement.submitter;
    if (!bouton) return;
    if (evenement.target.dataset.parti) { evenement.preventDefault(); return; }
    evenement.target.dataset.parti = 'oui';
    bouton.setAttribute('aria-busy', 'true'); bouton.setAttribute('aria-disabled', 'true');
    if (bouton.dataset.attente) bouton.innerHTML = `<svg class="tourne" width="20" height="20" aria-hidden="true"><use href="/icones.svg#tour"/></svg><span role="status">${bouton.dataset.attente}</span>`;
  });
  /* Retour arrière : le navigateur peut réafficher la page telle quelle, donc on débloque les formulaires */
  window.addEventListener('pageshow', (evenement) => { if (evenement.persisted) location.reload(); });
})();
