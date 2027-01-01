package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

/** Touches de validation, communes à tous les menus et dialogues. */
public final class ValidationInput {

    private ValidationInput() {
    }

    /** @return vrai si E ou Entrée vient d'être pressée */
    public static boolean isPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.E)
            || Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
    }
}
