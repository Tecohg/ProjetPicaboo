package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.*;
import io.github.projet_picaboo.Main;
import io.github.projet_picaboo.Model.Dialogue.Choice;
import io.github.projet_picaboo.Model.Entity.*;

/** Gère la navigation et les achats dans une boutique. */
public class ShopController {

    private static final int PAGE_SIZE = 3;

    private final Main game;
    private final Array<String> ids = new Array<>();
    private Marchand marchand;
    private int selection;
    private String message;

    public ShopController(Main game) {
        this.game = game;
    }

    /** Ouvre la boutique, sans les objets absents de items.json. */
    public void open(Marchand seller) {
        ids.clear();
        for (String id : seller.getPrices().orderedKeys()) {
            if (game.getItemDatabase().create(id) != null) {
                ids.add(id);
            }
        }
        marchand = ids.size > 0 ? seller : null;
        selection = 0;
        message = "Que veux-tu ?";
    }

    /** Lit le clavier. À appeler quand la boutique est ouverte. */
    public void update(Player player) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            marchand = null;
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selection = (selection + ids.size - 1) % ids.size;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selection = (selection + 1) % ids.size;
        }
        if (ValidationInput.isPressed()) {
            buy(player, ids.get(selection));
        }
    }

    private void buy(Player player, String id) {
        if (player.depenserPieces(marchand.getPrices().get(id))) {
            game.getHero().ajouterObjet(id, 1);
            message = "Merci pour ton achat !";
        } else {
            message = "Tu n'as pas assez de pièces.";
        }
    }

    /** @return vrai si une boutique est ouverte */
    public boolean isOpen() {
        return marchand != null;
    }

    public String getText(Player player) {
        return message + "\nPièces : " + player.getPieces() + "   (Échap : partir)";
    }

    /** @return les articles de la page affichée */
    public Array<Choice> getChoices() {
        Array<Choice> page = new Array<>();
        int start = selection - selection % PAGE_SIZE;
        for (int i = start; i < Math.min(start + PAGE_SIZE, ids.size); i++) {
            String id = ids.get(i);
            String label = game.getItemDatabase().create(id).getName()
                + " - " + marchand.getPrices().get(id) + " pièces";
            page.add(new Choice(label, ""));
        }
        return page;
    }

    /** @return la position du choix dans la page */
    public int getSelectionOnPage() {
        return selection % PAGE_SIZE;
    }
}
