package io.github.projet_picaboo.Model.Entity;

//Les PNJS, versions non combattants.
//Peut être modifier ou rajouter une autre classe si on veut des combattants.
public class NPC extends Entity {
    //variables
    private final String name;
    private final String dialogueId;

    //créer un PNJ
    public NPC(float x, float y, String name, String dialogueId) {
        super(x, y);
        this.name = name;
        this.dialogueId = dialogueId;
    }

    //les getters
    public String getName() {
        return name;
    }

    public String getDialogueId() {
        return dialogueId;
    }

    //Le déplacement. Ajout optionnel plus tard.
    @Override
    public void update(float delta) {
    }
}
