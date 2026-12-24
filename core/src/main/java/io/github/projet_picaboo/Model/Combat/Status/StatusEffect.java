package io.github.projet_picaboo.Model.Combat.Status;

import io.github.projet_picaboo.Model.Combat.Combatant;

/**
 * Un statut qui dure plusieurs tours sur un combattant (poison, régénération, étourdi...).
 * Il agit au début de chaque tour de celui qui le porte, puis perd un tour.
 * Pour créer un nouveau statut, on hérite de cette classe et on redéfinit ce dont on a besoin.
 */
public abstract class StatusEffect {

    private final String nom;
    private int toursRestants;

    protected StatusEffect(String nom, int duree) {
        this.nom = nom;
        this.toursRestants = duree;
    }

    /**
     * Ce que fait le statut au début du tour de son porteur. Ne fait rien par défaut.
     *
     * @param porteur le combattant qui porte le statut
     * @return ce qui s'est passé, pour le message du combat, ou null si rien
     */
    public String auDebutDuTour(Combatant porteur) {
        return null;
    }

    /** @return le multiplicateur des dégâts reçus par le porteur (1 = normal, 1.3 = 30 % de dégâts en plus) */
    public float multiplicateurDegats() {
        return 1f;
    }

    /** @return vrai si ce statut empêche le porteur d'agir */
    public boolean empecheDAgir() {
        return false;
    }

    /** Retire un tour au statut. */
    public void passerUnTour() {
        toursRestants--;
    }

    /** @return vrai si le statut n'a plus de tours */
    public boolean estTermine() {
        return toursRestants <= 0;
    }

    /**
     * Crée une nouvelle copie de ce statut, avec sa durée complète.
     * Chaque fois qu'une action pose un statut, elle en pose une copie, pour que deux poisons ne partagent pas leurs tours.
     */
    public abstract StatusEffect copie();

    public String getNom() { return nom; }
    public int getToursRestants() { return toursRestants; }
}
