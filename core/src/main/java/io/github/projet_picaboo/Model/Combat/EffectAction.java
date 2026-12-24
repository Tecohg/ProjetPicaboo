package io.github.projet_picaboo.Model.Combat;

import io.github.projet_picaboo.Model.Combat.Effect.Effect;

import java.util.ArrayList;
import java.util.List;

import io.github.projet_picaboo.Model.Combat.Effect.DamageEffect;
import io.github.projet_picaboo.Model.Combat.Effect.DefendEffect;
import java.util.Collections;

/**
 * Une action faite d'une liste d'effets appliqués dans l'ordre.
 * Elle permet de créer une action complète (par exemple des dégâts + un poison + un étourdissement)
 * sans écrire de nouvelle classe.
 */
public class EffectAction implements CombatAction {

    private final String nom;
    private final int coutEnergie;
    private final int gainEnergie;
    private final List<Effect> effets;

    public EffectAction(String nom, int coutEnergie, int gainEnergie, List<Effect> effets) {
        this.nom = nom;
        this.coutEnergie = coutEnergie;
        this.gainEnergie = gainEnergie;
        this.effets = effets;
    }
    /** Une attaque simple (dégâts = attaque du combattant). Sert à l'ennemi, et de secours si le JSON est vide. */
    public static EffectAction attaqueDeBase() {
        return new EffectAction("Attaquer", 0, 0, Collections.singletonList(new DamageEffect(1f)));
    }

    /** Une défense simple. Sert de secours si "defend" manque dans le JSON. */
    public static EffectAction defenseDeBase() {
        return new EffectAction("Defendre", 0, 25, Collections.singletonList(new DefendEffect()));
    }

    @Override
    public String getName() { return nom; }

    @Override
    public int getEnergyCost() { return coutEnergie; }

    @Override
    public int getEnergyGain() { return gainEnergie; }

    /** Applique chaque effet dans l'ordre, et renvoie leurs résultats séparés par des virgules. */
    @Override
    public String execute(Combatant user, Combatant target) {
        List<String> resultats = new ArrayList<>();
        for (Effect effet : effets) {
            resultats.add(effet.apply(user, target));
        }
        return String.join(", ", resultats);
    }
}
