package VRM.main;

import VRM.entity.NPC_OldMan;
import VRM.monster.MON_GreenSlime;

public class AssetSetter {

    GamePanel gp;

    public AssetSetter(GamePanel gp) {
        this.gp = gp;
    }

    public void setObjects() {

        gp.entityManager.clearObjects();
    }

    public void setNpcs() {

        gp.entityManager.clearNpcs();

        NPC_OldMan oldMan = new NPC_OldMan(gp);
        oldMan.worldX = gp.tileSize * 21;
        oldMan.worldY = gp.tileSize * 21;
        gp.entityManager.addNpc(oldMan);

    }

    public void setMonsters() {

        gp.entityManager.clearMonsters();

        addGreenSlime(21, 38);
        addGreenSlime(23, 42);
        addGreenSlime(24, 37);
        addGreenSlime(34, 42);
        addGreenSlime(38, 42);
    }

    private void addGreenSlime(int tileX, int tileY) {

        MON_GreenSlime slime = new MON_GreenSlime(gp);
        slime.worldX = gp.tileSize * tileX;
        slime.worldY = gp.tileSize * tileY;
        gp.entityManager.addMonster(slime);
    }

}
