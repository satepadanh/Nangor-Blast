package nangorblast.enemy;
import nangorblast.utils.Position;

public class Draco extends BossEnemy {
    private double attackTimer;

    public Draco(Position position, double speed, int scoreValue) {
        super(position, speed, scoreValue);
        this.attackTimer = 0;
    }

    @Override 
    public void update(double dt) {
        // update timer, warning, attack dari attackpattern, cd, vulnerability
    }

    @Override 
    public void chooseAttack() {
        // pilih attack random sesuai kondisi player
    }

    @Override
    public void performAttack() {

    }
 
    public void fireBreath() {
        // attack satu baris/kolom dari player
    }

    public void bite() {
        // attack tile depan draco. phase 2 range nya jadi 2 tile
    }

    public void swoop() {
        // loncat ke player + nyerang
    }

    public void wingGust() {
        // aoe 8 tile di sekitar draco. phase 2 24 tile
    }

    public double getAttackTimer() {
        return attackTimer;
    }
}
