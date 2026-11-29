# Simulation de Propagation d'un Feu de Forêt

Simulation console de la propagation d'un incendie au sein d'une forêt modélisée sous forme de grille 2D. Ce projet implémente un automate cellulaire stochastique à temps discret, entièrement paramétrable via un fichier de configuration externe.

---

## Règles de la simulation

La forêt est représentée par une grille de dimensions $h \times l$ où chaque case peut prendre l'un des trois états suivants :

* **Arbre intact (`.`):** peut prendre feu si une case adjacente brûle.
* **En feu (`F`):** brûle à l'étape courante.
* **Cendre (`#`):** a fini de brûler et ne peut plus s'enflammer.

### Déroulement étape par étape

1. **État initial ($t = 0$) :** une ou plusieurs cases définies en configuration sont en feu.
2. **Transition ($t \to t+1$) :** toutes les cases en feu à l'étape $t$ sont traitées simultanément :
   * le feu s'éteint dans la case, qui devient de la **cendre** ;
   * le feu a une probabilité $p \in [0, 1]$ de se propager à chacune de ses **4 cases adjacentes** (haut, bas, gauche, droite) si celles-ci contiennent un arbre intact.
3. **Condition d'arrêt :** la simulation s'arrête dès qu'il n'y a plus aucune case en feu sur la grille.

---

## Fonctionnalités

* **Paramétrage externe :** dimensions de la grille, foyers initiaux et probabilité de propagation chargés depuis un fichier `parametersConfig.json`.
* **Validation des entrées :** vérification automatique de la cohérence des paramètres au démarrage (dimensions positives, probabilité valide, coordonnées dans les bornes).
* **Reproductibilité optionnelle :** prise en charge d'une `seed` aléatoire facultative pour rejouer exactement le même scénario.
* **Affichage CLI & Statistiques :** suivi visuel de la forêt étape par étape dans le terminal et résumé final (nombre total d'étapes, nombre de cases brûlées, pourcentage de la forêt touché).

---

## Configuration

Les paramètres de la simulation sont stockés dans `parametersConfig.json` :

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

| Paramètre | Type | Description |
| :--- | :--- | :--- |
| `height` | Entier ($> 0$) | Hauteur de la grille (nombre de lignes). |
| `width` | Entier ($> 0$) | Largeur de la grille (nombre de colonnes). |
| `propagationProbability` | Décimal ($[0, 1]$) | Probabilité $p$ qu'une case en feu enflamme un voisin intact. |
| `initialFires` | Liste d'objets | Coordonnées `{ "row", "col" }` des cases en feu à $t = 0$. |
| `seed` | Entier ou `null` | *(Optionnel)* Graine aléatoire pour rendre une exécution déterministe. |

---

## Utilisation

*(Adapter les commandes ci-dessous selon la stack choisie)*

### Lancer la simulation

```bash
# Interface graphique
mvn package
java -jar target/fireforest-1.0-SNAPSHOT.jar --gui

# Simulation console avec le fichier par défaut
java -jar target/fireforest-1.0-SNAPSHOT.jar

# Simulation console avec un fichier personnalisé
java -jar target/fireforest-1.0-SNAPSHOT.jar chemin/vers/config.json
```

### Lancer les tests

```bash
mvn test
```

---

## Aperçu technique

L'application repose sur une **architecture hexagonale simplifiée (Ports & Adapters)** afin de garder le moteur de simulation totalement indépendant de la lecture de fichiers et de l'affichage console :

* **Domaine métier isolé** : règles de propagation synchrone, gestion optimisée des cases actives via un ensemble de cases en feu.
* **Inversion de dépendance** : abstraction du générateur aléatoire permettant d'écrire des tests unitaires 100 % déterministes.
* **Pattern Observer** : découplage entre le calcul de la simulation et son rendu en console.

Pour le détail complet de l'architecture, des composants, du diagramme de conception et des choix d'implémentation, consulter la documentation dédiée : **[Récapitulatif Technique](./docs/recap_technique.md)**.

---

## Pistes d'évolution

Grâce au découplage du moteur, plusieurs extensions peuvent être ajoutées facilement sans remettre en cause la structure existante :

* **Vent :** probabilité de propagation pondérée selon la direction (Nord, Sud, Est, Ouest).
* **Types de terrain :** ajout d'états dans `CellState` (ex. rivière infranchissable, végétation humide nécessitant 2 tours pour s'enflammer).
* **Interface graphique :** ajout d'un nouvel adapter implémentant `SimulationObserver` (interface web ou desktop) sans modifier le moteur métier.