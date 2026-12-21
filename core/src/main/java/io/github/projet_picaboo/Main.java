package io.github.projet_picaboo;


import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
//--------------------Sarah--------------------------
import io.github.projet_picaboo.View.*;
import com.badlogic.gdx.Gdx;
import java.util.ArrayList;
import io.github.projet_picaboo.Model.Entity.*;
import io.github.projet_picaboo.Controller.*;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;

import com.badlogic.gdx.utils.Array;
// import io.github.projet_picaboo.Loader.MonsterLoader;
import io.github.projet_picaboo.Loader.MapLoader;
import io.github.projet_picaboo.Model.GameWorld;


import java.util.ArrayList;
import java.util.List;

//---------------------------------------------------

/** {@link com.badlogic.gdx.ApplicationListener} test */
public class Main extends ApplicationAdapter {


    //l'objet contenant la carte de tiled et tous ces elements
    private TiledMap map;
    //le monde courant : carte, murs, entités, point de départ
    private GameWorld world;
    //l'objet du renderer
    private OrthogonalTiledMapRenderer renderer;

    //l'objet etant la caméra
    private OrthographicCamera camera;
  //  -----------------Sarah---------------------------
  private List<Piece> pieces;
    private PieceController pieceController;
    private PlayerHUD playerHUD;

    private float mapWidth;
    private float mapHeight;
    private Player player;
    private InputController inputController;
    private PlayerRenderer playerRenderer;
    private List<Rectangle> walls;
    private Array<Monster> monsters;
    //private MonsterLoader monsterLoader;
    private MonsterRenderer monsterRenderer;
    private MonsterController monsterController;
    //-------------------------------------------------

    //initialise les éléments au lancement du jeu
    @Override
    public void create() {
        //TmxMapLoader() est un lecteur de fichier, il lit le fichier .tmx (la map sur tiled)
        // AVANT : map = new TmxMapLoader().load("maps/map1.tmx");
        // à la place de charger la carte avec TmxMapLoader, on demande à MapLoader
        world = new MapLoader().load("maps/map1.tmx");
        map = world.getMap();
        walls = world.getWalls();
        //----------------Sarah---------creation walls--------
        playerHUD = new PlayerHUD();
        float mapWidth = map.getProperties().get("width", Integer.class)
            * map.getProperties().get("tilewidth", Integer.class);

        float mapHeight = map.getProperties().get("height", Integer.class)
            * map.getProperties().get("tileheight", Integer.class);
        // j'enlève ça - sara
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

      //  ---------------Sarah------------------------
        // AVANT : player = new Player(240, 240, 100);
        // maintenant on démarre sur le PlayerSpawn de Tiled
        player = new Player(world.getSpawnX(), world.getSpawnY(), 100);


        playerRenderer = new PlayerRenderer();
        inputController = new InputController(player, walls);
        monsterController = new MonsterController();

        //-----------------------------------------------
    }


    //toutes les frames le rendu graphique est executé
    @Override
    public void render() {
        //la frame est effacée
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        //la position et le zoom de la cam est recalculée
        //-----------------Sarah------------------
        float delta = Gdx.graphics.getDeltaTime();


        //------------------Sarah------------------------------
        inputController.update(delta);

        monsterController.update(player, monsters);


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
        //---------------Sarah-----------------
        playerRenderer.render(player, camera);
        playerHUD.render(player);
        monsterRenderer.render(monsters, camera);
        //--------------------------------------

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
    }
}
