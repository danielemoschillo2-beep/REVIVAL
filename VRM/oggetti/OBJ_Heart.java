package VRM.oggetti;

import VRM.entity.Entity;
import VRM.main.GamePanel;

public class OBJ_Heart extends Entity {

    public OBJ_Heart(GamePanel gp) {

        super(gp);

        name = "Heart";
        image = setup("/VRM/res/oggetti/heart_full", gp.tileSize, gp.tileSize);
        image2 = setup("/VRM/res/oggetti/heart_half", gp.tileSize, gp.tileSize);
        image3 = setup("/VRM/res/oggetti/heart_blank", gp.tileSize, gp.tileSize);

    }
}
