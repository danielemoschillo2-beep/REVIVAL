package VRM.item;

import java.awt.Color;

import VRM.config.Variable;
import VRM.entity.Player;
import VRM.main.GamePanel;

/** Un'unica classe configura i diversi potenziamenti statistici provvisori. */
public final class StatItem extends Item {

    public enum Effect {
        DAMAGE, FIRE_RATE, RANGE, MOVEMENT_SPEED
    }

    private final Effect effect;

    public StatItem(GamePanel gp, Effect effect, int worldX, int worldY) {
        super(gp, effect.name(), getName(effect), getDescription(effect),
                getBonusDescription(effect), getColor(effect), worldX, worldY);
        this.effect = effect;
    }

    @Override
    protected void applyEffect(Player player) {
        switch (effect) {
            case DAMAGE -> player.addProjectileDamage(Variable.ITEM_DAMAGE_BONUS);
            case FIRE_RATE -> player.addFireRate(Variable.ITEM_FIRE_RATE_BONUS);
            case RANGE -> player.addProjectileRange(Variable.ITEM_RANGE_BONUS);
            case MOVEMENT_SPEED -> player.addMovementSpeed(Variable.ITEM_MOVEMENT_SPEED_BONUS);
        }
    }

    private static String getName(Effect effect) {
        return switch (effect) {
            case DAMAGE -> "Pensiero lucido";
            case FIRE_RATE -> "Tempo ritrovato";
            case RANGE -> "Orizzonte";
            case MOVEMENT_SPEED -> "Passo leggero";
        };
    }

    private static String getDescription(Effect effect) {
        return switch (effect) {
            case DAMAGE -> "Aumenta il danno dei proiettili.";
            case FIRE_RATE -> "Riduce il tempo tra due colpi.";
            case RANGE -> "Aumenta la distanza raggiunta dai proiettili.";
            case MOVEMENT_SPEED -> "Aumenta la velocità di movimento.";
        };
    }

    private static String getBonusDescription(Effect effect) {
        return switch (effect) {
            case DAMAGE -> "+" + formatBonus(Variable.ITEM_DAMAGE_BONUS) + " danno";
            case FIRE_RATE -> "+" + formatBonus(Variable.ITEM_FIRE_RATE_BONUS) + " cadenza";
            case RANGE -> "+" + formatBonus(Variable.ITEM_RANGE_BONUS) + " gittata";
            case MOVEMENT_SPEED -> "+" + Variable.ITEM_MOVEMENT_SPEED_BONUS + " movimento";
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
        };
    }
}
