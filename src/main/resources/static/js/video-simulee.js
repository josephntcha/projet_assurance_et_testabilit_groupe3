/* Salle simulée : la même interface que l'API de Jitsi, sans réseau ni quota. Sert à la démonstration et aux tests. */
window.JitsiMeetExternalAPI = class {
  constructor(domaine, options) {
    const { startWithAudioMuted, startWithVideoMuted } = options.configOverwrite;
    const element = (nom, proprietes, ...enfants) => { const e = Object.assign(document.createElement(nom), proprietes); e.append(...enfants); return e; };
    const initiales = options.autre.split(' ').map((mot) => mot[0]).join('').slice(0, 2).toUpperCase();
    const scene = element('div', { className: 'pile' });
    scene.style.cssText = 'height:100%;align-items:center;justify-content:center;position:relative;padding:16px;overflow:auto';
    const portrait = element('span', { textContent: initiales });
    portrait.setAttribute('aria-hidden', 'true');
    portrait.style.cssText = 'width:128px;height:128px;border-radius:50%;background:#F2B134;color:#10233B;display:grid;place-items:center;font:700 46px/1 var(--titre)';
    const etat = element('p', { className: 'petit', textContent: 'Salle simulée : aucun son ni aucune image ne sort de votre poste.' });
    etat.setAttribute('role', 'status');
    const messages = element('ul', { className: 'pile-s' });
    const saisie = element('input', { type: 'text', maxLength: 500 });
    saisie.setAttribute('aria-label', 'Votre message');
    const chat = element('form', { className: 'pile', hidden: true }, messages, element('div', { className: 'rang' }, saisie, element('button', { className: 'btn ocre petit', textContent: 'Envoyer' })));
    chat.addEventListener('submit', (evenement) => {
      evenement.preventDefault(); evenement.stopPropagation();
      if (saisie.value.trim()) { messages.append(element('li', { textContent: `Vous : ${saisie.value.trim()}` })); saisie.value = ''; }
    });
    const bascule = (nom, actif, action = () => {}) => {
      const bouton = element('button', { type: 'button', className: 'btn second petit', textContent: nom });
      bouton.setAttribute('aria-pressed', String(actif));
      const ecrire = () => { bouton.textContent = `${nom} : ${bouton.getAttribute('aria-pressed') === 'true' ? 'oui' : 'non'}`; };
      bouton.addEventListener('click', () => { const suivant = bouton.getAttribute('aria-pressed') !== 'true'; bouton.setAttribute('aria-pressed', String(suivant)); ecrire(); action(suivant); });
      ecrire();
      return bouton;
    };
    const commandes = element('div', { className: 'rang' }, bascule('Micro', !startWithAudioMuted), bascule('Caméra', !startWithVideoMuted),
      bascule('Chat', false, (ouvert) => { chat.hidden = !ouvert; if (ouvert) saisie.focus(); }), bascule('Partage d’écran', false));
    commandes.style.justifyContent = 'center';
    scene.append(portrait, element('strong', { textContent: options.autre }), etat, commandes, chat);
    options.parentNode.append(scene);
  }

  addListener() {}
};
