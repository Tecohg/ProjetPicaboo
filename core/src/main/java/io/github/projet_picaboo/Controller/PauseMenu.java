package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.Array;
import io.github.projet_picaboo.Model.Dialogue.Choice;

/** Menu de pause : navigation au clavier. */
public class PauseMenu {

    private static final String[] OPTIONS = { "Reprendre", "Sauvegarder", "Charger" };

    private boolean open;
    private int selection;
    private String message;

    public void open() {
        open = true;
        selection = 0;
        message = "Pause";
    }

    /** @return le numéro de l'option validée, ou -1 */
    public int update() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            open = false;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selection = (selection + OPTIONS.length - 1) % OPTIONS.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selection = (selection + 1) % OPTIONS.length;
        }
        return open && Gdx.input.isKeyJustPressed(Input.Keys.ENTER) ? selection : -1;
    }

    public Array<Choice> getChoices() {
        Array<Choice> choices = new Array<>();
        for (String option : OPTIONS) {
            choices.add(new Choice(option, ""));
        }
        return choices;
    }

    public void close() { open = false; }
    public boolean isOpen() { return open; }
    public int getSelection() { return selection; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
