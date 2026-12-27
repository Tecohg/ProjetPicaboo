package io.github.projet_picaboo.Model.Dialogue;

/** Réponse que le joueur peut choisir. */
public class Choice {
    private final String text;
    private final String next;

    public Choice(String text, String next) {
        this.text = text;
        this.next = next;
    }

    public String getText() { return text; }
    public String getNext() { return next; }
}
