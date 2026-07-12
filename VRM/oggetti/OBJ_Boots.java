package VRM.oggetti;

import VRM.entity.Entity;
import VRM.main.GamePanel;

public class OBJ_Boots extends Entity {

    public OBJ_Boots(GamePanel gp) {

        super(gp);
        name = "Boots";
        down1 = setup("/VRM/res/oggetti/Boots", gp.tileSize, gp.tileSize);

    }

}
