package io.github.projet_picaboo.Model.Combat;

import java.util.List;

/** Le joueur pendant un combat. Ses stats et ses actions viennent de hero.json. */
public class Hero extends Combatant {

    private final List<String> actionIds; //les clés de ses actions dans actions.json

    public Hero(String nom, int pvMax, int attaque, int energieMax, List<String> actionIds) {
        super(nom, pvMax, attaque, energieMax);
        this.actionIds = actionIds;
    }

    /** @return les identifiants des actions du héros, dans l'ordre du menu */
    public List<String> getActionIds() {
        return actionIds;
    }
}
