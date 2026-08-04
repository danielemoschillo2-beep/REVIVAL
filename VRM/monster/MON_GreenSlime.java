package VRM.monster;

import java.util.Random;

import VRM.entity.Direction;
import VRM.entity.Entity;
import VRM.entity.EntityType;
import VRM.main.GamePanel;

public class MON_GreenSlime extends Entity {

    public MON_GreenSlime(GamePanel gp) {
        super(gp);

        type = EntityType.MONSTER;
        name = "Green Slime";
        speed = 1;
        maxLife = 4;
        life = maxLife;
        attack = 5;
        defense = 0;
        exp = 2;

        solidArea.x = 2;
        solidArea.y = 18;
        solidArea.width = 42;
        solidArea.height = 30;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        getImage();

    }

    public void getImage() {

        up1 = setup("/VRM/res/monster/greenslime_down_1", gp.tileSize, gp.tileSize);
        up2 = setup("/VRM/res/monster/greenslime_down_2", gp.tileSize, gp.tileSize);
        down1 = setup("/VRM/res/monster/greenslime_down_1", gp.tileSize, gp.tileSize);
        down2 = setup("/VRM/res/monster/greenslime_down_2", gp.tileSize, gp.tileSize);
        left1 = setup("/VRM/res/monster/greenslime_down_1", gp.tileSize, gp.tileSize);
        left2 = setup("/VRM/res/monster/greenslime_down_2", gp.tileSize, gp.tileSize);
        right1 = setup("/VRM/res/monster/greenslime_down_1", gp.tileSize, gp.tileSize);
        right2 = setup("/VRM/res/monster/greenslime_down_2", gp.tileSize, gp.tileSize);

    }

    public void setAction() {

        actionLockCounter++;

        if (actionLockCounter == 120) {

            Random random = new Random();
            int i = random.nextInt(100) + 1; // da 1 a 100

            if (i <= 25) {
                direction = Direction.UP;
            }
            if (i > 25 && i <= 50) {
                direction = Direction.DOWN;
            }
            if (i > 50 && i <= 75) {
                direction = Direction.LEFT;
            }
            if (i > 75) {
                direction = Direction.RIGHT;
            }

            actionLockCounter = 0;
        }

    }

    public void damageReaction() {

        actionLockCounter = 0;
        direction = gp.player.direction;
    }

}
