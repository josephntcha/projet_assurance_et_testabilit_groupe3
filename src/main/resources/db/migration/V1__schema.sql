-- Schéma de la fiche technique, chapitres 4.3 à 4.5 : 22 tables en troisième forme normale.

-- Comptes et catalogue
CREATE TABLE utilisateur (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  email text NOT NULL, mot_de_passe text NOT NULL,
  prenom text NOT NULL, nom text NOT NULL,
  role text NOT NULL CHECK (role IN ('ETUDIANT','ENSEIGNANT','ADMINISTRATEUR')),
  email_confirme_le timestamptz, cree_le timestamptz NOT NULL DEFAULT now());
CREATE UNIQUE INDEX email_unique ON utilisateur (lower(email));

CREATE TABLE demande_enseignant (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  enseignant_id bigint NOT NULL REFERENCES utilisateur,
  deposee_le timestamptz NOT NULL DEFAULT now(),
  decision text CHECK (decision IN ('ACCEPTEE','REFUSEE')),
  motif text, decidee_le timestamptz, administrateur_id bigint REFERENCES utilisateur,
  CHECK ((decision IS NULL) = (decidee_le IS NULL)),
  CHECK ((decision IS NULL) = (administrateur_id IS NULL)),
  CHECK ((decision IS NOT DISTINCT FROM 'REFUSEE') = (motif IS NOT NULL)));
CREATE UNIQUE INDEX une_demande_ouverte ON demande_enseignant (enseignant_id) WHERE decision IS NULL;

CREATE TABLE document (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  demande_id bigint NOT NULL REFERENCES demande_enseignant, nom_fichier text NOT NULL);

CREATE TABLE domaine (id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, nom text NOT NULL UNIQUE);

CREATE TABLE sous_filiere (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  domaine_id bigint NOT NULL REFERENCES domaine, nom text NOT NULL, UNIQUE (domaine_id, nom));

CREATE TABLE cursus (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  sous_filiere_id bigint NOT NULL REFERENCES sous_filiere,
  titre text NOT NULL, description text NOT NULL, UNIQUE (sous_filiere_id, titre));

CREATE TABLE cours (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  enseignant_id bigint NOT NULL REFERENCES utilisateur,
  titre text NOT NULL, description text NOT NULL, publie_le timestamptz);

CREATE TABLE cursus_cours (
  cursus_id bigint REFERENCES cursus, cours_id bigint REFERENCES cours,
  position smallint NOT NULL CHECK (position > 0),
  PRIMARY KEY (cursus_id, cours_id), UNIQUE (cursus_id, position) DEFERRABLE INITIALLY DEFERRED);

CREATE TABLE prerequis_cours (
  cours_id bigint REFERENCES cours, requis_id bigint REFERENCES cours,
  PRIMARY KEY (cours_id, requis_id), CHECK (cours_id <> requis_id));

CREATE TABLE prerequis_externe (cours_id bigint REFERENCES cours, titre text, PRIMARY KEY (cours_id, titre));

CREATE TABLE ressource (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  cours_id bigint NOT NULL REFERENCES cours, titre text NOT NULL,
  url text); -- vide = fichier PDF, rangé sous son id

-- Apprentissage
CREATE TABLE inscription_cursus (
  etudiant_id bigint REFERENCES utilisateur, cursus_id bigint REFERENCES cursus,
  inscrit_le timestamptz NOT NULL DEFAULT now(), PRIMARY KEY (etudiant_id, cursus_id));

CREATE TABLE parcours_cours (
  etudiant_id bigint REFERENCES utilisateur, cours_id bigint REFERENCES cours,
  ajoute_le timestamptz NOT NULL DEFAULT now(), PRIMARY KEY (etudiant_id, cours_id));

CREATE TABLE question (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  cours_id bigint NOT NULL REFERENCES cours, enonce text NOT NULL,
  points smallint CHECK (points > 0), -- vide = question d'orientation
  retiree_le timestamptz);

CREATE TABLE proposition (
  question_id bigint REFERENCES question, numero smallint,
  texte text NOT NULL, correcte boolean NOT NULL, PRIMARY KEY (question_id, numero));
CREATE UNIQUE INDEX une_bonne_reponse ON proposition (question_id) WHERE correcte;

CREATE TABLE tentative (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  etudiant_id bigint NOT NULL REFERENCES utilisateur,
  commencee_le timestamptz NOT NULL,
  rendue_le timestamptz CHECK (rendue_le >= commencee_le)); -- vide = en cours ou abandonnée

CREATE TABLE reponse (
  tentative_id bigint REFERENCES tentative, question_id bigint REFERENCES question,
  numero_choisi smallint, -- vide = question laissée sans réponse
  PRIMARY KEY (tentative_id, question_id),
  FOREIGN KEY (question_id, numero_choisi) REFERENCES proposition (question_id, numero));

-- Tutorat
CREATE TABLE plage (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  enseignant_id bigint NOT NULL REFERENCES utilisateur,
  date_debut date NOT NULL, date_fin date NOT NULL, -- égales = plage ponctuelle
  heure_debut time NOT NULL, heure_fin time NOT NULL,
  duree_minutes smallint NOT NULL CHECK (duree_minutes IN (30, 60)),
  CHECK (date_fin >= date_debut),
  CHECK (heure_fin >= heure_debut + duree_minutes * interval '1 minute' AND heure_fin > heure_debut));

CREATE TABLE creneau_annule (
  plage_id bigint REFERENCES plage, debut timestamptz,
  annule_le timestamptz NOT NULL, PRIMARY KEY (plage_id, debut));

CREATE TABLE reservation (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  plage_id bigint NOT NULL REFERENCES plage, debut timestamptz NOT NULL,
  etudiant_id bigint NOT NULL REFERENCES utilisateur, cours_id bigint NOT NULL REFERENCES cours,
  reservee_le timestamptz NOT NULL, annulee_le timestamptz CHECK (annulee_le < debut));
-- RG-18 : une seule réservation active par créneau, garantie même en accès simultané
CREATE UNIQUE INDEX un_creneau_une_reservation ON reservation (plage_id, debut) WHERE annulee_le IS NULL;

CREATE TABLE absence (
  reservation_id bigint REFERENCES reservation, marquee_le timestamptz,
  annulee_le timestamptz CHECK (annulee_le >= marquee_le), PRIMARY KEY (reservation_id, marquee_le));
CREATE UNIQUE INDEX une_absence_active ON absence (reservation_id) WHERE annulee_le IS NULL;

CREATE TABLE rappel_envoye (
  reservation_id bigint REFERENCES reservation, delai_minutes smallint CHECK (delai_minutes IN (60, 30)),
  envoye_le timestamptz NOT NULL, PRIMARY KEY (reservation_id, delai_minutes));
