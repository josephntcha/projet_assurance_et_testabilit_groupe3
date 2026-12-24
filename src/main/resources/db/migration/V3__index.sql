-- PostgreSQL n'indexe pas les clés étrangères : ces index servent les lectures fréquentes (EQ-11).
CREATE INDEX demande_par_enseignant ON demande_enseignant (enseignant_id);
CREATE INDEX document_par_demande ON document (demande_id);
CREATE INDEX cours_par_enseignant ON cours (enseignant_id);
CREATE INDEX cursus_par_cours ON cursus_cours (cours_id);
CREATE INDEX ressource_par_cours ON ressource (cours_id);
CREATE INDEX question_par_cours ON question (cours_id);
CREATE INDEX tentative_par_etudiant ON tentative (etudiant_id);
CREATE INDEX reponse_par_question ON reponse (question_id);
CREATE INDEX plage_par_enseignant ON plage (enseignant_id);
CREATE INDEX reservation_par_etudiant ON reservation (etudiant_id);
CREATE INDEX reservation_par_debut ON reservation (debut);
