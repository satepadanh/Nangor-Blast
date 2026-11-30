package nangorblast.powerups;

import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;
import nangorblast.player.Player;
import nangorblast.utils.Position;

public class PowerUp {
    private static final double DROP_CHANCE = 0.30;

    private final Position position;
    private final PowerUpType type;
    private boolean active = true;

    public PowerUp(Position position, PowerUpType type) {
        this.position = Objects.requireNonNull(position, "position");
        this.type = Objects.requireNonNull(type, "type");
    }

    /** Call once when a Destructible Block is destroyed and its tile opens. */
    public static Optional<PowerUp> rollDrop(Position position, RandomGenerator random) {
        if (random.nextDouble() >= DROP_CHANCE) {
            return Optional.empty();
        }
        PowerUpType[] types = PowerUpType.values();
        return Optional.of(new PowerUp(position, types[random.nextInt(types.length)]));
    }

    /** The game calls this when a player enters the item's tile. */
    public void apply(Player player) {
        if (!active || player.getLives() == 0) {
            return;
        }
        player.applyPowerUp(type);
        active = false;
    }

    public Position getPosition() {
        return position;
    }

    public PowerUpType getType() {
        return type;
    }

    public boolean isActive() {
        return active;
    }
}
