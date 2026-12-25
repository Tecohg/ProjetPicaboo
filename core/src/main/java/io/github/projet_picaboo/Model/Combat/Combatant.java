package io.github.projet_picaboo.Model.Combat;

import io.github.projet_picaboo.Model.Combat.Status.StatusEffect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente quelque chose qui peut combattre (le héros ou un ennemi).
 * Classe abstraite : on crée toujours un Hero ou un Enemy.
 */
public abstract class Combatant {

    private final String nom;
    private final int pvMax;
    private final int attaque;
    private final int energieMax;
    private int pv; //change pendant le combat
    private int energie; //commence à 0 au début de chaque combat
    private boolean defending; //vrai si le combattant se défend ce tour-ci
    private final List<StatusEffect> statuts = new ArrayList<>(); //poison, régénération, étourdi...

    public Combatant(String nom, int pvMax, int attaque, int energieMax) {
        this.nom = nom;
        this.pvMax = pvMax;
        this.attaque = attaque;
        this.energieMax = energieMax;
        this.pv = pvMax; //le combat commence avec tous les PV
        this.energie = 0;
    }

    /**
     * Retire des PV en tenant compte de la défense et des statuts de défense.
     * Les PV ne descendent jamais sous 0.
     *
     * @param degats les dégâts avant la défense
     * @return les dégâts vraiment subis
     */
    public int takeDamage(int degats) {
        float multiplicateur = 1f;
        for (StatusEffect statut : statuts) {
            multiplicateur *= statut.multiplicateurDegats();
        }
        if (defending) {
            multiplicateur *= 0.5f;
        }
        int subis = Math.round(degats * multiplicateur);
        perdrePv(subis);
        return subis;
    }

    /** Retire des PV directement, sans défense (utilisé par le poison). Jamais sous 0. */
    public void perdrePv(int quantite) {
        pv = Math.max(0, pv - quantite);
    }

    /**
     * Rend des PV, sans dépasser pvMax.
     *
     * @param soin le nombre de PV à rendre
     * @return les PV vraiment rendus
     */
    public int heal(int soin) {
        int avant = pv;
        pv = Math.min(pvMax, pv + soin);
        return pv - avant;
    }

    /** Active ou désactive la défense. */
    public void setDefending(boolean defending) {
        this.defending = defending;
    }

    /** @return vrai si le combattant se défend */
    public boolean isDefending() {
        return defending;
    }

    /** Ajoute de l'énergie, sans dépasser le maximum. */
    public void gainEnergy(int quantite) {
        energie = Math.min(energieMax, energie + quantite);
    }

    /** Retire de l'énergie, sans descendre sous 0. */
    public void spendEnergy(int quantite) {
        energie = Math.max(0, energie - quantite);
    }

    /** @return vrai si le combattant a assez d'énergie pour payer ce coût */
    public boolean hasEnergy(int cout) {
        return energie >= cout;
    }

    /**
     * @param debutNom le début du nom du statut, ex. "Poison" ou "Defense" (majuscules ignorées)
     * @return vrai si le combattant a un statut dont le nom commence ainsi
     */
    public boolean hasStatus(String debutNom) {
        for (StatusEffect statut : statuts) {
            if (statut.getNom().toLowerCase().startsWith(debutNom.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Retire tous les statuts dont le nom commence ainsi (majuscules ignorées).
     *
     * @param debutNom ex. "Poison"
     * @return vrai si au moins un statut a été retiré
     */
    public boolean retirerStatut(String debutNom) {
        return statuts.removeIf(s -> s.getNom().toLowerCase().startsWith(debutNom.toLowerCase()));
    }


    /** @return vrai si les PV sont à zéro */
    public boolean isKO() {
        return pv == 0;
    }

    /** Ajoute un statut (poison, étourdi...) qui durera plusieurs tours. */
    public void addStatus(StatusEffect statut) {
        statuts.add(statut);
    }

    /** @return vrai si un statut empêche le combattant d'agir ce tour-ci */
    public boolean estEtourdi() {
        for (StatusEffect statut : statuts) {
            if (statut.empecheDAgir()) {
                return true;
            }
        }
        return false;
    }

    /**
     * À appeler au début du tour du combattant : applique ses statuts (poison, régénération),
     * leur retire un tour, puis enlève ceux qui sont terminés.
     *
     * @return ce qui s'est passé, pour le message du combat (vide si rien)
     */
    public String debutTour() {
        StringBuilder resume = new StringBuilder();
        for (StatusEffect statut : statuts) {
            String effet = statut.auDebutDuTour(this);
            if (effet != null) {
                resume.append(effet).append(". ");
            }
            statut.passerUnTour();
        }
        statuts.removeIf(StatusEffect::estTermine);
        return resume.toString().trim();
    }

    /** Prépare un nouveau combat : l'énergie repart de 0, la défense et les statuts sont retirés. */
    public void debutCombat() {
        energie = 0;
        defending = false;
        statuts.clear();
    }

    public String getNom() { return nom; }
    public int getPv() { return pv; }
    public int getPvMax() { return pvMax; }
    public int getAttaque() { return attaque; }
    public int getEnergie() { return energie; }
    public int getEnergieMax() { return energieMax; }

    /** @return les statuts actuels, en lecture seule (pour l'affichage) */
    public List<StatusEffect> getStatuts() {
        return Collections.unmodifiableList(statuts);
    }
}
