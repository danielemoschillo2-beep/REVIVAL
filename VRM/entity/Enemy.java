package VRM.entity;

import VRM.config.Variable;
import VRM.entity.EntityEnums.EntityType;
import VRM.main.GamePanel;

/** Base comune per le diverse tipologie di nemici del dungeon. */
public abstract class Enemy extends Entity {

    protected Enemy(GamePanel gp, String name, int maxLife, int attack, int defense) {
        super(gp);
        this.name = name;
        this.maxLife = maxLife;
        this.life = maxLife;
        this.attack = attack;
        this.defense = defense;
        type = EntityType.MONSTER;
    }

    @Override
    public void update() {
        checkStandingContact();
        updateTemporaryStates();
    }

    protected final boolean tryMove() {
        collisionOn = false;
        gp.cChecker.checkRoom(this, gp.getCurrentRoom());
        gp.cChecker.checkEntity(
                this, gp.entityManager.getMonsters(), Variable.ENEMY_MIN_SEPARATION);
        boolean contactPlayer = gp.cChecker.checkPlayer(this, true);

        if (!collisionOn) {
            switch (direction) {
                case UP -> worldY -= speed;
                case DOWN -> worldY += speed;
                case LEFT -> worldX -= speed;
                case RIGHT -> worldX += speed;
            }
        }
        damagePlayerOnContact(contactPlayer);
        return !collisionOn;
    }

    protected final void checkStandingContact() {
        damagePlayerOnContact(gp.cChecker.checkPlayer(this, false));
    }

    private void damagePlayerOnContact(boolean contactPlayer) {
        // Durante la morte il nemico non può più danneggiare il giocatore.
        if (!dying && contactPlayer && !gp.player.invincible) {
            gp.player.life -= Math.max(0, attack - gp.player.defense);
            gp.player.invincible = true;
        }
    }

    protected final void updateTemporaryStates() {
        if (invincible && ++invincibleCounter > 38) {
            invincible = false;
            invincibleCounter = 0;
        }
    }
}
