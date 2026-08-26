package VRM.item;

import java.awt.Color;

import VRM.config.Variable;
import VRM.entity.Player;
import VRM.main.GamePanel;

/** Un'unica classe configura i diversi potenziamenti statistici provvisori. */
public final class StatItem extends Item {

    public enum Effect {
        DAMAGE, FIRE_RATE, RANGE, MOVEMENT_SPEED, PROJECTILE_SIZE, MAX_LIFE,
        DISSONANCE, COINCIDENCE, FRICTION, RESERVE, REST
    }

    private final Effect effect;

    public StatItem(GamePanel gp, Effect effect, int worldX, int worldY) {
        super(gp, effect.name(), getName(effect), getDescription(effect),
                getBonusDescription(effect), getColor(effect),
                "/VRM/res/items/" + effect.name().toLowerCase() + ".png",
                worldX, worldY);
        this.effect = effect;
    }

    protected void applyEffect(Player player) {
        switch (effect) {
            case DAMAGE -> {
                player.addProjectileDamage(Variable.ITEM_DAMAGE_BONUS);
                player.addMovementSpeed(-Variable.ITEM_MOVEMENT_SPEED_PENALTY);
            }
            case FIRE_RATE -> player.addFireRate(Variable.ITEM_FIRE_RATE_BONUS);
            case RANGE -> player.addProjectileRange(Variable.ITEM_RANGE_BONUS);
            case MOVEMENT_SPEED -> player.addMovementSpeed(Variable.ITEM_MOVEMENT_SPEED_BONUS);
            case PROJECTILE_SIZE -> player.addProjectileSize(Variable.ITEM_PROJECTILE_SIZE_BONUS);
            case MAX_LIFE -> player.addMaxLife(Variable.ITEM_MAX_LIFE_BONUS, true);
            case DISSONANCE -> player.addProjectileBounce();
            case COINCIDENCE -> player.enableCoincidence();
            case FRICTION -> player.enableFriction();
            case RESERVE -> player.enableReserve();
            case REST -> player.addCoinDropChance(Variable.RESTO_COIN_CHANCE_BONUS);
        }
    }

    private static String getName(Effect effect) {
        return switch (effect) {
            case DAMAGE -> "Gravità";
            case FIRE_RATE -> "Scintilla";
            case RANGE -> "Orizzonte";
            case MOVEMENT_SPEED -> "Deriva";
            case PROJECTILE_SIZE -> "Risonanza";
            case MAX_LIFE -> "Sutura";
            case DISSONANCE -> "Disonanza";
            case COINCIDENCE -> "Coincidenza";
            case FRICTION -> "Attrito";
            case RESERVE -> "Riserva";
            case REST -> "Resto";
        };
    }

    private static String getDescription(Effect effect) {
        return switch (effect) {
            case DAMAGE -> "Più potenza, in cambio di un passo più pesante.";
            case FIRE_RATE -> "Riduce il tempo tra due colpi.";
            case RANGE -> "Aumenta la distanza raggiunta dai proiettili.";
            case MOVEMENT_SPEED -> "Aumenta la velocità di movimento.";
            case PROJECTILE_SIZE -> "Aumenta la dimensione dei proiettili.";
            case MAX_LIFE -> "Aumenta la vita massima e ricuce una ferita.";
            case DISSONANCE -> "Permette ai proiettili di rimbalzare una volta.";
            case COINCIDENCE -> "Può generare un secondo colpo parallelo.";
            case FRICTION -> "Rallenta brevemente i nemici colpiti.";
            case RESERVE -> "Riduce il primo danno subito in ogni stanza.";
            case REST -> "Aumenta la probabilità di trovare Residui.";
        };
    }

    private static String getBonusDescription(Effect effect) {
        return switch (effect) {
            case DAMAGE -> "+" + formatBonus(Variable.ITEM_DAMAGE_BONUS)
                    + " danno, -" + Variable.ITEM_MOVEMENT_SPEED_PENALTY + " velocità";
            case FIRE_RATE -> "+" + formatBonus(Variable.ITEM_FIRE_RATE_BONUS) + " cadenza";
            case RANGE -> "+" + formatBonus(Variable.ITEM_RANGE_BONUS) + " gittata";
            case MOVEMENT_SPEED -> "+" + Variable.ITEM_MOVEMENT_SPEED_BONUS + " movimento";
            case PROJECTILE_SIZE -> "+" + Variable.ITEM_PROJECTILE_SIZE_BONUS + " dimensione";
            case MAX_LIFE -> "+1 cuore massimo";
            case DISSONANCE -> "+1 rimbalzo";
            case COINCIDENCE -> Variable.COINCIDENZA_SECOND_SHOT_CHANCE + "% doppio colpo";
            case FRICTION -> "rallentamento all'impatto";
            case RESERVE -> "-0.5 cuore una volta per stanza";
            case REST -> "+" + Variable.RESTO_COIN_CHANCE_BONUS + "% monete";
        };
    }

    private static String formatBonus(float value) {
        return value == Math.round(value)
                ? String.valueOf(Math.round(value))
                : String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    private static Color getColor(Effect effect) {
        return switch (effect) {
            case DAMAGE -> new Color(215, 75, 82);
            case FIRE_RATE -> new Color(235, 190, 70);
            case RANGE -> new Color(80, 165, 220);
            case MOVEMENT_SPEED -> new Color(85, 195, 135);
            case PROJECTILE_SIZE -> new Color(170, 100, 220);
            case MAX_LIFE -> new Color(210, 105, 135);
            case DISSONANCE -> new Color(110, 150, 185);
            case COINCIDENCE -> new Color(225, 175, 105);
            case FRICTION -> new Color(155, 115, 85);
            case RESERVE -> new Color(80, 155, 145);
            case REST -> new Color(190, 160, 85);
        };
    }

    @Override
    public int getMaxStacks() {
        return getMaxStacks(effect);
    }

    public static int getMaxStacks(Effect effect) {
        return switch (effect) {
            case RANGE, FIRE_RATE, DAMAGE, MOVEMENT_SPEED, MAX_LIFE -> 2;
            case PROJECTILE_SIZE -> 3;
            case DISSONANCE, COINCIDENCE, FRICTION, RESERVE, REST -> 1;
        };
    }

    public Effect getEffect() {
        return effect;
    }
}
