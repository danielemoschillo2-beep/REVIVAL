package VRM.entity;

import VRM.config.Variable;
import VRM.entity.EntityEnums.EnemyRarity;
import VRM.item.LootSystem;
import VRM.entity.EntityEnums.EntityType;
import VRM.main.GamePanel;

/** Base comune per le diverse tipologie di nemici del dungeon. */
public abstract class Enemy extends Entity {

    private final EnemyRarity rarity;
    private boolean lootGenerated;
    private int slowCounter;
    private int animationTicks;
    private int lastVisualAttack = -100;
    private int visualX, visualY;
    private boolean visualPositionInitialized;
    private boolean visuallyMoving;

    protected final int animationTicks() { return animationTicks; }
    protected final boolean visuallyMoving() { return visuallyMoving; }
    protected final void markVisualAttack() { lastVisualAttack = animationTicks; }
    protected final int visualRecoilFrames() {
        return Math.max(0, 8 - (animationTicks - lastVisualAttack));
    }

    protected Enemy(GamePanel gp, String name, int maxLife, int attack, int defense,
            EnemyRarity rarity) {
        super(gp);
        this.name = name;
        this.maxLife = maxLife;
        this.life = maxLife;
        this.attack = attack;
        this.defense = defense;
        this.rarity = rarity;
        type = EntityType.MONSTER;
    }

    /** Avvia la morte e genera il bottino una sola volta nella posizione del nemico. */
    public final void defeat() {
        if (dying) {
            return;
        }
        dying = true;
        if (!lootGenerated) {
            LootSystem.generateDrops(gp, this);
            lootGenerated = true;
        }
    }

    public final EnemyRarity getRarity() {
        return rarity;
    }

    public final void applySlow(int frames) {
        slowCounter = Math.max(slowCounter, Math.max(0, frames));
    }

    /** Durante Attrito viene saltato un aggiornamento ogni due. */
    protected final boolean shouldPauseForSlow() {
        return slowCounter > 0 && slowCounter % 2 == 0;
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
        if (!dying && contactPlayer) {
            gp.player.receiveDamage(attack);
        }
    }

    protected final void updateTemporaryStates() {
        animationTicks++;
        visuallyMoving = visualPositionInitialized && (visualX != worldX || visualY != worldY);
        visualX = worldX;
        visualY = worldY;
        visualPositionInitialized = true;
        if (slowCounter > 0) {
            slowCounter--;
        }
        if (hitFlashCounter > 0) {
            hitFlashCounter--;
        }
        if (invincible && ++invincibleCounter > 38) {
            invincible = false;
            invincibleCounter = 0;
        }
    }
}
