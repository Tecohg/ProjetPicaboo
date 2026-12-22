package io.github.projet_picaboo.Model.Entity;

//Les PNJS, versions non combattants.
//Peut être modifier ou rajouter une autre classe si on veut des combattants.
public class NPC extends Entity {
    //variables
    private final String name;
    private final String[] dialogueIds;
    private int nextDialogue;

    //créer un PNJ
    public NPC(float x, float y, String name, String[] dialogueIds) {
        super(x, y);
        this.name = name;
        this.dialogueIds = dialogueIds;
    }

    //le getter
    public String getName() {
        return name;
    }

    //J'ai modifié le getter pour avoir plusieurs boites de dialogues bouclés.
    public String startConversation() {
        String id = dialogueIds[nextDialogue];
        nextDialogue = (nextDialogue + 1) % dialogueIds.length;
        return id;
    }

    //Le déplacement. Ajout optionnel plus tard.
    @Override
    public void update(float delta) {
    }
}
