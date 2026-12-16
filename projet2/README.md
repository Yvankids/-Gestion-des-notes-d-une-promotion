# Projet 2 — Gestion des notes d'une promotion

Application console Java (TGB Academy — Programme TGB Talent, Java Tome 1).

## Contenu
- `src/` : les quatre classes (`Evaluation`, `Apprenant`, `Promotion`, `GestionNotes`)
- `docs/trace-recette.txt` : trace de la console pour les tests d'acceptation T1 à T8
- `docs/schema-classes.svg` : schéma des classes (attributs et méthodes)

## Lancer avec IntelliJ
1. File > Open, choisir ce dossier.
2. Clic droit sur `src` > Mark Directory as > Sources Root (si ce n'est pas déjà fait).
3. Exécuter `GestionNotes.main`.

## Lancer en ligne de commande
```
mkdir out
javac -encoding UTF-8 -d out src/*.java
java -cp out GestionNotes
```

## Menu
1 Ajouter · 2 Saisir les notes d'une évaluation · 3 Relevé · 4 Classement · 5 Statistiques ·
6 Rechercher un apprenant (bulletin détaillé, facultatif) · 0 Quitter
