package io.github.projet_picaboo;


import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.ScreenUtils;


/** {@link com.badlogic.gdx.ApplicationListener} test */
public class Main extends ApplicationAdapter {
    //l'objet contenant la carte de tiled et tous ces elements
    private TiledMap map;
    //l'objet du renderer
    private OrthogonalTiledMapRenderer renderer;

    //l'objet etant la caméra
    private OrthographicCamera camera;

    //initialise les éléments au lancement du jeu
    @Override
    public void create() {
        //TmxMapLoader() est un lecteur de fichier, il lit le fichier .tmx (la map sur tiled)
        map = new TmxMapLoader().load("maps/map1.tmx");

        // ...MapRenderer(map) c'est le renderer pour afficher la map il dessine 1px=1 unité
        renderer = new OrthogonalTiledMapRenderer(map);

        //l'objet de la camera.
        camera = new OrthographicCamera();

        //regle la camera en mode orthogonal, mets l'axe y en ascendant et ont mets la taille de la cam
        camera.setToOrtho(false, 320,240);
        //camera au centre
        camera.position.set(240,240,0);
    }


    //toutes les frames le rendu graphique est executé
    @Override
    public void render() {
        //la frame est effacée
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        //la position et le zoom de la cam est recalculée
        camera.update();
        //le renderer dessine seulement ce que la camera vois
        renderer.setView(camera);
        //le renderer draw les pixels
        renderer.render();

    }

    @Override
    public void dispose() {
        //libere la memoire graphique
        map.dispose();
        renderer.dispose();
    }
}
