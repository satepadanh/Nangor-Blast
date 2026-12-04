package nangorblast.enemy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import nangorblast.core.Game;
import nangorblast.utils.Direction;
import nangorblast.utils.Position;

public class Draco extends BossEnemy {
    private enum Stage { READY, WARNING, ATTACKING, COOLDOWN }
    private static final double WARNING_SECONDS = 1.0;
    private static final double COOLDOWN_SECONDS = 5.0;
    private static final double VULNERABLE_SECONDS = 4.0;
    private final Random random = new Random();
    private Game game;
    private Stage stage = Stage.READY;
    private double attackTimer;
    private double attackDuration;
    private AttackPattern lastAttack;
    private List<Position> attackTiles = List.of();
    private List<Position> swoopPath = List.of();
    private int swoopStepIndex = 0;
    private long attackId = Long.MIN_VALUE / 2;

    public Draco(Position position, double speed, int scoreValue) {
        super(position, speed, scoreValue);
    }

    public void setGame(Game game) {
        this.game = Objects.requireNonNull(game, "game");
    }

    @Override
    public void update(double dt) {
        if (!isAlive() || game == null || !Double.isFinite(dt) || dt <= 0) {
            return;
        }
        switch (stage) {
            case READY -> chooseAttack();
            case WARNING -> {
                attackTimer -= dt;
                if (attackTimer <= 0) {
                    stage = Stage.ATTACKING;
                    attackTimer = attackDuration;
                    performAttack();
                }
            }
            case ATTACKING -> {
                double previous = attackDuration - attackTimer;
                attackTimer -= dt;
                if (attackPattern == AttackPattern.SWOOP && !swoopPath.isEmpty()) {
                    double elapsed = Math.min(attackDuration, previous + dt);
                    int targetIndex = Math.min(swoopPath.size(), (int) Math.floor(elapsed / attackDuration * swoopPath.size()));

                    while (swoopStepIndex < targetIndex) {
                        Position next = swoopPath.get(swoopStepIndex);
                        if (!canOccupy(next)) {
                            swoopStepIndex = swoopPath.size();
                            break;
                        }
                        if (next.equals(game.getPlayer().getPosition())) {
                            game.applyPlayerDamage(attackId);
                            swoopStepIndex = swoopPath.size();
                            break;
                        }
                        position = next;
                        swoopStepIndex++;
                    }
                } 
                else {
                    dealAttackDamage();
                }
                if (position.equals(game.getPlayer().getPosition())) {
                    game.applyPlayerDamage(attackId);
                }
                if (attackTimer <= 0) {
                    stage = Stage.COOLDOWN;
                    attackTimer = COOLDOWN_SECONDS;
                    vulnerable = attackPattern == AttackPattern.FIRE_BREATH
                            || attackPattern == AttackPattern.SWOOP;
                }
            }
            case COOLDOWN -> {
                attackTimer = Math.max(0, attackTimer - dt);
                vulnerable = (attackPattern == AttackPattern.FIRE_BREATH || attackPattern == AttackPattern.SWOOP) && attackTimer > COOLDOWN_SECONDS - VULNERABLE_SECONDS;
                if (attackTimer <= 0) {
                    vulnerable = false;
                    attackTiles = List.of();
                    swoopPath = List.of();
                    stage = Stage.READY;
                }
            }
        }
    }

    @Override
    public void chooseAttack() {
        if (stage != Stage.READY || game == null || !isAlive()
                || game.getPlayer() == null) {
            return;
        }
        Position target = game.getPlayer().getPosition();
        List<AttackPattern> choices = new ArrayList<>();
        int dx = Math.abs(position.getX() - target.getX());
        int dy = Math.abs(position.getY() - target.getY());
        int gustRadius = currentPhase == 2 ? 2 : 1;
        if (Math.max(dx, dy) <= gustRadius && dx + dy > 0) {
            choices.add(AttackPattern.WING_GUST);
        }
        Direction line = lineDirection(position, target);
        if (line != null) {
            direction = line;
            if (hasClearLineTo(target)) {
                choices.add(AttackPattern.FIRE_BREATH);
                int biteRange = currentPhase == 2 ? 2 : 1;
                if (manhattan(position, target) <= biteRange) {
                    choices.add(AttackPattern.BITE);
                }
            }
            if (swoopLine(target).contains(target)) {
                choices.add(AttackPattern.SWOOP);
            }
        }
        if (choices.isEmpty()) {
            return;
        }
        if (choices.size() > 1) {
            choices.remove(lastAttack);
        }
        attackPattern = choices.get(random.nextInt(choices.size()));
        lastAttack = attackPattern;
        attackId++;
        switch (attackPattern) {
            case FIRE_BREATH -> fireBreath();
            case BITE -> bite();
            case SWOOP -> swoop();
            case WING_GUST -> wingGust();
        }
        vulnerable = false;
        stage = Stage.WARNING;
        attackTimer = WARNING_SECONDS;
    }

    @Override
    public void performAttack() {
        if (stage != Stage.ATTACKING) {
            return;
        }
        if (attackPattern != AttackPattern.SWOOP) {
            dealAttackDamage();
        }
    }
 
    public void fireBreath() {
        attackDuration = currentPhase == 2 ? 0.5 : 1.0;
        List<Position> tiles = new ArrayList<>();
        for (Position p = position.move(direction); game.getMap().inBounds(p); p = p.move(direction)) {
            if (!game.getMap().isWalkable(p)) {
                break;
            }
            tiles.add(p);
        }
        attackTiles = List.copyOf(tiles);
        swoopPath = List.of();
    }

    public void bite() {
        attackDuration = 0.75;
        List<Position> tiles = new ArrayList<>();
        for (int i = 1; i <= (currentPhase == 2 ? 2 : 1); i++) {
            Position p = position.move(direction, i);
            if (!game.getMap().isWalkable(p)) {
                break;
            }
            tiles.add(p);
        }
        attackTiles = List.copyOf(tiles);
        swoopPath = List.of();
    }

    public void swoop() {
        attackDuration = currentPhase == 2 ? 0.5 : 1.0;
        swoopPath = List.copyOf(swoopLine(game.getPlayer().getPosition()));
        swoopStepIndex = 0;
        attackTiles = swoopPath;
    }

    public void wingGust() {
        attackDuration = 1.0;
        int radius = currentPhase == 2 ? 2 : 1;
        List<Position> tiles = new ArrayList<>();
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                Position p = new Position(position.getX() + dx, position.getY() + dy);
                if (game.getMap().isWalkable(p)) {
                    tiles.add(p);
                }
            }
        }
        attackTiles = List.copyOf(tiles);
        swoopPath = List.of();
    }

    private List<Position> swoopLine(Position target) {
        Direction toward = lineDirection(position, target);
        if (toward == null) {
            return List.of();
        }
        List<Position> path = new ArrayList<>();
        for (Position p = position.move(toward);
                game.getMap().inBounds(p); p = p.move(toward)) {
            if (!game.getMap().isWalkable(p)) {
                break;
            }
            if (!canOccupy(p) && !p.equals(target)) {
                break;
            }
            path.add(p);
            if (p.equals(target)) {
                break;
            }
        }
        return path;
    }

    private boolean hasClearLineTo(Position target) {
        Direction toward = lineDirection(position, target);
        if (toward == null) {
            return false;
        }
        for (Position p = position.move(toward);
                game.getMap().inBounds(p);
                p = p.move(toward)) {
            if (!game.getMap().isWalkable(p)) {
                return false;
            }
            if (p.equals(target)) {
                return true;
            }
        }
        return false;
    }

    private boolean canOccupy(Position p) {
        if (!game.getMap().isWalkable(p)) {
            return false;
        }
        for (Enemy e : game.getEnemies()) {
            if (e != this && e.isAlive() && p.equals(e.getPosition())) {
                return false;
            }
        }
        for (var b : game.getBombs()) {
            if (b.isActive() && b.occupies(p)) {
                return false;
            }
        }
        return true;
    }

    private void dealAttackDamage() {
        if (game.getPlayer() != null && attackTiles.contains(game.getPlayer().getPosition())) {
            game.applyPlayerDamage(attackId);
        }
    }

    private static int manhattan(Position a, Position b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }

    private static Direction lineDirection(Position from, Position to) {
        if (from.getX() == to.getX()) {
            if (to.getY() > from.getY()) {
                return Direction.DOWN;
            }
            if (to.getY() < from.getY()) {
                return Direction.UP;
            }
        }
        if (from.getY() == to.getY()) {
            if (to.getX() > from.getX()) {
                return Direction.RIGHT;
            }
            if (to.getX() < from.getX()) {
                return Direction.LEFT;
            }
        }
        return null;
    }

    public List<Position> getWarningTiles() {
        return stage == Stage.WARNING ? attackTiles : List.of();
    }

    public List<Position> getActiveAttackTiles() {
        return stage == Stage.ATTACKING ? attackTiles : List.of();
    }

    public double getAttackTimer() {
        return attackTimer;
    }

    public String getAttackStage() {
        return stage.name();
    }
}
