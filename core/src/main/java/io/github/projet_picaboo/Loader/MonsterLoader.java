
package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import io.github.projet_picaboo.Model.Entity.Monster;

public class MonsterLoader {

    public Array<Monster> chargerMonstres(MapLayer layer) {

        Array<Monster> monsters = new Array<>();

        for (MapObject object : layer.getObjects()) {

            String type = object.getProperties().get("type", String.class);
            if ("Monster".equals(type) && object instanceof RectangleMapObject) {

                Rectangle rectangle = ((RectangleMapObject) object).getRectangle();

                int hp = object.getProperties().get("pointsDeVie", Integer.class);
                int xp = object.getProperties().get("experience", Integer.class);
                int pieces = object.getProperties().get("pieces", Integer.class);

                Monster monster = new Monster(
                    rectangle.x,
                    rectangle.y,
                    hp,
                    xp,
                    pieces
                );

                monsters.add(monster);
            }
        }

        return monsters;
    }
}
