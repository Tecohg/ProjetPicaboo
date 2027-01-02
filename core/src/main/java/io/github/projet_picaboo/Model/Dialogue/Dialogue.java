package io.github.projet_picaboo.Model.Dialogue;

import com.badlogic.gdx.utils.Array;

/** Répliques, choix et éventuelle quête d'un dialogue. */
public class Dialogue {

    private final Array<String> lines;
    private final Array<Choice> choices;
    private final String objetRequis;
    private final String sinon;
    private final String apres;
    private final int recompense;

    public Dialogue(Array<String> lines, Array<Choice> choices, String objetRequis,
                    String sinon, String apres, int recompense) {
        this.lines = lines;
        this.choices = choices;
        this.objetRequis = objetRequis;
        this.sinon = sinon;
        this.apres = apres;
        this.recompense = recompense;
    }

    public Array<String> getLines() { return lines; }
    public Array<Choice> getChoices() { return choices; }
    public String getObjetRequis() { return objetRequis; }
    public String getSinon() { return sinon; }
    public String getApres() { return apres; }
    public int getRecompense() { return recompense; }
}
