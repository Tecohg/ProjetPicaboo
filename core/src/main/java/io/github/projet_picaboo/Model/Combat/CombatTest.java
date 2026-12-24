package io.github.projet_picaboo.Model.Combat;

import io.github.projet_picaboo.Model.Combat.Effect.ApplyStatusEffect;
import io.github.projet_picaboo.Model.Combat.Effect.DamageEffect;
import io.github.projet_picaboo.Model.Combat.Status.DefenseModifier;
import io.github.projet_picaboo.Model.Combat.Status.Poison;
import io.github.projet_picaboo.Model.Combat.Status.Stun;

import java.util.ArrayList;
import java.util.Arrays;

/** Test console du modèle de combat et des statuts (à lancer avec la flèche verte, sans ouvrir le jeu). */
public class CombatTest {

    public static void main(String[] args) {
        Hero hero = new Hero("Raph", 50, 8, 100, new ArrayList<>());
        Enemy golem = new Enemy("Golem", 60, 7, 25, 12);

        //ta frappe venimeuse : dégâts, défense baissée, poison et étourdissement
        CombatAction venin = new EffectAction("Frappe venimeuse", 0, 0, Arrays.asList(
            new DamageEffect(0.8f),
            new ApplyStatusEffect(new DefenseModifier(-0.3f, 3), false),
            new ApplyStatusEffect(new Poison(4, 3), false),
            new ApplyStatusEffect(new Stun(1), false)
        ));
        CombatAction attaque = EffectAction.attaqueDeBase();

        Combat combat = new Combat(hero, golem, Arrays.asList(venin, attaque), EffectAction.defenseDeBase());
        System.out.println(combat.getMessage());

        int tour = 1;
        while (!combat.isOver() && tour <= 20) {
            System.out.println("--- Tour " + tour + " ---");
            if (combat.getState() == Combat.State.PLAYER_TURN) {
                combat.playerUse(tour == 1 ? venin : attaque);
                System.out.println(combat.getMessage());
            }
            if (combat.getState() == Combat.State.ENEMY_TURN) {
                combat.enemyTurn();
                System.out.println(combat.getMessage());
            }
            System.out.println(hero.getNom() + " : " + hero.getPv() + " PV | " + golem.getNom() + " : " + golem.getPv() + " PV");
            tour++;
        }
    }
}
