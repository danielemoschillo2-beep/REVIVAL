package VRM.oggetti;

import VRM.entity.Entity;
import VRM.main.GamePanel;

public class OBJ_Key extends Entity {

    GamePanel gp;

    public OBJ_Key(GamePanel gp) {
        super(gp);

        this.gp = gp;

        name = "Key";
        down1 = setup("/VRM/res/oggetti/key", gp.tileSize, gp.tileSize);
        description = "[" + name + "]\nAprira' qualcosa?";

    }

}
