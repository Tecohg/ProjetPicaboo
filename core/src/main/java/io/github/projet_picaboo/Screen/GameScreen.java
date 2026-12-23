package io.github.projet_picaboo.Screen;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import io.github.projet_picaboo.Controller.InputController;
import io.github.projet_picaboo.Controller.MonsterController;
import io.github.projet_picaboo.Controller.PieceController;
import io.github.projet_picaboo.Loader.MapLoader;
import io.github.projet_picaboo.Main;
import io.github.projet_picaboo.Model.Entity.Monster;
import io.github.projet_picaboo.Model.Entity.Piece;
import io.github.projet_picaboo.Model.Entity.Player;
import io.github.projet_picaboo.Model.GameWorld;
import io.github.projet_picaboo.View.MonsterRenderer;
import io.github.projet_picaboo.View.PlayerHUD;
import io.github.projet_picaboo.View.PlayerRenderer;
import io.github.projet_picaboo.Model.Entity.Warp; // SARA
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import io.github.projet_picaboo.Controller.DialoguesController;
import io.github.projet_picaboo.Loader.DialoguesLoader;
import io.github.projet_picaboo.Model.Entity.Entity;
import io.github.projet_picaboo.Model.Entity.NPC;
import io.github.projet_picaboo.View.DialogueBox;
import io.github.projet_picaboo.View.NpcRenderer; //Arnaud

import java.util.List;

public class GameScreen extends ScreenAdapter {
    /** VARIABLES **/

    //l'objet contenant la carte de tiled et tous ces elements
    private TiledMap map;
    //le monde courant:  carte, murs, entités, ppo,t de depart: etc
    private GameWorld world;
    //l'objet du renderer
    private final  OrthogonalTiledMapRenderer renderer;

    //l'objet etant la caméra
    private final OrthographicCamera camera;
    //  -----------------Sarah---------------------------
    private List<Piece> pieces;
    private PieceController pieceController;
    private final PlayerHUD playerHUD;

    private float mapWidth;
    private float mapHeight;
    private final Player player;
    private InputController inputController;
    private final PlayerRenderer playerRenderer;
    private List<Rectangle> walls;
    private Array<Monster> monsters;
    //private MonsterLoader monsterLoader;
    private final MonsterRenderer monsterRenderer;
    private final MonsterController monsterController;

    private Monster monstreIgnore; //monstre qu'on vient de fuir : pas de combat tant qu'on le touche encore
    //-------------------------------------------------


    private final Main game; //switch l'ecran

    //Pour les NPCs
    private final NpcRenderer NpcRenderer = new NpcRenderer();
    private final DialogueBox dialogueBox = new DialogueBox();
    private final DialoguesController dialogues =
        new DialoguesController(new DialoguesLoader().load("data/dialogues.json"));
    private NPC speaker;

    public GameScreen(Main game) {
        this.game=game;
        //TmxMapLoader() est un lecteur de fichier, il lit le fichier .tmx (la map sur tiled)
        // AVANT : map = new TmxMapLoader().load("maps/map1.tmx");
        // à la place de charger la carte avec TmxMapLoader, on demande à MapLoader
        //le monde courant : carte, murs, entités, point de départ
        world = new MapLoader().load("maps/map1.tmx", "player");
        map = world.getMap();
        walls = world.getWalls();
        //Test
        for (Object entity : world.getEntities()) {
            System.out.println("Entité : " + entity.getClass().getSimpleName());
        }
        //----------------Sarah---------creation walls--------
        playerHUD = new PlayerHUD();
        this.mapWidth = map.getProperties().get("width", Integer.class)
            * map.getProperties().get("tilewidth", Integer.class);

        this.mapHeight = map.getProperties().get("height", Integer.class)
            * map.getProperties().get("tileheight", Integer.class);
        // j'enlève ça (sara) :
        // monsterLoader = new MonsterLoader();
        // MapLayer entityLayer = map.getLayers().get("entites");
        // monsters = monsterLoader.chargerMonstres(entityLayer);
        monsters = world.getMonsters();
        monsterRenderer = new MonsterRenderer();

        System.out.println("Nombre de monstres : " + monsters.size);
        //-------------------------------------------------------------
        // à la place de faire une boucle qui lit walls, on utilise world.getWalls()
        //walls = new ArrayList<>();

        //MapLayer collisionLayer = map.getLayers().get("collisions");

        /*for (MapObject object : collisionLayer.getObjects()) {
            if (object instanceof RectangleMapObject) {
                Rectangle rectangle =
                    ((RectangleMapObject) object).getRectangle();

                walls.add(rectangle);
            }
        }*/
        System.out.println("Nombre de murs : " + walls.size());

        //-----------------------------------------

        // ...MapRenderer(map) c'est le renderer pour afficher la map il dessine 1px=1 unité
        renderer = new OrthogonalTiledMapRenderer(map);

        //l'objet de la camera.
        camera = new OrthographicCamera();

        //regle la camera en mode orthogonal, mets l'axe y en ascendant et ont mets la taille de la cam
        camera.setToOrtho(false, 320,240);
        //camera au centre
        camera.position.set(240,240,0);

        //  ---------------Sarah et Sara------------------------

        // maintenant on démarre sur le PlayerSpawn de Tiled
        player = new Player(world.getSpawnX(), world.getSpawnY(), 100);

        playerRenderer = new PlayerRenderer();

        inputController = new InputController(
            player,
            walls,
            playerRenderer
        );
        monsterController = new MonsterController();

        //-----------------------------------------------
    }

    @Override
    public void render(float delta) {
        //la frame est effacée
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        //la position et le zoom de la cam est recalculée
        //-----------------Sarah------------------


        //Arnaud
        updateDialogue();
        // Le joueur ne bouge pas pendant une conversation
        if (!dialogues.isActive()) {
            inputController.update(delta);
        }

        world.update(delta);

        // Sara : si le joueur entre dans un passage, on change de carte
        Warp warp = world.getWarpAt(player.getBounds());
        if (warp != null) {
            changeMap(warp);
        }

        //le contrôleur détecte le contact, le game manager décide de lancer le combat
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


        // La caméra suit le joueur
        camera.position.set(
            player.getX() + player.getBounds().width / 2,
            player.getY() + player.getBounds().height / 2,
            0
        );


        camera.update();
        renderer.setView(camera);

        //-------------------------------------------------------
        /*inputController.update(delta);
        //----------------------------------------
        camera.update();
        //le renderer dessine seulement ce que la camera vois
        renderer.setView(camera);
        //le renderer draw les pixels*/
        renderer.render();
        //Arnaud
        NpcRenderer.render(camera, world.getEntities());
        //---------------Sarah-----------------
        playerRenderer.render(player, camera);
        playerHUD.render(player);
        monsterRenderer.render(monsters, camera);
        //--------------------------------------
        //Arnaud
        if (dialogues.isActive()) {
            dialogueBox.render(speaker.getName(), dialogues.getCurrentLine());
        }

    }

    /**
     * Remplace la carte courante par celle du passage, et place le joueur
     * sur le PlayerSpawn de la nouvelle carte. Le joueur garde son XP et ses pièces.
     */
    private void changeMap(Warp warp) {
        map.dispose(); // libère l'ancienne carte
        world = new MapLoader().load(warp.getTargetMap(), warp.getTargetSpawn());
        map = world.getMap();
        walls = world.getWalls();
        monsters = world.getMonsters();
        renderer.setMap(map);
        player.move(world.getSpawnX() - player.getX(), world.getSpawnY() - player.getY());
        inputController = new InputController(player, walls, playerRenderer);
    }

    //Arnaud
    /**
     * Avec la touche E, parle au PNJ proche ou passe à la réplique suivante.
     * */
    private void updateDialogue() {
        if (!Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            return;
        }
        if (dialogues.isActive()) {
            dialogues.next();
            return;
        }
        // Zone un peu plus grande que le joueur, pour parler sans chevaucher le PNJ
        Rectangle reach = new Rectangle(player.getBounds());
        reach.set(reach.x - 8, reach.y - 8, reach.width + 16, reach.height + 16);
        for (Entity entity : world.getEntities()) {
            if (entity instanceof NPC && reach.overlaps(new Rectangle(entity.getX(), entity.getY(), 32, 32))) {
                speaker = (NPC) entity;
                dialogues.start(speaker.startConversation());
                return;
            }
        }
    }


    /** @return le joueur, pour que le combat puisse lui donner ses récompenses */
    public Player getPlayer() {
        return player;
    }

    /** Empêche ce monstre de relancer un combat tant que le joueur le touche encore (après une fuite). */
    public void ignorer(Monster monstre) {
        monstreIgnore = monstre;
    }

    @Override
    public void dispose() {
        //libere la memoire graphique
        map.dispose();
        renderer.dispose();


        //-------------Sarah-----------

        playerRenderer.dispose();
        playerHUD.dispose();
        monsterRenderer.dispose();
        //-------------------------------

        //Pouet (Arnaud)
        NpcRenderer.dispose();
        dialogueBox.dispose();
    }



}
