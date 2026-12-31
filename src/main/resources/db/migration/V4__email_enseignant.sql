-- RG-41 : un enseignant confirme désormais son email avant de se connecter.
-- Les comptes déjà ouverts sans confirmation gardent leur accès.
UPDATE utilisateur SET email_confirme_le = cree_le WHERE email_confirme_le IS NULL AND role <> 'ETUDIANT';
