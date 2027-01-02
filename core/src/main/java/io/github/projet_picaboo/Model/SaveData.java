package io.github.projet_picaboo.Model;

import java.util.HashMap;
import com.badlogic.gdx.utils.Array;

/**
 * *Ce qui est enregistré dans une sauvegarde.
 * */
public class SaveData {
    public String map;
    public String spawn;
    public float x;
    public float y;
    public int experience;
    public int pieces;
    public int pv;
    public HashMap<String, Integer> inventaire = new HashMap<>();
    public Array<String> quetes = new Array<>();
    public String arme = "";
    public boolean combatToutLeBas;
}
