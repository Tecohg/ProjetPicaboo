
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

import java.util.HashMap;
import java.util.Map;

import io.github.projet_picaboo.Model.Entity.Player;

/** Dessine le joueur avec la bonne animation. Tout est lu dans data/player.json. */
public class PlayerRenderer {

    private final SpriteBatch batch;
    private final Texture playerTexture;
    private final TextureRegion[][] frames;

    private final Map<String, Animation<TextureRegion>> animations = new HashMap<>();
    private final Map<String, TextureRegion> idleFrames = new HashMap<>();
    private final Map<String, Integer> animationKeys = new HashMap<>();
    private final Map<String, Integer> controlKeys = new HashMap<>();
    private final Map<String, String> movement = new HashMap<>();

    private String specialAnimation;
    private float specialTime;
    private float walkTime;

    private final int playerWidth;
    private final int playerHeight;

    /** Lit player.json, puis charge et découpe l'image du joueur. */
    public PlayerRenderer() {

        batch = new SpriteBatch();

        JsonValue json = new JsonReader().parse(
            Gdx.files.internal("data/player.json")
        );

        JsonValue sprite = json.get("sprite");
        JsonValue display = json.get("display");
        JsonValue settings = json.get("settings");

        playerTexture = new Texture(
            Gdx.files.internal(sprite.getString("file"))
        );

        playerWidth = display.getInt("width");
        playerHeight = display.getInt("height");

        // Paramètres du découpage
        int frameWidth = sprite.getInt("frameWidth");
        int frameHeight = sprite.getInt("frameHeight");
        int columns = sprite.getInt("columns");
        int rows = sprite.getInt("totalRows");

        int marginX = sprite.getInt("marginX", 0);
        int marginY = sprite.getInt("marginY", 0);
        int spacingX = sprite.getInt("spacingX", 0);
        int spacingY = sprite.getInt("spacingY", 0);

        // Découpage personnalisé
        frames = new TextureRegion[rows][columns];

        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < columns; col++) {

                int x = marginX + col * (frameWidth + spacingX);
                int y = marginY + row * (frameHeight + spacingY);

                if (x + frameWidth > playerTexture.getWidth()
                    || y + frameHeight > playerTexture.getHeight()) {

                    throw new IllegalArgumentException(
                        "Decoupage invalide : ligne " + row
                            + ", colonne " + col
                    );
                }

                frames[row][col] = new TextureRegion(
                    playerTexture,
                    x,
                    y,
                    frameWidth,
                    frameHeight
                );
            }
        }

        // Chargement des touches
        chargerControles(json.get("controls"));

        // Chargement des directions
        chargerMovement(json.get("movement"));

        // Chargement des animations
        chargerAnimations(
            json.get("animations"),
            settings.getFloat("animationSpeed")
        );
    }

    private void chargerControles(JsonValue json) {

        for (JsonValue p = json.child; p != null; p = p.next) {

            int keyCode = getKeyCode(p.asString().toUpperCase());

            if (keyCode != -1) {
                controlKeys.put(p.name, keyCode);
            }
        }
    }

    private void chargerMovement(JsonValue json) {

        for (JsonValue p = json.child; p != null; p = p.next) {
            movement.put(p.name, p.asString());
        }
    }

    private void chargerAnimations(
        JsonValue json,
        float animationSpeed
    ) {

        for (JsonValue p = json.child; p != null; p = p.next) {

            String nom = p.name;

            int row = p.getInt("row");
            int start = p.getInt("start", 0);
            int count = p.getInt("columns");

            boolean loop = p.getBoolean("loop", false);

            if (row < 0 || row >= frames.length
                || start < 0 || count <= 0
                || start + count > frames[row].length) {

                Gdx.app.error(
                    "PlayerRenderer",
                    "Decoupage invalide : " + nom
                );

                continue;
            }

            TextureRegion[] images = new TextureRegion[count];

            for (int i = 0; i < count; i++) {
                images[i] = frames[row][start + i];
            }

            Animation<TextureRegion> animation =
                new Animation<>(animationSpeed, images);

            animation.setPlayMode(
                loop ? Animation.PlayMode.LOOP
                    : Animation.PlayMode.NORMAL
            );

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

    private void enregistrerTouche(
        String nomAnimation,
        String nomTouche
    ) {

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

        for (Map.Entry<String, Integer> entry
            : animationKeys.entrySet()) {

            if (Gdx.input.isKeyJustPressed(entry.getValue())) {

                specialAnimation = entry.getKey();
                specialTime = 0;
                break;
            }
        }
    }

    /**
     * Dessine le joueur : animation spéciale en cours, sinon marche, sinon repos.
     * @param player le joueur à dessiner
     * @param camera la caméra, pour dessiner au bon endroit
     */
    public void render(Player player, OrthographicCamera camera) {

        String direction = player.getDirection().name();
        String walk = movement.get(direction);

        float delta = Gdx.graphics.getDeltaTime();
        TextureRegion currentFrame;

        if (specialAnimation != null) {

            specialTime += delta;

            Animation<TextureRegion> animation =
                animations.get(specialAnimation);

            currentFrame = animation.getKeyFrame(specialTime);

            if (animation.isAnimationFinished(specialTime)) {
                specialAnimation = null;
            }

        } else if (player.isMoving()
            && walk != null
            && animations.containsKey(walk)) {

            walkTime += delta;

            currentFrame =
                animations.get(walk).getKeyFrame(walkTime);

        } else {

            walkTime = 0;

            currentFrame = idleFrames.get(walk);

            if (currentFrame == null) {
                currentFrame = frames[0][0];
            }
        }

        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        batch.draw(
            currentFrame,
            player.getX(),
            player.getY(),
            playerWidth,
            playerHeight
        );

        batch.end();
    }

    /** @return le code de la touche ("up", "down", "left", "right"), ou -1 si elle n'existe pas */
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

    /** Lance une animation spéciale. Les animations de marche et les noms inconnus sont ignorés. */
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

    /** Libère la mémoire graphique. */
    public void dispose() {
        batch.dispose();
        playerTexture.dispose();
    }
}
