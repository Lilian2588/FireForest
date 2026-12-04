# Roadmap - Projet FireForest (MVP)

Ce document définit les étapes de développement pour construire la simulation de feu de forêt en suivant l'architecture hexagonale définie dans `recap_technique.md`.

## Phase 1 : Socle du Domaine (Core)
- [x] Créer `CellState` (Enum : TREE, BURNING, ASH).
- [x] Créer `Position` (Value Object avec calcul des voisins).
- [x] Créer `SimulationConfig` (Data class avec validation : height/width > 0, proba 0-1).
- [x] Créer `Forest` (Gestion de la grille et maintien du `Set<Position>` des `burningCells`).

## Phase 2 : Moteur de Simulation
- [x] Définir l'interface `RandomGenerator` et `SimulationObserver` (Ports).
- [x] Implémenter `SimulationEngine` avec la logique de mise à jour synchrone.
- [x] Implémenter des tests unitaires pour `SimulationEngine` (avec mocks pour le random).

## Phase 3 : Infrastructure & Assemblage
- [x] Créer `ConfigLoader` pour parser `parametersConfig.json`.
- [x] Créer `DefaultRandomGenerator` (implémentation réelle).
- [x] Créer `ConsoleRenderer` (affichage simple des étapes).
- [x] Créer `Main` pour orchestrer l'injection de dépendances et le lancement.

## Phase 4 : Finalisation & Tests
- [x] Vérifier les scénarios limites (feu dans un coin, grille 1x1, aucune propagation).
- [x] Afficher le bilan final (statistiques).

## Phase 5 : Interface graphique
- [x] Choisir et intégrer une bibliothèque GUI compatible avec le projet Java (par exemple JavaFX), en conservant la séparation domaine / infrastructure.
- [x] Ajouter dans l'interface un réglage `timeStep` (délai entre deux étapes, en millisecondes), modifiable pour la simulation en cours et validé par le GUI ; ce réglage reste propre à l'interface et n'est pas ajouté à `parametersConfig.json` ni à `SimulationConfig`.
- [x] Créer un écran de configuration permettant de modifier la hauteur, la largeur, la probabilité de propagation, les foyers initiaux et la seed avant de lancer une simulation, en chargeant et sauvegardant ces paramètres via `parametersConfig.json`.
- [x] Valider les paramètres saisis dans l'interface et afficher clairement les erreurs avant le lancement.
- [x] Créer un rendu graphique de la grille qui distingue visuellement les arbres, les cases en feu et les cendres.
- [x] Afficher la progression de la simulation en temps réel, en respectant le timestep réglé dans le GUI et sans bloquer le fil d'exécution de l'interface.
- [x] Ajouter les commandes nécessaires pour démarrer, mettre en pause et réinitialiser la simulation.
- [x] Afficher en fin de simulation un bilan équivalent à celui de la CLI : nombre d'étapes, nombre de cases brûlées et pourcentage de la forêt touché (ex. `Bilan : 2 etapes, 2 cases brulees (50.00%)`).
- [x] Ajouter des tests pour la configuration du timestep, le rendu des états, les commandes de simulation et le calcul du bilan.
- [x] Mettre à jour le README avec les instructions de configuration et de lancement de l'interface graphique.

## Phase 6 : Amélioration de l'interface graphique 
- [x] Ajout d'une fenetre dans le moteur graphique qui permet de faire un certains nombres d'expériences genre 1000 et traces le graphique de ratio de brulés, intact selon la proba de propagation du feu