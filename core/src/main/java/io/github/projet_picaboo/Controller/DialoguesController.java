package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.*;
import io.github.projet_picaboo.Model.Dialogue.*;
import java.util.function.Predicate;

/** Gère les dialogues, les choix et l'avancement des quêtes. */
public class DialoguesController {

    private final ObjectMap<String, Dialogue> dialogues;
    private final Predicate<Dialogue> remettre;
    private final Array<String> quetes = new Array<>(); // quêtes données et terminées
    private Dialogue current;
    private String currentId;
    private int index;
    private int selection;

    /** Crée le contrôleur avec les dialogues et la remise d'objet. */
    public DialoguesController(ObjectMap<String, Dialogue> dialogues, Predicate<Dialogue> remettre) {
        this.dialogues = dialogues;
        this.remettre = remettre;
    }

    /** Lance un dialogue selon l'avancement de sa quête. */
    public void start(String id) {
        currentId = id;
        current = dialogues.get(id);
        index = 0;
        selection = 0;
        if (current != null && !current.getObjetRequis().isEmpty()) {
            String donnee = id + ":donnee";
            if (quetes.contains(id, false)) {
                currentId = current.getApres();
            } else if (quetes.contains(donnee, false) && remettre.test(current)) {
                quetes.add(id);
            } else {
                if (!quetes.contains(donnee, false)) {
                    quetes.add(donnee);
                }
                currentId = current.getSinon();
            }
            current = dialogues.get(currentId);
        }
        if (current == null || current.getLines().size == 0) {
            Gdx.app.log("DialoguesController", "Dialogue introuvable ou vide : " + currentId);
            current = null;
        }
    }

    /** Passe à la suite ou valide le choix. */
    public void next() {
        if (!isActive()) {
            return;
        }
        if (index < current.getLines().size - 1) {
            index++;
        } else if (isShowingChoices() && !getSelectedChoice().getNext().isEmpty()) {
            start(getSelectedChoice().getNext());
        } else {
            current = null;
        }
    }

    /** Déplace la sélection de step choix. */
    public void moveSelection(int step) {
        if (isShowingChoices()) {
            selection = (selection + step + getChoices().size) % getChoices().size;
        }
    }

    /** @return vrai si un dialogue est en cours */
    public boolean isActive() { return current != null; }

    /** @return vrai si des choix sont affichés. */
    public boolean isShowingChoices() {
        return isActive() && index == current.getLines().size - 1 && current.getChoices().size > 0;
    }

    /** @return la réplique affichée, ou null. */
    public String getCurrentLine() { return isActive() ? current.getLines().get(index) : null; }
    /** @return la clé du dialogue en cours. */
    public String getCurrentId() { return currentId; }
    /** @return les choix du dialogue en cours. */
    public Array<Choice> getChoices() { return current.getChoices(); }
    /** @return le choix surligné, ou null. */
    public Choice getSelectedChoice() { return isShowingChoices() ? getChoices().get(selection) : null; }
    /** @return le numéro du choix surligné. */
    public int getSelection() { return selection; }
    /** @return les quêtes données et terminées. */
    public Array<String> getQuetes() { return quetes; }

    /** Remet les quêtes d'une sauvegarde. */
    public void restaurerQuetes(Array<String> sauvegarde) {
        quetes.clear();
        quetes.addAll(sauvegarde);
    }
}
