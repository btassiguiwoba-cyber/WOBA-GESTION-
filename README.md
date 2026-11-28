# WOBA GESTION — version initiale

Application Android hors ligne de suivi des entrées et sorties d'argent en FCFA.

## Fonctions
- Enregistrement des recettes et dépenses (montant, catégorie, description).
- Stockage local SQLite.
- Synthèses du jour, de la semaine (lundi à dimanche) et du mois.
- Historique des 100 dernières opérations.
- Export d'un rapport PDF.

## Ouvrir et installer
1. Installer Android Studio sur un ordinateur.
2. Décompresser l'archive et ouvrir le dossier `WOBA_GESTION` dans Android Studio.
3. Attendre la synchronisation Gradle.
4. Connecter un téléphone Android en USB avec le débogage USB activé, ou démarrer un émulateur.
5. Cliquer sur **Run**.
6. Pour produire l'APK : **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Limites de cette première version
- Fonctionnement hors ligne, un seul utilisateur, devise FCFA.
- Les données sont conservées dans l'espace privé de l'application. La désinstallation efface les données : prévoir une sauvegarde avant usage réel.
- Le solde net affiché correspond aux entrées moins les sorties de la période. Il ne tient pas encore compte d'un solde initial de caisse.
- Pas encore de verrouillage PIN, sauvegarde/restauration, modification/suppression, ni multi-utilisateur.
