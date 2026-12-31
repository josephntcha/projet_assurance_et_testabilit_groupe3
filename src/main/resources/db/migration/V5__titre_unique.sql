-- RG-42 : deux cours publiés n'ont pas le même titre, sans tenir compte des majuscules. Un brouillon reste libre.
-- Une base qui contient déjà des doublons démarre quand même : le plus ancien cours garde son titre, les autres
-- reçoivent leur numéro entre parenthèses. La boucle sert si le nouveau titre est pris lui aussi.
DO $$
BEGIN
  LOOP
    UPDATE cours c SET titre = left(c.titre, 180) || ' (' || c.id || ')'
    WHERE c.publie_le IS NOT NULL
      AND EXISTS (SELECT 1 FROM cours a WHERE a.publie_le IS NOT NULL AND lower(a.titre) = lower(c.titre) AND a.id < c.id);
    EXIT WHEN NOT FOUND;
  END LOOP;
END $$;
CREATE UNIQUE INDEX cours_titre_publie ON cours (lower(titre)) WHERE publie_le IS NOT NULL;
