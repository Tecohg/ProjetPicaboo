
package io.github.projet_picaboo.View;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.graphics.Pixmap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.projet_picaboo.Model.Entity.Player;

/**
 * Dessine le joueur avec la bonne animation.
 * Les images, les touches et les animations sont lues dans data/player.json.
 */
public class PlayerRenderer {

    private final SpriteBatch batch;
    private final List<Texture> textures = new ArrayList<>();

    private final Map<String, Animation<TextureRegion>> animations =
        new HashMap<>();

    private final Map<String, TextureRegion> idleFrames =
        new HashMap<>();

    private final Map<String, Integer> animationKeys =
        new HashMap<>();

    private final Map<String, Integer> controlKeys =
        new HashMap<>();

    private final Map<String, String> movement =
        new HashMap<>();

    private String specialAnimation;
    private float specialTime;
    private float walkTime;

    private final int playerWidth;
    private final int playerHeight;

    /** Lit player.json, puis charge les touches et les animations du joueur. */
    public PlayerRenderer() {

        batch = new SpriteBatch();

        JsonValue json = new JsonReader().parse(
            Gdx.files.internal("data/player.json")
        );

        JsonValue display = json.get("display");
        JsonValue settings = json.get("settings");

        playerWidth = display.getInt("width");
        playerHeight = display.getInt("height");

        chargerControles(json.get("controls"));
        chargerMovement(json.get("movement"));

        chargerAnimations(
            json.get("animations"),
            settings.getFloat("animationSpeed")
        );
    }

    /** Lit les touches de déplacement. Sans réglage dans le JSON, on utilise les flèches. */
    private void chargerControles(JsonValue json) {

        if (json == null) {
            controlKeys.put("up", Input.Keys.UP);
            controlKeys.put("down", Input.Keys.DOWN);
            controlKeys.put("left", Input.Keys.LEFT);
            controlKeys.put("right", Input.Keys.RIGHT);
            return;
        }

        for (JsonValue p = json.child; p != null; p = p.next) {

            int keyCode = getKeyCode(p.asString().toUpperCase());

            if (keyCode != -1) {
                controlKeys.put(p.name, keyCode);
            }
        }
    }

    /** Lit le nom de l'animation de marche de chaque direction. */
    private void chargerMovement(JsonValue json) {

        if (json == null) {
            movement.put("UP", "walkUp");
            movement.put("DOWN", "walkDown");
            movement.put("LEFT", "walkLeft");
            movement.put("RIGHT", "walkRight");
            return;
        }

        for (JsonValue p = json.child; p != null; p = p.next) {
            movement.put(p.name, p.asString());
        }
    }

    /**
     * Charge toutes les animations décrites dans le JSON.
     * @param json la liste des animations
     * @param animationSpeed durée de chaque image, en secondes
     */
    private void chargerAnimations(JsonValue json, float animationSpeed) {

        for (JsonValue p = json.child; p != null; p = p.next) {

            String nom = p.name;
            String chemin = p.getString("file");
            int count = p.getInt("columns", 1);
            boolean loop = p.getBoolean("loop", false);

            Texture texture = new Texture(Gdx.files.internal(chemin));
            textures.add(texture);

            TextureRegion[] images = decouper(texture, chemin, count);

            Animation<TextureRegion> animation = new Animation<>(animationSpeed, images);
            animation.setPlayMode(loop ? Animation.PlayMode.LOOP : Animation.PlayMode.NORMAL);
            animations.put(nom, animation);

            if (movement.containsValue(nom)) {
                idleFrames.put(nom, images[0]);
            }

            String touche = p.getString("key", null);
            if (touche != null) {
                enregistrerTouche(nom, touche);
            }
        }
    }

    /**
     * Découpe une planche d'animation en images. Dans les PNG, le personnage n'est pas toujours
     * au même endroit dans chaque case : on cherche donc les blocs de pixels non transparents,
     * et chaque bloc séparé des autres par du vide devient une image, coupée au plus près.
     * Si on ne trouve aucun bloc, on coupe en "colonnes" cases de même largeur.
     */
    private TextureRegion[] decouper(Texture texture, String chemin, int colonnes) {
        Pixmap pixmap = new Pixmap(Gdx.files.internal(chemin));
        int largeur = pixmap.getWidth();
        int hauteur = pixmap.getHeight();

        List<TextureRegion> images = new ArrayList<>();
        int debut = -1; //début du bloc en cours, -1 s'il n'y en a pas
        for (int x = 0; x <= largeur; x++) {
            boolean visible = x < largeur && colonneVisible(pixmap, x, hauteur);
            if (visible && debut == -1) {
                debut = x;
            } else if (!visible && debut != -1) {
                images.add(new TextureRegion(texture, debut, 0, x - debut, hauteur));
                debut = -1;
            }
        }
        pixmap.dispose();

        if (images.isEmpty()) {
            int n = Math.max(1, colonnes);
            for (int i = 0; i < n; i++) {
                int x = i * largeur / n;
                images.add(new TextureRegion(texture, x, 0, (i + 1) * largeur / n - x, hauteur));
            }
        }
        return images.toArray(new TextureRegion[0]);
    }

    /** @return vrai si au moins un pixel de cette colonne n'est pas transparent */
    private boolean colonneVisible(Pixmap pixmap, int x, int hauteur) {
        for (int y = 0; y < hauteur; y++) {
            if ((pixmap.getPixel(x, y) & 0xFF) != 0) { //les 8 derniers bits = la transparence
                return true;
            }
        }
        return false;
    }

    /** Associe une touche à une animation, si cette touche est encore libre. */
    private void enregistrerTouche(String nomAnimation, String nomTouche) {

        int keyCode = getKeyCode(nomTouche.toUpperCase());

        if (keyCode == -1) {
            return;
        }

        if (animationKeys.containsValue(keyCode)) {
            Gdx.app.error(
                "PlayerRenderer",
                "Touche deja utilisee : " + nomTouche
            );
            return;
        }

        animationKeys.put(nomAnimation, keyCode);
    }

    /** @return le code LibGDX de cette touche, ou -1 si elle est inconnue */
    private int getKeyCode(String nomTouche) {

        try {

            if (nomTouche.length() == 1
                && Character.isDigit(nomTouche.charAt(0))) {

                return Input.Keys.NUM_0
                    + (nomTouche.charAt(0) - '0');
            }

            return Input.Keys.class
                .getField(nomTouche)
                .getInt(null);

        } catch (Exception e) {

            Gdx.app.error(
                "PlayerRenderer",
                "Touche inconnue : " + nomTouche
            );

            return -1;
        }
    }

    /** Lance l'animation spéciale dont la touche vient d'être pressée. */
    public void verifierTouches() {

        for (Map.Entry<String, Integer> entry : animationKeys.entrySet()) {

            if (Gdx.input.isKeyJustPressed(entry.getValue())) {
                specialAnimation = entry.getKey();
                specialTime = 0;
                break;
            }
        }
    }

    /**
     * Dessine le joueur : animation spéciale en cours, sinon marche, sinon image immobile.
     * @param player le joueur à dessiner
     * @param camera la caméra, pour dessiner au bon endroit
     */
    public void render(Player player, OrthographicCamera camera) {

        String direction = player.getDirection().name();
        String walk = movement.get(direction);

        float delta = Gdx.graphics.getDeltaTime();

        TextureRegion currentFrame = null;

        if (specialAnimation != null) {

            Animation<TextureRegion> animation =
                animations.get(specialAnimation);

            if (animation != null) {

                specialTime += delta;
                currentFrame = animation.getKeyFrame(specialTime);

                if (animation.isAnimationFinished(specialTime)) {
                    specialAnimation = null;
                }

            } else {
                specialAnimation = null;
            }

        } else if (player.isMoving()
            && walk != null
            && animations.containsKey(walk)) {

            walkTime += delta;
            currentFrame = animations.get(walk).getKeyFrame(walkTime);

        } else {

            walkTime = 0;
            currentFrame = idleFrames.get(walk);
        }

        if (currentFrame == null) {
            currentFrame = idleFrames.get("walkDown");
        }

        if (currentFrame == null) {
            return;
        }

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        //on garde les proportions de l'image : hauteur fixe, largeur calculée, centré sur le joueur
        float hauteurDessin = playerHeight;
        float largeurDessin = currentFrame.getRegionWidth() * hauteurDessin / currentFrame.getRegionHeight();
        batch.draw(
            currentFrame,
            player.getX() + (playerWidth - largeurDessin) / 2,
            player.getY(),
            largeurDessin,
            hauteurDessin
        );

        batch.end();
    }

    /** @return le code de la touche ("up", "down", "left" ou "right"), ou -1 si elle n'existe pas */
    public int getControlKey(String nom) {
        return controlKeys.getOrDefault(nom.toLowerCase(), -1);
    }

    /** @return true si cette animation existe */
    public boolean hasAnimation(String nom) {
        return animations.containsKey(nom);
    }

    /** @return l'animation qui porte ce nom, ou null si elle n'existe pas */
    public Animation<TextureRegion> getAnimation(String nom) {
        return animations.get(nom);
    }

    /** Lance une animation spéciale. Les marches et les noms inconnus sont ignorés. */
    public void playAnimation(String nom) {

        if (animations.containsKey(nom)
            && !movement.containsValue(nom)) {

            specialAnimation = nom;
            specialTime = 0;
        }
    }

    /** @return la largeur du joueur sur la carte, en pixels */
    public int getPlayerWidth() {
        return playerWidth;
    }

    /** @return la hauteur du joueur sur la carte, en pixels */
    public int getPlayerHeight() {
        return playerHeight;
    }

    /** @return l'image du joueur immobile, de face, ou null si elle manque */
    public TextureRegion getCombatSprite() {
        return idleFrames.get(movement.get("DOWN"));
    }

    /**
     * @param player le joueur
     * @return son image immobile, dans la direction où il regarde
     */
    public TextureRegion getIdleSprite(Player player) {
        String walk = movement.get(player.getDirection().name());
        return idleFrames.getOrDefault(walk, getCombatSprite());
    }

    /** Libère la mémoire graphique. */
    public void dispose() {

        batch.dispose();

        for (Texture texture : textures) {
            texture.dispose();
        }
    }
}
