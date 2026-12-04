package nangorblast.bomb;
import nangorblast.utils.Position;
import nangorblast.player.Player;

public abstract class Bomb {
    protected Position position;
    protected BombType type;
    protected Player owner;
    protected int blastRange; //range efektif, dihitung saat bombnya dipasang 
    protected double fuseTime; //sisa waktu
    protected boolean active = true;

    protected Bomb(Position position, BombType type, Player owner, int blastRange, double fuseTime){
        if (position == null || type == null || owner == null){
            throw new IllegalArgumentException("position, type, dan owner tidak boleh null");
        }
        if (blastRange < 1){
            throw new IllegalArgumentException("blastRange minimal 1");
        }
        this.position = position;
        this.type = type;
        this.owner = owner;
        this.blastRange = blastRange;
        this.fuseTime = fuseTime;
    }

    //Kurangin sisa sumbu waktu sebesar waktu yang lewat (berhenti di 0)
    public void tick(double deltaSeconds){
        if (active) {
            fuseTime = Math.max(0, fuseTime - deltaSeconds);
        }
    }

    public boolean isReadyToExplode(){
        return active && fuseTime <= 0;
    }

    //Besar damage ke boss saat vulnarable
    public abstract int getBossDamage();
    public void deactivate(){
        active = false; 
    }

    public boolean occupies(Position tile){
        return active && tile.equals(position);
    }

    public char getSymbol(){
        return type.getSymbol(); 

    }

    public Position getPosition(){ return position; }
    public BombType getType(){
        return type;

    }
    public Player getOwner(){
        return owner;
    }
    public int getBlastRange(){
        return blastRange;
    }
    public double getFuseTime(){
        return fuseTime;
    }
    public boolean isActive(){
        return active; 
    }
}
