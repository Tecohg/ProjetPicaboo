package io.github.projet_picaboo.Screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.maps.MapLayer;

import java.util.List;

import io.github.projet_picaboo.Controller.DialoguesController;
import io.github.projet_picaboo.Controller.InputController;
import io.github.projet_picaboo.Controller.MonsterController;
import io.github.projet_picaboo.Loader.DialoguesLoader;
import io.github.projet_picaboo.Loader.MapLoader;
import io.github.projet_picaboo.Main;
import io.github.projet_picaboo.Model.Entity.Entity;
import io.github.projet_picaboo.Model.Entity.Monster;
import io.github.projet_picaboo.Model.Entity.NPC;
import io.github.projet_picaboo.Model.Entity.Player;
import io.github.projet_picaboo.Model.Entity.Warp;
import io.github.projet_picaboo.Model.GameWorld;
import io.github.projet_picaboo.View.DialogueBox;
import io.github.projet_picaboo.View.MonsterRenderer;
import io.github.projet_picaboo.View.NpcRenderer;
import io.github.projet_picaboo.View.PlayerHUD;
import io.github.projet_picaboo.View.PlayerRenderer;

//Arnaud
//Valide Imput
import io.github.projet_picaboo.Controller.ValidationInput;

// Pour Sprite
import com.badlogic.gdx.graphics.g2d.TextureRegion;

// Dialogues
import io.github.projet_picaboo.Model.Dialogue.Dialogue;

// Pour shop
import io.github.projet_picaboo.Controller.ShopController;
import io.github.projet_picaboo.Model.Entity.Marchand;

//Pour le menu et la sauvegarde
import io.github.projet_picaboo.Controller.PauseMenu;
import io.github.projet_picaboo.Loader.SaveManager;
import io.github.projet_picaboo.Model.SaveData;
import io.github.projet_picaboo.Model.Combat.Hero;
import io.github.projet_picaboo.Controller.CombatController;

// objets de soin
import java.util.Set;
import io.github.projet_picaboo.Loader.HealingItemsLoader;
import io.github.projet_picaboo.Model.Combat.CombatAction;
import io.github.projet_picaboo.Model.Dialogue.Choice;

// pour l'équipement
import io.github.projet_picaboo.Loader.EquipmentLoader;

/**
 * Écran d'exploration : affiche la carte, déplace le joueur, gère les passages entre cartes,
 * les dialogues avec les PNJ, et lance un combat quand le joueur touche un monstre.
 * Les contrôleurs détectent ce qui se passe, et cet écran décide quoi faire.
 *
 * @author Raphaël : structure de l'écran, passage au combat et retour sur la carte
 * @author Sarah : joueur, déplacements, collisions, affichage du joueur, des monstres et du HUD
 * @author Sara : chargement des cartes, point d'apparition, passages entre cartes
 * @author Arnaud : affichage des PNJ et dialogues
 */
public class GameScreen extends ScreenAdapter {

    /** Carte chargée au lancement du jeu, et nom du spawn où le joueur apparaît. */
    private static final String CARTE_DEPART = "maps/map1.tmx";
    private static final String SPAWN_DEPART = "player";

    /** Taille de la zone visible, en pixels de la carte (fenêtre de 640x480, donc zoom x2). */
    private static final float VUE_LARGEUR = 320;
    private static final float VUE_HAUTEUR = 240;

    /** Vitesse du joueur, en pixels par seconde. */
    private static final float VITESSE_JOUEUR = 100;

    /** Taille d'un PNJ sur la carte, et distance à laquelle on peut lui parler, en pixels. */
    private static final float TAILLE_PNJ = 32;
    private static final float PORTEE_DIALOGUE = 8;

    private final Main game; //le jeu, permet de changer d'écran

    // --- Carte courante (Sara) : ces attributs changent quand le joueur passe un Warp ---
    private GameWorld world;
    private TiledMap map;
    private List<Rectangle> walls;
    private Array<Monster> monsters;

    // --- Affichage (Raphaël, Sarah, Arnaud) ---
    private final OrthogonalTiledMapRenderer renderer;
    private final OrthographicCamera camera;
    private final OrthographicCamera combatCamera = new OrthographicCamera(320, 240);
    private final PlayerRenderer playerRenderer;
    private final MonsterRenderer monsterRenderer;
    private final NpcRenderer npcRenderer;
    private final PlayerHUD playerHUD;
    private final DialogueBox dialogueBox;

    // --- Joueur et contrôleurs (Sarah) ---
    private final Player player;
    private InputController inputController; //recréé à chaque carte, car il dépend des murs
    private final MonsterController monsterController;

    // --- Dialogues (Arnaud) ---
    private final DialoguesController dialogues;
    private NPC speaker; //le PNJ qui parle en ce moment
    private final ShopController shop;

    // --- Combat (Raphaël) ---
    private Monster monstreIgnore; //monstre qu'on vient de fuir : pas de combat tant qu'on le touche encore

    //Inventaire & Sauvegarde
    private boolean inventoryOpen;
    private final PauseMenu menu = new PauseMenu();
    private final SaveManager saveManager = new SaveManager();
    private String currentMap = CARTE_DEPART;
    private String currentSpawn = SPAWN_DEPART;

    //Objets de soin
    private final Set<String> healingItems = new HealingItemsLoader().load("data/items.json");
    private int itemSelection;
    private String itemMessage = "";

    /**
     * Charge la carte de départ et place le joueur sur son point d'apparition.
     *
     * @param game le jeu, utilisé pour passer à l'écran de combat
     */
    public GameScreen(Main game) {
        this.game = game;

        // --- Chargement de la carte (Sara) ---
        world = new MapLoader().load(CARTE_DEPART, SPAWN_DEPART);
        map = world.getMap();
        walls = world.getWalls();
        monsters = world.getMonsters();
        Gdx.app.log("GameScreen", world.getEntities().size() + " entité(s), " + walls.size() + " mur(s)");

        // --- Caméra et rendu de la carte (Raphaël) ---
        renderer = new OrthogonalTiledMapRenderer(map); //1 pixel de la carte = 1 unité du monde
        camera = new OrthographicCamera();
        camera.setToOrtho(false, VUE_LARGEUR, VUE_HAUTEUR); //false : l'axe Y monte

        // --- Joueur, affichage et contrôleurs (Sarah) ---
        player = new Player(world.getSpawnX(), world.getSpawnY(), VITESSE_JOUEUR);
        playerRenderer = new PlayerRenderer();
        monsterRenderer = new MonsterRenderer();
        playerHUD = new PlayerHUD();
        inputController = new InputController(player, walls, playerRenderer);
        monsterController = new MonsterController();

        // --- PNJ et dialogues (Arnaud) ---
        npcRenderer = new NpcRenderer();
        dialogueBox = new DialogueBox();
        dialogues = new DialoguesController(
            new DialoguesLoader().load("data/dialogues.json"), this::remettreObjet);
        shop = new ShopController(game);
        game.getHero().definirBonus(new EquipmentLoader().load("data/items.json"));
    }

    /**
     * Une frame d'exploration : dialogues, déplacement, passages, contact avec les monstres, puis affichage.
     *
     * @param delta le temps écoulé depuis la frame précédente, en secondes
     */
    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        // --- Dialogues (Arnaud) : le joueur ne bouge pas pendant une conversation ---
        boolean echap = Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
        boolean libre = !dialogues.isActive();
        if (shop.isOpen()) {
            shop.update(player);
        } else if (menu.isOpen()) {
            updateMenu();
        } else if (inventoryOpen) {
            inventoryOpen = !echap;
            updateInventory();
        } else if (libre && echap) {
            menu.open();
        } else if (libre && Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            inventoryOpen = true;
            itemSelection = 0;
            itemMessage = "";
        } else {
            updateDialogue();
        }
        if (!dialogues.isActive() && !shop.isOpen() && !inventoryOpen && !menu.isOpen()) {
            inputController.update(delta);
        } else {
            player.setMoving(false);
        }
        world.update(delta);

        // --- Passage vers une autre carte (Sara) ---
        Warp warp = world.getWarpAt(player.getBounds());
        if (warp != null) {
            changeMap(warp.getTargetMap(), warp.getTargetSpawn());
        }

        // --- Lancement du combat (Raphaël) ---
        //le contrôleur détecte le contact, l'écran décide de lancer le combat
        Monster monstreTouche = monsterController.update(player, monsters);
        if (monstreTouche != null && monstreTouche == monstreIgnore) {
            monstreTouche = null;   //on vient de le fuir : pas de nouveau combat tant qu'on le touche
        } else if (monstreTouche == null) {
            monstreIgnore = null;   //on ne le touche plus : il redevient combattable
        }
        if (monstreTouche != null) {
            game.setScreen(new CombatScreen(game, this, monstreTouche));
            return; //on arrête de dessiner la carte pour cette frame
        }

        // --- Caméra qui suit le joueur (Sarah) ---
        camera.position.set(
            player.getX() + player.getBounds().width / 2,
            player.getY() + player.getBounds().height / 2,
            0
        );
        camera.update();

        // --- Affichage : la carte, les personnages, puis le HUD et la boîte de dialogue par-dessus ---
        renderer.setView(camera);
        renderer.render();
        npcRenderer.render(camera, world.getEntities());
        playerRenderer.render(player, camera);
        monsterRenderer.render(monsters, camera);
        // --- Calque "devant" (Sara) : le feuillage passe par-dessus les personnages ---
        MapLayer devant = map.getLayers().get("devant");
        if (devant != null) {
            renderer.render(new int[] { map.getLayers().getIndex(devant) });
        }
        playerHUD.render(player);
        if (dialogues.isActive()) {
            dialogueBox.render(speaker.getName(), dialogues.getCurrentLine());
            if (dialogues.isShowingChoices()) {
                dialogueBox.renderChoices(dialogues.getChoices(), dialogues.getSelection());
            }
        }
        if (shop.isOpen()) {
            dialogueBox.render(speaker.getName(), shop.getText(player));
            dialogueBox.renderChoices(shop.getChoices(), shop.getSelectionOnPage());
        }
        if (inventoryOpen) {
            renderInventory();
        }
        if (menu.isOpen()) {
            dialogueBox.renderMenu(menu.getMessage(), menu.getChoices(), menu.getSelection());
        }
    }

    private void updateInventory() {
        Hero hero = game.getHero();
        List<String> ids = hero.getObjetsPossedes();
        if (ids.isEmpty()) {
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            itemSelection += ids.size() - 1;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            itemSelection++;
        }
        itemSelection %= ids.size();
        if (!ValidationInput.isPressed()) {
            return;
        }
        String id = ids.get(itemSelection);
        CombatAction item = game.getItemDatabase().create(id);
        if (hero.estEquipement(id)) {
            hero.equiper(id.equals(hero.getArme()) ? "" : id);
            itemMessage = hero.getArme().isEmpty() ? "Arme retirée." : "Arme équipée.";
        } else if (!healingItems.contains(id)) {
            itemMessage = "Seulement en combat.";
        } else if (hero.getPv() == hero.getPvMax()) {
            itemMessage = "PV déjà au maximum.";
        } else if (item != null && hero.retirerObjet(id)) {
            itemMessage = item.execute(hero, hero);
        }
    }

    private void renderInventory() {
        Hero hero = game.getHero();
        List<String> ids = hero.getObjetsPossedes();
        String stats = "PV " + hero.getPv() + "/" + hero.getPvMax()
            + "   Or " + player.getPieces() + "   XP " + player.getExperience()
            + "\nArme : " + nomObjet(hero.getArme()) + "   Attaque " + hero.getAttaque();
        dialogueBox.render("Inventaire (Échap : fermer)  " + itemMessage, stats);

        Array<Choice> page = new Array<>();
        int selected = Math.max(0, Math.min(itemSelection, ids.size() - 1));
        int start = selected - selected % 3;
        for (int i = start; i < Math.min(start + 3, ids.size()); i++) {
            page.add(new Choice(nomObjet(ids.get(i)) + " x" + hero.getQuantite(ids.get(i)), ""));
        }
        dialogueBox.renderChoices(page, selected - start);
    }

    private String nomObjet(String id) {
        if (id.isEmpty()) {
            return "aucune";
        }
        CombatAction objet = game.getItemDatabase().create(id);
        return objet == null ? id : objet.getName();
    }

    /**
     * Dessine le lieu du combat, centré entre le joueur et le monstre.
     *
     * @param monster le monstre affronté
     */
    public void renderCombatBackground(Monster monster) {
        // +16 : demi-tuile, pour viser le centre des personnages
        combatCamera.position.set(
            (player.getX() + monster.getX()) / 2 + 16,
            (player.getY() + monster.getY()) / 2 + 16,
            0);
        combatCamera.update();
        renderer.setView(combatCamera);
        renderer.render();
        npcRenderer.render(combatCamera, world.getEntities());
        renderer.getBatch().begin();
        renderer.getBatch().draw(playerRenderer.getIdleSprite(player),
            player.getX(), player.getY(),
            playerRenderer.getPlayerWidth(), playerRenderer.getPlayerHeight());
        renderer.getBatch().end();
        monsterRenderer.render(monsters, combatCamera);
        MapLayer devant = map.getLayers().get("devant");
        if (devant != null) {
            renderer.render(new int[] { map.getLayers().getIndex(devant) });
        }
    }

//Arnaud
    /**
     * Avec la touche E, parle au PNJ proche ou passe à la réplique suivante.
     * POUR LES DIALOGUES DE SOIN : Rajouter "nom de dialogue de base" + "_soin_plein" et "_soin_refus" (voir la méthode soigner).
     */
    private void updateDialogue() {
        if (dialogues.isShowingChoices()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) dialogues.moveSelection(-1);
            if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) dialogues.moveSelection(1);
        }
        if (!ValidationInput.isPressed()) {
            return;
        }
        if (dialogues.isActive()) {
            String origine = dialogues.getCurrentId(); // avant next()
            Choice choix = dialogues.getSelectedChoice();
            dialogues.next();
            if (choix != null && choix.getSoin() > 0) {
                soigner(choix, origine);
            }
            if (!dialogues.isActive() && speaker instanceof Marchand) {
                shop.open((Marchand) speaker);
            }
            return;
        }
        //zone un peu plus grande que le joueur, pour parler sans chevaucher le PNJ
        Rectangle portee = new Rectangle(player.getBounds());
        portee.set(portee.x - PORTEE_DIALOGUE, portee.y - PORTEE_DIALOGUE,
            portee.width + 2 * PORTEE_DIALOGUE, portee.height + 2 * PORTEE_DIALOGUE);
        for (Entity entity : world.getEntities()) {
            if (entity instanceof NPC
                && portee.overlaps(new Rectangle(entity.getX(), entity.getY(), TAILLE_PNJ, TAILLE_PNJ))) {
                speaker = (NPC) entity;
                dialogues.start(speaker.startConversation());
                return;
            }
        }
    }

    /**
     * Remplace la carte courante par celle du passage, et place le joueur
     * sur le spawn indiqué par le Warp. Le joueur garde son XP et ses pièces.
     *
     * @param target carte à charger
     * @param spawn  nom du point d'apparition
     * @author Sara (modifié par Arnaud (5 premières lignes), 1 param -> 2 params.
     */
    private void changeMap(String target, String spawn) {
        currentMap = target;
        currentSpawn = spawn;
        map.dispose(); //libère l'ancienne carte
        world = new MapLoader().load(target, spawn);
        map = world.getMap();
        walls = world.getWalls();
        monsters = world.getMonsters();
        renderer.setMap(map);
        player.move(world.getSpawnX() - player.getX(), world.getSpawnY() - player.getY());
        inputController = new InputController(player, walls, playerRenderer);
        monstreIgnore = null; //le monstre fui était sur l'ancienne carte
    }

    private void updateMenu() {
        int option = menu.update();
        if (option == 0) {
            menu.close();
        } else if (option == 1) {
            menu.setMessage(saveManager.save(createSave()) ? "Partie sauvegardée" : "Échec");
        } else if (option == 2) {
            SaveData data = saveManager.load();
            if (data != null && data.map != null && Gdx.files.internal(data.map).exists()) {
                applySave(data);
                menu.close();
            } else {
                menu.setMessage("Aucune sauvegarde valide");
            }
        }
        else if (option == 3) {
            CombatController.changerDisposition();
        }
    }

    private SaveData createSave() {
        SaveData data = new SaveData();
        data.map = currentMap;
        data.spawn = currentSpawn;
        data.x = player.getX();
        data.y = player.getY();
        data.experience = player.getExperience();
        data.pieces = player.getPieces();
        data.pv = game.getHero().getPv();
        data.inventaire.putAll(game.getHero().getInventaire());
        data.quetes.addAll(dialogues.getQuetes());
        data.arme = game.getHero().getArme();
        data.combatToutLeBas = CombatController.isToutLeBas();
        return data;
    }

    private void applySave(SaveData data) {
        changeMap(data.map, data.spawn);
        player.move(data.x - player.getX(), data.y - player.getY());
        player.restaurer(data.experience, data.pieces);
        Hero hero = game.getHero();
        hero.debutCombat(); // retire une éventuelle défense
        hero.heal(hero.getPvMax());
        hero.takeDamage(hero.getPvMax() - data.pv);
        hero.viderInventaire();
        data.inventaire.forEach(hero::ajouterObjet);
        dialogues.restaurerQuetes(data.quetes);
        hero.equiper(data.arme);
        CombatController.setToutLeBas(data.combatToutLeBas);
    }

    /** Prend l'objet demandé et donne la récompense. */
    private boolean remettreObjet(Dialogue quete) {
        if (!game.getHero().retirerObjet(quete.getObjetRequis())) {
            return false;
        }
        player.gagnerPieces(quete.getRecompense());
        return true;
    }

    /** Soigne le héros et fait payer, ou joue la réplique de refus de ce soigneur. */
    private void soigner(Choice choix, String origine) {
        Hero hero = game.getHero();
        if (hero.getPv() == hero.getPvMax()) {
            dialogues.start(origine + "_soin_plein");
        } else if (player.depenserPieces(choix.getPrix())) {
            hero.heal(choix.getSoin());
        } else {
            dialogues.start(origine + "_soin_refus");
        }
    }

    /**
     * @return le joueur, pour que le combat puisse lui donner ses récompenses
     * @author Raphaël
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Empêche ce monstre de relancer un combat tant que le joueur le touche encore.
     * Utilisé après une fuite ou une défaite.
     *
     * @param monstre le monstre à ignorer
     * @author Raphaël
     */
    public void ignorer(Monster monstre) {
        monstreIgnore = monstre;
    }

    //Pour les sprites de combat (les deux suivantes)
    /** @return l'image du joueur pour le combat */
    public TextureRegion getHeroSprite() {
        return playerRenderer.getCombatSprite();
    }

    /** @return l'image de ce monstre pour le combat, ou null */
    public TextureRegion getMonsterSprite(Monster monster) {
        return monsterRenderer.getSprite(monster.getEnemyId());
    }

    /** Libère la mémoire graphique de la carte et des affichages. */
    @Override
    public void dispose() {
        map.dispose();
        renderer.dispose();
        playerRenderer.dispose();
        monsterRenderer.dispose();
        npcRenderer.dispose();
        playerHUD.dispose();
        dialogueBox.dispose();
    }
}
