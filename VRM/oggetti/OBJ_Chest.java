package VRM.oggetti;

import VRM.entity.Entity;
import VRM.main.GamePanel;

public class OBJ_Chest extends Entity {

    public OBJ_Chest(GamePanel gp) {

        super(gp);

        name = "chest";
        down1 = setup("/VRM/res/oggetti/chest");
        down2 = down1;
        collision = true;
    }

}
