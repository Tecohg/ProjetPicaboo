# Projet Picaboo — moteur de RPG 2D

Projet de PCOO (L3 Informatique, Université Côte d'Azur), 2026-2027.

Moteur de RPG en 2D, en vue du dessus, écrit en **Java** avec **LibGDX**. Les combats se jouent au tour par tour, à la manière d'Omori, d'EarthBound ou de Final Fantasy.
Le contenu du jeu (cartes, monstres, actions, objets, dialogues, marchands) est décrit dans **Tiled** et dans des fichiers **JSON**. Pour en ajouter, on ne touche pas au code Java.

## Équipe

- **Raphaël FLEURY-DENAIX** (22316105) : moteur de combat et game manager
- **Arnaud FERRARI** (22405398) : PNJ, dialogues et interface
- **Sara PORTELA-MARQUES** (22206405) : moteur de cartes et wraps.
- **Sarah BOURENNANI** (22510981) : joueur et collisions

## Lancer le jeu

Il faut un **JDK 17 ou supérieur**. Gradle est fourni avec le projet.

- **Windows** : double-cliquer sur `run.bat`
- **Linux / macOS** : lancer `./run.sh` dans un terminal

## Commandes

**Sur la carte**, on se déplace avec les **flèches**. 
On peut parler aux pnj et aux marchand avec **E et Entrée** (nommé par la suite **Valider**).
**I** ouvre l'inventaire. 
**Échap** ouvre le menu pause, d'où on peut reprendre, sauvegarder, charger la partie ou choisir si l'interface de combat s'affiche dans le coin ou sur tout le bas. 
Dans un dialogue, on choisit une réponse avec ↑ / ↓ et on valide avec E. 
Chez un marchand, on choisit un objet avec ↑ / ↓, on l'achète avec Valider, et Échap permet de partir.
Toucher un monstre lance un combat.

**En combat**, on choisit une case avec **← / →** et on valide avec **Valider**. **Échap** ramène au menu principal. Quand le combat est fini, **Valider** ramène sur la carte.
Le menu propose quatre cases : **Action**, **Défendre**, **Item** et **Fuir**. Chaque action coûte ou rapporte de l'**énergie**. Défendre divise par deux les dégâts du prochain coup reçu et rend de l'énergie. S'il y a plus de 4 actions ou objets, le menu défile.

## Modifier les touches pour valider

Il faut se rendre dans le fichier `core/src/main/java/io.github.projet_picaboo/Controller/ValidationInput` et modifier cette partie du code :
```json
/** @return vrai si E ou Entrée vient d'être pressée */
public static boolean isPressed() {
  return Gdx.input.isKeyJustPressed(Input.Keys.E)
    || Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
}
```

Normalement si vous êtes en train de lire ça, c'est que vous vous y connaissez assez pour que ce soit suffisement clair.

## Ajouter du contenu

Tous les fichiers de données sont dans `assets/data/`, et les cartes dans `assets/maps/`.

### Une carte

On crée la carte dans Tiled, avec des tuiles de 32 px, puis on l'enregistre en `.tmx` dans `assets/maps/`. Les tilesets (`.tsx` et leurs images) vont dans `assets/tilesets/`. La carte utilise trois calques d'objets :

- `collisions` : des rectangles que le joueur ne peut pas traverser ;
- `entites` : les points d'apparition du joueur (type `PlayerSpawn`), les monstres et les PNJ ;
- `passages` : des rectangles de type `Warp`, qui mènent à une autre carte.

Un **Warp** a deux propriétés : `targetMap`, la carte d'arrivée (par exemple `maps/map2.tmx`), et `targetSpawn`, le nom du `PlayerSpawn` où le joueur apparaît.
Un calque de tuiles nommé `devant` est dessiné par-dessus le joueur. On y met ce qui doit le cacher, comme le haut d'une arche ou le feuillage d'un arbre.

### Un monstre

Dans Tiled, on ajoute un point de type `Monster` dans le calque `entites`, avec la propriété `enemy`, qui donne sa clé dans `monsters.json`.

Dans `monsters.json`, on décrit ses statistiques, son image et son **comportement**. Le comportement est la liste des actions que le monstre peut choisir. Chacune a un poids (sa chance d'être tirée au sort) et, si on veut, des conditions :

```json
"slime": {
  "name": "Slime", "hp": 30, "attack": 4, "energy": 60, "experience": 10, "pieces": 5,
  "behavior": [
    { "action": "light_attack", "weight": 70 },
    { "action": "poison_dart",  "weight": 30, "ifTargetHasNot": "Poison" },
    { "action": "small_heal",   "weight": 80, "ifHpBelow": 0.3 }
  ],
  "sprite": "BloodMonster_A.png", "frameSize": 100,
  "animations": { "idle": { "row": 0, "frames": 6, "speed": 0.2 } }
}
```

Les conditions possibles sont `ifHpBelow` et `ifTargetHpBelow` (un pourcentage de PV, 0.3 = 30 %), `ifEnergyAbove`, `ifTargetHasNot` et `ifSelfHasNot` (le nom d'un statut). Le monstre ne choisit que des actions qu'il peut payer en énergie. S'il n'en a aucune, il fait une attaque simple.

### Une action de combat

Une action est une **liste d'effets**, écrite dans `actions.json`. On peut combiner autant d'effets qu'on veut :

```json
"venom_strike": {
  "name": "Frappe venimeuse", "energyCost": 40,
  "effects": [
    { "type": "damage",  "power": 0.8 },
    { "type": "defense", "amount": -0.3, "duration": 3, "target": "enemy" },
    { "type": "poison",  "amount": 4,    "duration": 3, "target": "enemy" },
    { "type": "stun",                    "duration": 1, "target": "enemy" }
  ]
}
```

Les effets immédiats sont :

- `damage` : des dégâts, égaux à l'attaque de l'utilisateur multipliée par `power` ;
- `heal` : rend `amount` PV à l'utilisateur ;
- `defend` : divise par deux les dégâts du prochain coup reçu ;
- `energy` : rend `amount` points d'énergie à l'utilisateur ;
- `cleanse` : retire un statut, donné par `status` (par exemple `"Poison"`).

Les statuts durent `duration` tours et visent `target`, `"enemy"` (par défaut) ou `"self"` :

- `poison` : le porteur perd `amount` PV au début de chacun de ses tours ;
- `regeneration` : le porteur récupère `amount` PV au début de chacun de ses tours ;
- `defense` : avec un `amount` positif, le porteur subit moins de dégâts, et avec un `amount` négatif, il en subit plus (0.3 = 30 %) ;
- `stun` : le porteur passe son tour.

Pour donner une action au héros, il suffit d'ajouter sa clé dans la liste `actions` de `hero.json`. On peut aussi la donner à un monstre, dans son `behavior`.

### Un objet

Les objets sont écrits dans `items.json`, au même format que les actions, mais sans coût en énergie. Utiliser un objet prend le tour, et l'objet disparaît de l'inventaire.

```json
"antidote": { "name": "Antidote", "effects": [ { "type": "cleanse", "status": "Poison" } ] }
```

Les objets de départ sont donnés dans `hero.json`, par exemple `"items": { "potion": 3, "antidote": 2 }`.

### Butin, objets de quête et armes

Dans `monsters.json`, `drops` liste les objets qu'un monstre peut lâcher, chacun avec sa chance entre 0 et 1. Dans `items.json`, un objet avec `"effects": []` ne peut pas être utilisé en combat. Avec `bonusAttaque`, c'est une arme, qu'on équipe depuis l'inventaire.

### Un PNJ et ses dialogues

Dans Tiled, on ajoute un point de type `Npc` dans le calque `entites`, avec deux propriétés (bouton + Add Property dans Tiled) : `dialogue`, la ou les clés de ses répliques dans `dialogues.json` (séparées par des virgules), et `sprite`, son image, rangée dans `assets/Sprites/`. Ses animations se règlent dans `npcs.json`.

Dans `dialogues.json`, une réplique peut être une simple liste de phrases, ou proposer des choix qui mènent à d'autres répliques :

```json
"nabot": {
  "lines": ["Yo, tu veux quoi ?"],
  "choices": [ { "text": "Où aller ?", "next": "nabot_chemin" }, { "text": "Rien.", "next": "nabot_colere" } ]
}
```

### Un marchand

Un marchand est un PNJ qui a en plus la propriété `shop`. Elle donne la clé de sa boutique dans `shops.json`, qui liste les objets vendus et leur prix en pièces :

```json
"arnaqueur_village": { "potion": 25, "boisson_energie": 40, "antidote": 25 }
```

### Un soigneur

Un soigneur est un PNJ ordinaire (type `Npc`, avec `dialogue` et `sprite`). Ce sont les choix de son dialogue qui le rendent soigneur : `soin` indique les PV rendus et `prix` le coût en pièces. Le montant et le prix s'affichent automatiquement à côté du choix.

```json
"rebouteuse": {
  "lines": ["Besoin d'une remise en forme ?"],
  "choices": [
    { "text": "Petit soin", "next": "rebouteuse_petit_soin", "prix": 10, "soin": 20 },
    { "text": "Non merci", "next": "" }
  ]
},
"rebouteuse_petit_soin": ["Rien n'vaut une bonne bouteille !"],
"rebouteuse_soin_plein": ["T'es déjà en pleine forme !"],
"rebouteuse_soin_refus": ["J'bosse pas gratis !"]
```

Les répliques `_soin_plein` (PV au maximum) et `_soin_refus` (pas assez de pièces) doivent commencer par la clé du dialogue qui propose les soins. Un dialogue affiche au maximum trois choix.

### Une quête

Dans `dialogues.json`, un dialogue avec `objetRequis` est une quête. `sinon` est la demande, `lines` la réplique de réussite, `apres` la réplique une fois la quête finie et `recompense` les pièces données. La première conversation donne la quête, qui ne se valide qu'une fois.

### Le héros

`hero.json` contient ses statistiques de combat, ses actions et ses objets de départ. `player.json` contient ses animations sur la carte : une planche PNG par animation, avec les images posées côte à côte. Le moteur trouve tout seul où se trouve chaque image dans la planche.

## Organisation du code

Le code est dans `core/src/main/java/io/github/projet_picaboo/` et suit l'architecture **MVC** :

- `Model` : les données et les règles (entités de la carte, combat, effets, statuts, comportement des monstres) ;
- `View` : l'affichage (carte, joueur, monstres, PNJ, HUD, dialogues, écran de combat) ;
- `Controller` : le clavier, les collisions, le combat, les marchands et le menu pause ;
- `Loader` : la lecture des cartes Tiled et des fichiers JSON ;
- `Screen` : les écrans du jeu, l'exploration (`GameScreen`) et le combat (`CombatScreen`).

Le projet utilise plusieurs patrons de conception : **State** pour les écrans, **Command** pour les actions et les effets de combat, **Strategy** pour le comportement des monstres, et **Factory** pour créer les entités, les actions et les ennemis à partir de Tiled et du JSON.
