package io.github.projet_picaboo.Model.Dialogue;

/** Réponse que le joueur peut choisir. */
public class Choice {
    private final String text;
    private final String next;
    private final int prix;
    private final int soin;

    /** Choix sans soin. */
    public Choice(String text, String next) {
        this(text, next, 0, 0);
    }

    /** Choix qui rend des PV contre des pièces. */
    public Choice(String text, String next, int prix, int soin) {
        this.text = text;
        this.next = next;
        this.prix = prix;
        this.soin = soin;
    }

    public String getText() { return text; }
    public String getNext() { return next; }
    public int getPrix() { return prix; }
    public int getSoin() { return soin; }
}
