package io.github.projet_picaboo.Model.Combat.Behavior;

import io.github.projet_picaboo.Model.Combat.CombatAction;
import io.github.projet_picaboo.Model.Combat.Combatant;
import io.github.projet_picaboo.Model.Combat.EffectAction;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Décide de l'action d'un monstre à son tour (pattern Strategy) : on garde les actions possibles,
 * puis on en tire une au sort, en donnant plus de chances à celles qui ont un gros poids.
 * Si aucune n'est possible, le monstre fait l'attaque de base.
 *
 * @author Raphaël FLEURY-DENAIX
 */
public class MonsterBehavior {

    private static final Random HASARD = new Random();

    private final List<BehaviorChoice> choix;
    private final CombatAction parDefaut = EffectAction.attaqueDeBase();

    public MonsterBehavior(List<BehaviorChoice> choix) {
        this.choix = choix;
    }

    /** Un comportement vide : le monstre fait toujours l'attaque de base. */
    public static MonsterBehavior attaqueSeule() {
        return new MonsterBehavior(new ArrayList<>());
    }

    /**
     * Choisit l'action du monstre pour ce tour.
     *
     * @param moi le monstre
     * @param cible le combattant en face
     * @return l'action tirée au sort parmi celles possibles, ou l'attaque de base
     */
    public CombatAction choisirAction(Combatant moi, Combatant cible) {
        List<BehaviorChoice> possibles = new ArrayList<>();
        int total = 0;
        for (BehaviorChoice c : choix) {
            if (c.estPossible(moi, cible)) {
                possibles.add(c);
                total += c.getPoids();
            }
        }
        if (total <= 0) {
            return parDefaut;
        }
        //on tire un nombre entre 0 et total, puis on trouve à quelle action il correspond
        int tirage = HASARD.nextInt(total);
        for (BehaviorChoice c : possibles) {
            tirage -= c.getPoids();
            if (tirage < 0) {
                return c.getAction();
            }
        }
        return parDefaut; //n'arrive jamais, mais Java veut un return
    }
}
