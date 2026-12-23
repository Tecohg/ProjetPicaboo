package io.github.projet_picaboo.Model.Combat;

/** Test console du modèle de combat (à lancer avec la flèche verte, sans ouvrir le jeu). supprimer plus tard */
public class CombatTest {

    public static void main(String[] args) {
        //valeurs de test : à l'étape 4, elles viendront de monsters.json
        Hero hero = new Hero("arnaud", 50, 8, 100, java.util.Arrays.asList("light_attack"));
        Enemy slime = new Enemy("Slime", 30, 4, 10, 5);
        //actions
        CombatAction attaque = new Attack();
        CombatAction soin = new Heal("Petit soin", 10, 0, 0);

        int tour = 1;
        while (!hero.isKO() && !slime.isKO()) {
            System.out.println("--- Tour " + tour + " ---");

            //tour du héros : il se soigne s'il est en danger, sinon il attaque
            CombatAction choix = (hero.getPv() < 15) ? soin : attaque;
            choix.execute(hero, slime);
            System.out.println(hero.getNom() + " utilise " + choix.getName());

            //tour du slime, s'il est encore debout
            if (!slime.isKO()) {
                attaque.execute(slime, hero);
                System.out.println(slime.getNom() + " utilise " + attaque.getName());
            }

            System.out.println(hero.getNom() + " : " + hero.getPv() + "/" + hero.getPvMax() + " PV");
            System.out.println(slime.getNom() + " : " + slime.getPv() + "/" + slime.getPvMax() + " PV");
            tour++;
        }

        if (slime.isKO()) {
            System.out.println(hero.getNom() + " gagne ! +" + slime.getExperience()
                + " XP, +" + slime.getPieces() + " pièces");
        } else {
            System.out.println(slime.getNom() + " gagne...");
        }
    }
}
