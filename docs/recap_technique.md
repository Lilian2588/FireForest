# Récapitulatif Technique — Simulation de Propagation d'un Feu de Forêt

Ce document présente les choix d'architecture, la conception des composants, la stack technique recommandée et les points clés d'implémentation pour l'exercice de simulation de feu de forêt.

## 1. Choix d'Architecture

### Architecture Hexagonale simplifiée (Ports & Adapters)

L'objectif principal est d'isoler strictement la **logique métier** (les règles de propagation du feu) des **détails d'infrastructure** (lecture du fichier de configuration, affichage console, génération aléatoire).

L'application s'articule autour de trois couches :

* **Domaine (Core) :** Contient uniquement les règles de la simulation (`Forest`, `SimulationEngine`, `CellState`, `Position`, `SimulationConfig`). Aucune dépendance vers le système de fichiers ou la console.

* **Ports (Interfaces) :** Définissent les contrats de communication avec l'extérieur (`RandomGenerator` pour l'aléatoire, `SimulationObserver` pour l'observation des étapes).

* **Adapters (Infrastructure) :** Implémentent les ports et gèrent les entrées/sorties (`ConfigLoader` pour lire le JSON, `DefaultRandomGenerator` pour le tirage réel, `ConsoleRenderer` pour l'affichage CLI).

## 2. Composants et Responsabilités

| Composant | Type | Responsabilité | 
| ----- | ----- | ----- | 
| **`CellState`** | `Enum` | Définit les 3 états exclusifs d'une case : `TREE`, `BURNING`, `ASH`. Rend les états impossibles non représentables (contrairement à deux booléens `isBurning`/`isBurnt`). | 
| **`Position`** | Value Object | Représente une coordonnée immuable `(row, col)`. Calcule les 4 voisins adjacents dans les bornes de la grille (`neighbors()`). | 
| **`SimulationConfig`** | Objet métier | Porte les paramètres chargés en mémoire (`height`, `width`, `propagationProbability`, `initialFires`, `seed` optionnelle) et valide leur cohérence dès la construction (*Fail-Fast*). | 
| **`Forest`** | Entité | Encapsule la grille et maintient un `Set<Position>` des cases actuellement en feu (`burningCells`) pour éviter de parcourir toute la grille à chaque tour. | 
| **`SimulationEngine`** | Service métier | Orchestre le déroulement temporel (`step()`, `run()`, `isFinished()`). Applique les transitions de manière synchrone. | 
| **`RandomGenerator`** | Interface (Port) | Abstrait le tirage aléatoire (`shouldPropagate(p)`). Permet d'injecter un mock déterministe dans les tests unitaires. | 
| **`DefaultRandomGenerator`** | Adapter | Implémentation standard utilisant le générateur aléatoire natif du langage (avec support d'une `seed` optionnelle pour la reproductibilité). | 
| **`SimulationObserver`** | Interface (Port) | Reçoit les notifications à chaque étape (`onStep`) et en fin de simulation (`onFinished`). | 
| **`ConsoleRenderer`** | Adapter | Implémente `SimulationObserver` pour afficher la grille en console (ex. `.` arbre, `F` feu, `#` cendre) et un bilan final (nombre d'étapes, pourcentage brûlé). | 
| **`ConfigLoader`** | Adapter | Lit et parse le fichier externe `config.json` pour instancier `SimulationConfig`. | 

## 3. Stack Technique

Le projet ne nécessite pas de framework lourd. Privilégier un langage typé, des bibliothèques standards et un framework de test unitaire éprouvé. Voici trois options solides selon le contexte de l'entretien :

### Option A : Java (21+)

* **Build & Dépendances :** Maven ou Gradle.

* **JSON :** Jackson (`jackson-databind`) ou Gson.

* **Tests :** JUnit 5 + AssertJ.

* **Atouts :** `record` natifs pour `Position` et `SimulationConfig`, typage strict, très apprécié en entretien backend.

## 4. Format du Fichier de Configuration

Fichier `parametersConfig.json` placé à la racine :

