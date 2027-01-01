package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.*;
import io.github.projet_picaboo.Model.Dialogue.*;

/** Gère le déroulement d'un dialogue et le choix du joueur. */
public class DialoguesController {

    private final ObjectMap<String, Dialogue> dialogues;
    private Dialogue current;
    private int index;
    private int selection;
    private String currentId;

    public DialoguesController(ObjectMap<String, Dialogue> dialogues) {
        this.dialogues = dialogues;
    }

    /** @param id clé du dialogue à commencer. */
    public void start(String id) {
        currentId = id;
        current = dialogues.get(id);
        index = 0;
        selection = 0;
        if (current == null || current.getLines().size == 0) {
            Gdx.app.log("DialoguesController", "Dialogue introuvable ou vide : " + id);
            current = null;
        }
    }

    /** Passe à la réplique suivante, ou valide le choix sélectionné. */
    public void next() {
        if (!isActive()) {
            return;
        }
        if (index < current.getLines().size - 1) {
            index++;
        } else if (isShowingChoices() && !getChoices().get(selection).getNext().isEmpty()) {
            start(getChoices().get(selection).getNext());
        } else {
            current = null;
        }
    }

    /** @param step -1 pour monter, 1 pour descendre. */
    public void moveSelection(int step) {
        if (isShowingChoices()) {
            selection = (selection + step + getChoices().size) % getChoices().size;
        }
    }

    public boolean isActive() { return current != null; }

    public boolean isShowingChoices() {
        return isActive() && index == current.getLines().size - 1 && current.getChoices().size > 0;
    }

    public String getCurrentLine() { return isActive() ? current.getLines().get(index) : null; }
    public Array<Choice> getChoices() { return current.getChoices(); }
    public int getSelection() { return selection; }

    /** @return le choix surligné, ou null s'il n'y en a pas. */
    public Choice getSelectedChoice() {
        return isShowingChoices() ? getChoices().get(selection) : null;
    }

    /** @return la clé du dialogue en cours */
    public String getCurrentId() {
        return currentId;
    }
}
