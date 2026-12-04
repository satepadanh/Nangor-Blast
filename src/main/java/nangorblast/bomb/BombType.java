package nangorblast.bomb;

public enum BombType {
    NORMAL("Normal Bomb", 'o'),
    PUMPED("Pumped Bomb", 'O'),
    REMOTE("Remote Bomb", '@');;

    private final String displayName;
    private final char symbol;
    BombType(String displayname, char symbol){
        this.displayName = displayname;
        this.symbol = symbol;
    }

    public String getDisplayName(){
        return displayName;
    }

    public char getSymbol(){
        return symbol;
    }
}
