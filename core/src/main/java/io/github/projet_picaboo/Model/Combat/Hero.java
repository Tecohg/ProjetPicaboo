package io.github.projet_picaboo.Model.Combat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Le joueur pendant un combat. Ses stats, ses actions et ses objets de départ viennent de hero.json.
 * Son inventaire est gardé d'un combat à l'autre : un objet utilisé est perdu.
 */
public class Hero extends Combatant {

    private final List<String> actionIds;          //les clés de ses actions dans actions.json
    private final Map<String, Integer> inventaire; //clé de l'objet dans items.json -> quantité
    private final Map<String, Integer> bonus = new HashMap<>();
    private String arme = "";

    public Hero(String nom, int pvMax, int attaque, int energieMax, List<String> actionIds, Map<String, Integer> inventaire) {
        super(nom, pvMax, attaque, energieMax);
        this.actionIds = actionIds;
        this.inventaire = new LinkedHashMap<>(inventaire); //LinkedHashMap garde l'ordre du JSON
    }

    /** Un héros sans objets (utilisé par CombatTest). */
    public Hero(String nom, int pvMax, int attaque, int energieMax, List<String> actionIds) {
        this(nom, pvMax, attaque, energieMax, actionIds, new LinkedHashMap<>());
    }

    /** @return les identifiants des actions du héros, dans l'ordre du menu */
    public List<String> getActionIds() {
        return actionIds;
    }

    /** @return combien d'exemplaires de cet objet le héros possède */
    public int getQuantite(String id) {
        return inventaire.getOrDefault(id, 0);
    }

    /** Ajoute des exemplaires d'un objet (servira pour le butin ou un marchand). */
    public void ajouterObjet(String id, int quantite) {
        inventaire.put(id, getQuantite(id) + quantite);
    }

    /**
     * Retire un exemplaire de l'objet.
     *
     * @return faux si le héros n'en a plus
     */
    public boolean retirerObjet(String id) {
        int quantite = getQuantite(id);
        if (quantite <= 0) {
            return false;
        }
        inventaire.put(id, quantite - 1);
        return true;
    }

    /** @return les identifiants des objets que le héros a encore, dans l'ordre */
    public List<String> getObjetsPossedes() {
        List<String> ids = new ArrayList<>();
        for (Map.Entry<String, Integer> objet : inventaire.entrySet()) {
            if (objet.getValue() > 0) {
                ids.add(objet.getKey());
            }
        }
        return ids;
    }

    /** Retire tous les objets. */
    public void viderInventaire() {
        inventaire.clear();
    }

    /** @return tout l'inventaire, en lecture seule */
    public Map<String, Integer> getInventaire() {
        return Collections.unmodifiableMap(inventaire);
    }

    public void definirBonus(Map<String, Integer> valeurs) { bonus.putAll(valeurs); }
    public boolean estEquipement(String id) { return bonus.containsKey(id); }
    public void equiper(String id) { arme = estEquipement(id) ? id : ""; }
    public String getArme() { return arme; }

    @Override
    public int getAttaque() {
        return super.getAttaque() + (getQuantite(arme) > 0 ? bonus.getOrDefault(arme, 0) : 0);
    }
}
