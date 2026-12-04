package nangorblast.bomb;
import java.util.ArrayList;
import java.util.List;
import nangorblast.block.Block;
import nangorblast.player.Player;
import nangorblast.utils.Direction;
import nangorblast.utils.Position;
import nangorblast.map.GameMap;

public class Explosion {
    public static final double DURATION = 0.5;
    private Position position;
    private int blastRange;
    private final Player owner;
    private final List<Position> area;
    private final List<Block> destroyedBlocks;
    private double remainingDuration;
    private boolean active = true;  
    
    private Explosion(Position position, int blastRange, Player owner, List<Position> area, List<Block> destroyedBlocks){
        this.position = position;
        this.blastRange = blastRange;
        this.owner = owner;
        this.area = List.copyOf(area);
        this.destroyedBlocks = List.copyOf(destroyedBlocks);
        this.remainingDuration = DURATION;
    }

    //Menghitung area ledakan, block yang hancur dihapus dari map dan dikembalikan lewat DestroyedBlocks()
    public static Explosion spread(Bomb bomb, GameMap map){
        Position origin = bomb.getPosition();
        List<Position> area = new ArrayList<>();
        List<Block> destroyed = new ArrayList<>();
        area.add(origin);

        for (Direction d : Direction.values()){
            for (int i = 1; i <= bomb.getBlastRange(); i++){
                Position p = origin.move(d, i);
                if (!map.inBounds(p)) break;

                Block block = map.getBlockAt(p);
                if (block != null) {
                    if (block.onHit(bomb.getType())){   //hancur?
                        map.removeBlock(p);
                        destroyed.add(block);
                    }
                    //Ledakan berhenti di block apapun, baik hancur maupun tidak
                    break;
                }
                area.add(p);
            }
        }
        return new Explosion(origin, bomb.getBlastRange(), bomb.getOwner(), area, destroyed);
    }

    public void tick(double deltaSeconds){
        if (!active) return;
        remainingDuration -= deltaSeconds;
        if (remainingDuration <= 0){
            remainingDuration = 0;
            active = false;
        }
    }

   //cek jika tile kena ledakan
    public boolean covers(Position p) {
        return active && area.contains(p);
    }

    public Position getPosition(){
        return position;
    }
    public int getBlastRange(){
        return blastRange;
    }
    public Player getOwner(){
        return owner;
    }
    public List<Position> getArea(){
        return area;
    }
    public List<Block> getDestroyedBlocks(){
        return destroyedBlocks;
    }
    public double getRemainingDuration(){
        return remainingDuration;
    }
    public boolean isActive(){
        return active;
    }

}
