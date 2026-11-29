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
- [ ] Créer `ConfigLoader` pour parser `parametersConfig.json`.
- [ ] Créer `DefaultRandomGenerator` (implémentation réelle).
- [ ] Créer `ConsoleRenderer` (affichage simple des étapes).
- [ ] Créer `Main` pour orchestrer l'injection de dépendances et le lancement.

## Phase 4 : Finalisation & Tests
- [ ] Vérifier les scénarios limites (feu dans un coin, grille 1x1, aucune propagation).
- [ ] Afficher le bilan final (statistiques).
