# Simulation de Propagation d'un Feu de Forêt

Simulation console de la propagation d'un incendie au sein d'une forêt modélisée sous forme de grille 2D. Ce projet implémente un automate cellulaire stochastique à temps discret, entièrement paramétrable via un fichier de configuration externe (ou via l'interface graphique).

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

* **Paramétrage externe :** dimensions de la grille, foyers initiaux et probabilité de propagation chargés depuis `parametersConfig.json`, avec surcharge locale facultative dans `parametersConfig.local.json`.
* **Validation des entrées :** vérification automatique de la cohérence des paramètres au démarrage (dimensions positives, probabilité valide, coordonnées dans les bornes).
* **Reproductibilité optionnelle :** prise en charge d'une `seed` aléatoire facultative pour rejouer exactement le même scénario.
* **Affichage CLI & Statistiques :** suivi visuel de la forêt étape par étape dans le terminal et résumé final (nombre total d'étapes, nombre de cases brûlées, pourcentage de la forêt touché).
* **Experiences Monte-Carlo :** fenêtre graphique permettant de lancer jusqu'à 10 000 simulations sur une grille de probabilités et de comparer les ratios moyens de cases brûlées et intactes.

---

## Configuration

Les paramètres par défaut et la structure partagée sont stockés dans `parametersConfig.json` :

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

Pour personnaliser les valeurs sans modifier le fichier suivi par Git, créez `parametersConfig.local.json` à la racine du projet. Seuls les champs indiqués dans ce fichier remplacent les valeurs par défaut ; les champs absents continuent d'utiliser celles de `parametersConfig.json`. Ce fichier local est ignoré par Git et les modifications effectuées dans l'interface y sont sauvegardées.

---

## Utilisation

### Lancer la simulation

```bash
# Interface graphique
mvn package
java -jar target/fireforest-1.0-SNAPSHOT.jar --gui

# Simulation console avec le fichier par défaut
java -jar target/fireforest-1.0-SNAPSHOT.jar
```

### Lancer les tests

```bash
mvn test
```

### Ouvrir les expériences graphiques

Dans l'interface graphique, utilisez le bouton **Experiences**. Indiquez le nombre de simulations par probabilité et le nombre de points de probabilité (de 0 à 1), puis lancez le calcul. Les courbes rouge et verte représentent respectivement les proportions moyennes de cases brûlées et intactes.

---

## Aperçu technique

L'application repose sur une **architecture hexagonale simplifiée (Ports & Adapters)** afin de garder le moteur de simulation totalement indépendant de la lecture de fichiers et de l'affichage console :

* **Domaine métier isolé** : règles de propagation synchrone, gestion optimisée des cases actives via un ensemble de cases en feu.
* **Inversion de dépendance** : abstraction du générateur aléatoire permettant d'écrire des tests unitaires 100 % déterministes.
* **Pattern Observer** : découplage entre le calcul de la simulation et son rendu en console.

Pour le détail complet de l'architecture, des composants, du diagramme de conception et des choix d'implémentation, consulter la documentation dédiée : **[Récapitulatif Technique](./docs/recap_technique.md)**.