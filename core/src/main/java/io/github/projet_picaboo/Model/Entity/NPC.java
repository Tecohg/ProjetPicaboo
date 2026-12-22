package io.github.projet_picaboo.Model.Entity;

public class NPC extends Entity {

    private final String name;
    private final String dialogueId;

    public NPC(float x, float y, String name, String dialogueId) {
        super(x, y);
        this.name = name;
        this.dialogueId = dialogueId;
    }

    public String getName() {
        return name;
    }

    public String getDialogueId() {
        return dialogueId;
    }

    @Override
    public void update(float delta) {
    }
}
