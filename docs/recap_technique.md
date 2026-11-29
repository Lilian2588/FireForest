# Récapitulatif Technique — Simulation de Propagation d'un Feu de Forêt

Ce document décrit l'architecture et l'implémentation actuelles du simulateur de feu de forêt, qui propose une interface en ligne de commande et une interface graphique Swing.

## 1. Choix d'Architecture

### Architecture Hexagonale simplifiée (Ports & Adapters)

L'objectif est d'isoler la **logique métier** (les règles de propagation du feu) des **détails d'infrastructure** (lecture et sauvegarde de la configuration, affichage console ou graphique, génération aléatoire).

L'application s'articule autour de trois couches :

* **Domaine (Core) :** Contient uniquement les règles de la simulation (`Forest`, `SimulationEngine`, `CellState`, `Position`, `SimulationConfig`). Aucune dépendance vers le système de fichiers ou la console.

* **Ports (Interfaces) :** Définissent les contrats de communication avec l'extérieur (`RandomGenerator` pour l'aléatoire, `SimulationObserver` pour l'observation des étapes).

* **Adapters (Infrastructure) :** Gèrent les entrées/sorties (`ConfigLoader` pour le JSON, `DefaultRandomGenerator` pour l'aléatoire, `ConsoleRenderer` pour la CLI et `FireForestFrame` pour l'interface graphique).

## 2. Composants et Responsabilités

| Composant | Type | Responsabilité | 
| ----- | ----- | ----- | 
| **`CellState`** | `Enum` | Définit les 3 états exclusifs d'une case : `TREE`, `BURNING`, `ASH`. Rend les états impossibles non représentables (contrairement à deux booléens `isBurning`/`isBurnt`). | 
| **`Position`** | Value Object | Représente une coordonnée immuable `(row, col)`. Calcule les 4 voisins adjacents dans les bornes de la grille (`neighbors()`). | 
| **`SimulationConfig`** | Objet métier | Porte les paramètres chargés en mémoire (`height`, `width`, `propagationProbability`, `initialFires`, `seed` optionnelle) et valide leur cohérence dès la construction (*Fail-Fast*). | 
| **`Forest`** | Entité | Encapsule la grille et maintient un `Set<Position>` des cases actuellement en feu (`burningCells`) pour éviter de parcourir toute la grille à chaque tour. | 
| **`SimulationEngine`** | Service métier | Orchestre le déroulement temporel (`step()`, `run()`, `isFinished()`). Applique les transitions de manière synchrone. | 
| **`RandomGenerator`** | Interface (Port) | Abstrait le tirage aléatoire (`shouldPropagate(p)`). Permet d'injecter un mock déterministe dans les tests unitaires. | 
| **`DefaultRandomGenerator`** | Adapter | Implémentation standard du tirage aléatoire avec support d'une `seed` optionnelle pour la reproductibilité. |
| **`SimulationObserver`** | Interface (Port) | Reçoit les notifications à chaque étape (`onStep`) et en fin de simulation (`onFinished`). | 
| **`ConsoleRenderer`** | Adapter | Implémente `SimulationObserver` pour afficher la grille en console (ex. `.` arbre, `F` feu, `#` cendre) et un bilan final (nombre d'étapes, pourcentage brûlé). | 
| **`ConfigLoader`** | Adapter | Charge `parametersConfig.json` dans un `SimulationConfig` et peut enregistrer une configuration dans ce fichier. |
| **`FireForestFrame`** | Adapter graphique | Construit l'écran Swing de configuration, affiche la grille et pilote les commandes de simulation. |
| **`GuiSimulationSupport`** | Support GUI | Valide et convertit les champs saisis et associe une couleur à chaque état. |
| **`SimulationControls`** | Support GUI | Représente l'état des commandes graphiques : `READY`, `RUNNING`, `PAUSED` ou `FINISHED`. |
| **`SimulationSummary`** | Support d'infrastructure | Calcule les statistiques de fin et formate le même bilan pour la CLI et l'interface graphique. |

## 3. Stack Technique

* **Langage :** Java, compilé avec la cible Java 25.
* **Build :** Maven.
* **Interface graphique :** Swing, fourni avec le JDK ; aucun framework GUI externe n'est requis.
* **JSON :** Gson 2.13.2.
* **Tests :** JUnit Jupiter 5.11.4.
* **Packaging :** le plugin Maven Shade produit un JAR exécutable qui inclut les dépendances.

## 4. Format du Fichier de Configuration

Fichier `parametersConfig.json` placé à la racine :

```json
{
  "height": 10,
  "width": 15,
  "propagationProbability": 0.55,
  "initialFires": [
    { "row": 5, "col": 7 },
    { "row": 2, "col": 3 }
  ],
  "seed": null
}
```

`height` et `width` doivent être strictement positifs, la probabilité doit être comprise entre 0 et 1, et chaque foyer doit se trouver dans les limites de la grille. La configuration doit contenir au moins un foyer. `seed` est un entier facultatif ou `null`.

Le délai graphique `timeStep` est exprimé en millisecondes et reste propre à l'interface : il n'est pas stocké dans ce JSON ni dans `SimulationConfig`. L'interface accepte un délai compris entre 10 et 10 000 ms.

## 5. Interface graphique

`Main` lance l'interface lorsque l'argument `--gui` est fourni. Le reste de la simulation utilise les mêmes `SimulationConfig`, `SimulationEngine` et `RandomGenerator` que la CLI.

L'écran Swing permet de modifier la hauteur, la largeur, la probabilité, les coordonnées des foyers et la seed. Les coordonnées sont saisies sous la forme `ligne,colonne`; plusieurs foyers sont séparés par des points-virgules, par exemple `0,0;2,3`. La configuration est chargée à l'ouverture et sauvegardée dans `parametersConfig.json` au démarrage d'une nouvelle simulation. Les erreurs de saisie sont affichées dans la fenêtre avant le lancement.

La grille distingue les arbres (vert), les cases en feu (rouge) et les cendres (gris). Un `javax.swing.Timer` déclenche chaque étape selon le timestep. Les boutons permettent de démarrer ou reprendre, mettre en pause et réinitialiser. À la fin, l'interface affiche le nombre d'étapes, les cases brûlées et leur pourcentage, selon le même format de bilan que la CLI.

Les callbacks du timer Swing s'exécutent sur le fil d'événements de l'interface. Pour de très grandes grilles, le calcul d'une étape et la reconstruction des cellules graphiques peuvent donc ralentir temporairement l'interface.

## 6. Exécution

Depuis la racine du projet :

```bash
# Compiler, lancer les tests et construire le JAR exécutable
mvn package

# Lancer l'interface graphique
java -jar target/fireforest-1.0-SNAPSHOT.jar --gui

# Lancer la simulation CLI avec la configuration par défaut
java -jar target/fireforest-1.0-SNAPSHOT.jar

# Lancer la CLI avec un fichier de configuration personnalisé
java -jar target/fireforest-1.0-SNAPSHOT.jar chemin/vers/config.json

# Exécuter uniquement les tests
mvn test
```

