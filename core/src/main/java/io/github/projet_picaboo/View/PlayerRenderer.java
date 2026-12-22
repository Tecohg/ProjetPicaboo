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

/**
 * Dessine le joueur à partir de data/player.json.
 * Marche : animations "walkDown", "walkLeft", "walkRight", "walkUp".
 * Toute autre animation du JSON est jouée seulement si elle a une touche (xxxKey).
 */
public class PlayerRenderer {

    private final SpriteBatch batch;
    private final Texture playerTexture;
    private final TextureRegion[][] frames;

    private final Map<String, Animation<TextureRegion>> animations = new HashMap<>();
    private final Map<String, TextureRegion> idleFrames = new HashMap<>();
    private final Map<String, Integer> animationKeys = new HashMap<>();

    private String specialAnimation; // animation déclenchée par une touche (null = aucune)
    private float specialTime;
    private float walkTime;

    private final int playerWidth;
    private final int playerHeight;

    public PlayerRenderer() {
        batch = new SpriteBatch();

        JsonValue json = new JsonReader().parse(Gdx.files.internal("Data/player.json"));

        playerTexture = new Texture(Gdx.files.internal(json.getString("sprite")));
        playerWidth = json.getInt("playerWidth");
        playerHeight = json.getInt("playerHeight");

        frames = TextureRegion.split(
            playerTexture, json.getInt("frameWidth"), json.getInt("frameHeight"));

        chargerAnimations(json, json.getFloat("animationSpeed"));
    }

    /**
     * Parcourt le JSON : chaque propriété "xxxRow" définit une animation "xxx".
     * Une animation qui n'est pas une marche et qui n'a pas de touche est ignorée.
     */
    private void chargerAnimations(JsonValue json, float animationSpeed) {
        for (JsonValue p = json.child; p != null; p = p.next) {
            if (!p.name.endsWith("Row")) {
                continue;
            }

            String nom = p.name.substring(0, p.name.length() - 3);
            boolean estMarche = nom.startsWith("walk");
            String nomTouche = json.getString(nom + "Key", null);

            // Pas une marche et pas de touche : on ne fait rien
            if (!estMarche && nomTouche == null) {
                Gdx.app.log("PlayerRenderer", nom + " ignoree (pas de touche)");
                continue;
            }

            int row = p.asInt();
            int start = json.getInt(nom + "Start", 0);
            int count = json.getInt(nom + "Columns", 0);

            if (row < 0 || row >= frames.length || count <= 0
                || start + count > frames[row].length) {
                Gdx.app.error("PlayerRenderer", "Ligne ou colonnes invalides : " + nom);
                continue;
            }

            TextureRegion[] images = new TextureRegion[count];
            for (int i = 0; i < count; i++) {
                images[i] = frames[row][start + i];
            }

            Animation<TextureRegion> animation = new Animation<>(animationSpeed, images);
            animation.setPlayMode(estMarche ? Animation.PlayMode.LOOP
                : Animation.PlayMode.NORMAL);
            animations.put(nom, animation);

            if (estMarche) {
                idleFrames.put(nom, images[0]); // image affichée à l'arrêt
            } else {
                enregistrerTouche(nom, nomTouche);
            }
        }
    }

    /** Associe une touche à une animation (en vérifiant qu'elle existe et est libre). */
    private void enregistrerTouche(String nomAnimation, String nomTouche) {
        int keyCode = getKeyCode(nomTouche.toUpperCase());

        if (keyCode == -1) {
            return;
        }
        if (animationKeys.containsValue(keyCode)) {
            Gdx.app.error("PlayerRenderer", "Touche deja utilisee : " + nomTouche);
            return;
        }
        animationKeys.put(nomAnimation, keyCode);
        Gdx.app.log("PlayerRenderer", nomAnimation + " -> " + nomTouche);
    }

    /** Convertit un nom ("SPACE", "A", "5"...) en code de touche LibGDX, ou -1. */
    private int getKeyCode(String nomTouche) {
        try {
            if (nomTouche.length() == 1 && Character.isDigit(nomTouche.charAt(0))) {
                return Input.Keys.NUM_0 + (nomTouche.charAt(0) - '0');
            }
            return Input.Keys.class.getField(nomTouche).getInt(null);
        } catch (Exception e) {
            Gdx.app.error("PlayerRenderer", "Touche inconnue : " + nomTouche);
            return -1;
        }
    }

    /** Lance l'animation de la touche pressée (si une touche est pressée). */
    public void verifierTouches() {
        for (Map.Entry<String, Integer> entry : animationKeys.entrySet()) {
            if (Gdx.input.isKeyJustPressed(entry.getValue())) {
                specialAnimation = entry.getKey();
                specialTime = 0;
                break;
            }
        }
    }

    public void render(Player player, OrthographicCamera camera) {
        // DOWN -> "walkDown", LEFT -> "walkLeft"... (marche avec toute valeur de l'enum)
        String dir = player.getDirection().name();
        String walk = "walk" + dir.charAt(0) + dir.substring(1).toLowerCase();

        float delta = Gdx.graphics.getDeltaTime();
        TextureRegion currentFrame;

        if (specialAnimation != null) {
            // Animation déclenchée par une touche : elle va jusqu'au bout
            specialTime += delta;
            Animation<TextureRegion> animation = animations.get(specialAnimation);
            currentFrame = animation.getKeyFrame(specialTime);
            if (animation.isAnimationFinished(specialTime)) {
                specialAnimation = null;
            }
        } else if (player.isMoving() && animations.containsKey(walk)) {
            walkTime += delta;
            currentFrame = animations.get(walk).getKeyFrame(walkTime);
        } else {
            walkTime = 0;
            currentFrame = idleFrames.get(walk);
            if (currentFrame == null) {
                currentFrame = frames[0][0];
            }
        }

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(currentFrame, player.getX(), player.getY(), playerWidth, playerHeight);
        batch.end();
    }

    public void dispose() {
        batch.dispose();
        playerTexture.dispose();
    }
}
