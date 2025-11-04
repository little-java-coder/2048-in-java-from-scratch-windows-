package container;

import java.io.Serializable;
import java.util.HashMap;

public final class Board {
    public boolean moving = false;
    public boolean gridChanged = false;
    public boolean isFull = false;
    public boolean isOver = false;
    
    public int gridSize;
    
    public final HashMap<Long, Tile> tiles;
    
    public Board(int size) {
        this.gridSize = size;
        this.tiles = new HashMap<>(size * size);
    }
}
