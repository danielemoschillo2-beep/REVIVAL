package VRM.entity;

import java.util.Random;

import VRM.main.GamePanel;

public class NPC_OldMan extends Entity {

    public NPC_OldMan(GamePanel gp) {
        super(gp);

        type = EntityType.NPC;
        direction = Direction.DOWN;
        speed = 1;

        getImage();
        setDialogue();
    }

    public void setDialogue() {

        dialogues[0] = "Ciao ragazzo!";
        dialogues[1] = "Ti consiglio di esplorare il villaggio.";
        dialogues[2] = "Ci sono molti segreti da scoprire.";
        dialogues[3] = "Buona fortuna!";

    }

    public void getImage() {

        up1 = setup("/VRM/res/npc/oldman_up_1", gp.tileSize, gp.tileSize);
        up2 = setup("/VRM/res/npc/oldman_up_2", gp.tileSize, gp.tileSize);
        down1 = setup("/VRM/res/npc/oldman_down_1", gp.tileSize, gp.tileSize);
        down2 = setup("/VRM/res/npc/oldman_down_2", gp.tileSize, gp.tileSize);
        left1 = setup("/VRM/res/npc/oldman_left_1", gp.tileSize, gp.tileSize);
        left2 = setup("/VRM/res/npc/oldman_left_2", gp.tileSize, gp.tileSize);
        right1 = setup("/VRM/res/npc/oldman_right_1", gp.tileSize, gp.tileSize);
        right2 = setup("/VRM/res/npc/oldman_right_2", gp.tileSize, gp.tileSize);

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

    public void speak() {

        super.speak();

    }

}
