package io.github.projet_picaboo.Model.Dialogue;
import com.badlogic.gdx.utils.Array;

/** Répliques d'un dialogue et choix proposés à la fin. */
public class Dialogue {
    private final Array<String> lines;
    private final Array<Choice> choices;

    public Dialogue(Array<String> lines, Array<Choice> choices) {
        this.lines = lines;
        this.choices = choices;
    }

    public Array<String> getLines() { return lines; }
    public Array<Choice> getChoices() { return choices; }
}
