package VRM.oggetti;

import VRM.entity.Entity;
import VRM.main.GamePanel;

public class OBJ_Heart extends Entity {

    public OBJ_Heart(GamePanel gp) {

        super(gp);

        name = "Heart";
        image = setup("/VRM/res/oggetti/heart_full");
        image2 = setup("/VRM/res/oggetti/heart_half");
        image3 = setup("/VRM/res/oggetti/heart_blank");

    }
}
