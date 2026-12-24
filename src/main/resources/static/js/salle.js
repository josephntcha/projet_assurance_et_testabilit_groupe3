/* Ouvre la salle avec l'interface de Jitsi. Le script du fournisseur vient du serveur : cette page ne le connaît pas. */
(() => {
  'use strict';
  const salle = document.getElementById('salle');
  const d = salle.dataset;
  const panne = () => { salle.hidden = true; document.querySelector('[data-panne]').hidden = false; };
  const script = document.createElement('script');
  script.src = d.script;
  script.onerror = panne;
  script.onload = () => {
    try {
      const visio = new window.JitsiMeetExternalAPI(d.domaine, {
        roomName: d.salle, jwt: d.jeton || undefined, parentNode: document.getElementById('jitsi'), width: '100%', height: '100%', lang: 'fr',
        userInfo: { displayName: d.nom }, autre: d.autre,
        configOverwrite: { startWithAudioMuted: d.micro !== 'true', startWithVideoMuted: d.camera !== 'true', prejoinConfig: { enabled: false }, disableDeepLinking: true },
        interfaceConfigOverwrite: { TOOLBAR_BUTTONS: ['microphone', 'camera', 'desktop', 'chat', 'tileview', 'settings', 'fullscreen', 'hangup'] },
      });
      visio.addListener('readyToClose', () => { location.href = '/seances'; });
    } catch (erreur) { panne(); }
  };
  document.head.append(script);
})();
