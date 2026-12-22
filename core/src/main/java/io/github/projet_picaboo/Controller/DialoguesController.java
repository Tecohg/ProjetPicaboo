package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.*;

// Gère le déroulement d'un dialogue, réplique par réplique.
public class DialoguesController {

    private final ObjectMap<String, Array<String>> dialogues;
    private Array<String> lines;
    private int index;

    // On range les répliques par clé
    public DialoguesController(ObjectMap<String, Array<String>> dialogues) {
        this.dialogues = dialogues;
    }

    // Lance la conversation
    public void start(String dialogueId) {
        lines = dialogues.get(dialogueId);
        index = 0;
        if (lines == null || lines.size == 0) {
            Gdx.app.log("DialoguesController", "Dialogue introuvable ou vide : " + dialogueId);
            lines = null;
        }
    }

    // Passe à la réplique suivante et ferme le dialogue après la dernière.
    public void next() {
        if (isActive() && ++index >= lines.size) {
            lines = null;
        }
    }

    // @return true si un dialogue est en cours
    public boolean isActive() {
        return lines != null;
    }

    // @return la réplique à afficher, ou null sans dialogue en cours
    public String getCurrentLine() {
        return isActive() ? lines.get(index) : null;
    }
}
