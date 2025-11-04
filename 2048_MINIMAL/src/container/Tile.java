package container;

import initializers.Colors;
import main.IOManager;
import utils.Animator;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import static main.IOManager.FPS;
import static main.IOManager.gridSize;
import static utils.PowersOf2.POWERS_OF_2;

public class Tile {
    private int x;
    private int y;
    private int dx = 0;
    private int dy = 0;
    private int value;
    
    private double posX;
    private double posY;
    private double dPosX;
    private double dPosY;
    
    private Long key;
    
    private double size = 0;
    
    public static Board board = new Board(gridSize);
    
    public final static String[] NAMES = {
            "10.6 UD", "21.2 UD", "42.5 UD", "85.0 UD", "170 UD",
    };
    
    static {
        randomTile();
        randomTile();
    }
    
    public enum Direction {
        DOWN, RIGHT, LEFT, UP
    }
    
    public enum ColoringType {
        PLAIN, CHECKERBOARD
    }
    
    Tile(int x, int y, int value) {
        // проверяем, чтобы плитка находилась внутри сетки
        if (x >= board.gridSize || x < 0 || y >= board.gridSize || y < 0)
            throw new IllegalArgumentException("Tile is outside the grid");
        
        this.x = x;
        this.y = y;
        this.value = value;
        
        // вычисление относительного расположения плитки
        this.posX = 0.05f + 0.9f * ((float)(x + 0.05) / board.gridSize);
        this.posY = 0.05f + 0.9f * ((float)(y + 0.05) / board.gridSize);
        
        this.key = getKey(x, y);
        
        // add this tile to the map of the current board
        board.tiles.put(getKey(x, y), this);
        
        // анимация появления плитки
        new Thread(() -> {
            int currentState = 0;
            long currentTime = System.nanoTime();
            while (currentState < FPS) {
                if (!(System.nanoTime() - currentTime >= (long) (100000000.0f / Animator.speed / FPS))) continue;
                currentTime = System.nanoTime();
                currentState++;
                this.size = Animator.spawnCurve(currentState / (float) FPS);
            }
        }, "Resizing").start();
    }
    
    
    public void setPosX(double x) {
        this.posX = x;
    }
    
    public void setPosY(double y) {
        this.posY = y;
    }
    
    public double getPosX() {
        return this.posX;
    }
    
    public double getPosY() {
        return this.posY;
    }
    
    public double getDPosX() {
        return this.dPosX;
    }
    
    public double getDPosY() {
        return this.dPosY;
    }
    
    public int getVal() {
        return this.value;
    }
    
    public void setVal(int val) {
        this.value = val;
    }
    
    public Long getKey() {
        return this.key;
    }
    
    public void setSize(double size) {
        this.size = size;
    }
    
    public void setDPosY(double dPosY) {
        this.dPosY = dPosY;
    }
    
    public void setDPosX(double dPosX) {
        this.dPosX = dPosX;
    }
    
    public int getDY() {
        return dy;
    }
    
    public void setDY(int dy) {
        this.dy = dy;
    }
    
    public int getDX() {
        return dx;
    }
    
    public void setDX(int dx) {
        this.dx = dx;
    }
    
    public void update() {
        this.key = getKey(x, y);
    }
    
    public Color getColor() {
        return Colors.basicColors[value];
    }
    
    public ColoringType getColoringType() {
        if (value > 75) return ColoringType.CHECKERBOARD;
        return ColoringType.PLAIN;
    }
    
    public double getSize() {
        return this.size;
    }
    
    public final String getName() {
        if (value < 123) return POWERS_OF_2[value].toString();
        return NAMES[value - 123];
    }
    
    public static Long getKey(int x, int y) {
        return ((long) x << 32) | y;
    }
    
    public static boolean isEmpty(Tile tile) {
        return tile == null;
    }
    
    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Tile)) return false;
        return value == (((Tile)object).value);
    }
    
    public static void move(Direction direction) {
        if (board.moving) return;
        board.moving = true;
        
        write(direction);
        
        board.gridChanged = false;
        
        Collection<Tile> lastConfig = board.tiles.values();
        for (Tile tile0 : lastConfig) {
            board.gridChanged = board.gridChanged || (tile0.dx != 0 || tile0.dy != 0);
        }
        
        if (!board.gridChanged) {
            board.moving = false;
            return;
        }
        
        Animator.animate();
    }
    
    public static void write(Direction direction) {
        shift(direction);
        merge(direction);
    }
    
    public static void shift(Direction direction) {
        
        if (direction == Direction.RIGHT) {
            for (int y = 0; y < gridSize; y++) {
                for (int x = gridSize - 1; x > -1; x--) {
                    if (isEmpty(board.tiles.get(getKey(x, y)))) {
                        for (int xx = x - 1; xx > -1; xx--) {
                            Tile tile = board.tiles.get(getKey(xx, y));
                            if (!isEmpty(tile)) {
                                shift(tile, direction);
                            }
                        }
                    }
                }
            }
        } else if (direction == Direction.DOWN) {
            for (int x = 0; x < gridSize; x++) {
                for (int y = gridSize - 1; y > -1; y--) {
                    if (isEmpty(board.tiles.get(getKey(x, y)))) {
                        for (int yy = y - 1; yy > -1; yy--) {
                            Tile tile = board.tiles.get(getKey(x, yy));
                            if (!isEmpty(tile)) {
                                shift(tile, direction);
                            }
                        }
                    }
                }
            }
        } else if (direction == Direction.LEFT) {
            for (int y = 0; y < gridSize; y++) {
                for (int x = 0; x < gridSize; x++) {
                    if (isEmpty(board.tiles.get(getKey(x, y)))) {
                        for (int xx = x + 1; xx < gridSize; xx++) {
                            Tile tile = board.tiles.get(getKey(xx, y));
                            if (!isEmpty(tile)) {
                                shift(tile, direction);
                            }
                        }
                    }
                }
            }
        } else if (direction == Direction.UP) {
            for (int x = 0; x < gridSize; x++) {
                for (int y = 0; y < gridSize; y++) {
                    if (isEmpty(board.tiles.get(getKey(x, y)))) {
                        for (int yy = y + 1; yy < gridSize; yy++) {
                            Tile tile = board.tiles.get(getKey(x, yy));
                            if (!isEmpty(tile)) {
                                shift(tile, direction);
                            }
                        }
                    }
                }
            }
        }
    }
    
    public static void merge(Direction direction) {
        boolean lock;
        Tile last, current;
        
        
        if (direction == Direction.RIGHT) {
            for (int y = 0; y < board.gridSize; y++) {
                last = board.tiles.get(getKey(board.gridSize - 1, y));
                lock = false;
                for (int x = board.gridSize - 2; x >= 0; x--) {
                    current = board.tiles.get(getKey(x, y));
                    if (Tile.isEmpty(last)) {
                        last = current;
                        continue;
                    }
                    if (Tile.isEmpty(current)) {
                        continue;
                    }
                    if (lock) {
                        lock = false;
                        last = board.tiles.get(getKey(x, y));
                        continue;
                    }
                    if (current.equals(last)) {
                        lock = true;
                        for (int xx = x; xx > -1; xx--) {
                            if (isEmpty(board.tiles.get(getKey(xx, y)))) continue;
                            shift(board.tiles.get(getKey(xx, y)), direction);
                            board.tiles.get(getKey(xx, y)).update();
                        }
                    }
                    last = board.tiles.get(getKey(x, y));
                }
            }
        } else if (direction == Direction.DOWN) {
            for (int x = 0; x < gridSize; x++) {
                last = board.tiles.get(getKey(x, gridSize - 1));
                lock = false;
                for (int y = gridSize - 2; y >= 0; y--) {
                    current = board.tiles.get(getKey(x, y));
                    if (last == null) {
                        last = current;
                        continue;
                    }
                    if (current == null) {
                        continue;
                    }
                    if (lock) {
                        lock = false;
                        last = board.tiles.get(getKey(x, y));
                        continue;
                    }
                    if (current.equals(last)) {
                        lock = true;
                        for (int yy = y; yy > -1; yy--) {
                            if (!isEmpty(board.tiles.get(getKey(x, yy)))) {
                                shift(board.tiles.get(getKey(x, yy)), direction);
                                board.tiles.get(getKey(x, yy)).update();
                            }
                        }
                    }
                    last = board.tiles.get(getKey(x, y));
                }
            }
        } else if (direction == Direction.LEFT) {
            for (int y = 0; y < gridSize; y++) {
                last = board.tiles.get(getKey(0, y));
                lock = false;
                for (int x = 1; x < gridSize; x++) {
                    current = board.tiles.get(getKey(x, y));
                    if (last == null) {
                        last = current;
                        continue;
                    }
                    if (current == null) {
                        continue;
                    }
                    if (lock) {
                        lock = false;
                        last = board.tiles.get(getKey(x, y));
                        continue;
                    }
                    if (current.equals(last)) {
                        lock = true;
                        for (int xx = x; xx < gridSize; xx++) {
                            if (!isEmpty(board.tiles.get(getKey(xx, y)))) {
                                shift(board.tiles.get(getKey(xx, y)), direction);
                                board.tiles.get(getKey(xx, y)).update();
                            }
                        }
                    }
                    last = board.tiles.get(getKey(x, y));
                }
            }
        } else if (direction == Direction.UP) {
            for (int x = 0; x < board.gridSize; x++) {
                last = board.tiles.get(getKey(x, 0));
                lock = false;
                for (int y = 1; y < board.gridSize; y++) {
                    current = board.tiles.get(getKey(x, y));
                    if (last == null) {
                        last = current;
                        continue;
                    }
                    if (current == null) {
                        continue;
                    }
                    if (lock) {
                        lock = false;
                        last = board.tiles.get(getKey(x, y));
                        continue;
                    }
                    if (current.equals(last)) {
                        lock = true;
                        for (int yy = y; yy < board.gridSize; yy++) {
                            if (!isEmpty(board.tiles.get(getKey(x, yy)))) {
                                shift(board.tiles.get(getKey(x, yy)), direction);
                                board.tiles.get(getKey(x, yy)).update();
                            }
                            ;
                        }
                    }
                    last = board.tiles.get(getKey(x, y));
                }
            }
        }
        
    }
    
    public static void shift(Tile tile, Direction direction) {
        
        if (direction == Direction.RIGHT) {
            tile.dx++;
            tile.dPosX += 0.9f / board.gridSize;
        } else if (direction == Direction.DOWN) {
            tile.dy++;
            tile.dPosY += 0.9f / board.gridSize;
        } else if (direction == Direction.LEFT) {
            tile.dx--;
            tile.dPosX -= 0.9f / board.gridSize;
        } else if (direction == Direction.UP) {
            tile.dy--;
            tile.dPosY -= 0.9f / board.gridSize;
        }
        
    }
    
    public static void end() {
        HashMap<Long, Tile> tiles = board.tiles;
        
        // tile updating system
        for (int i = 0; i < tiles.values().size(); i++) {
            Tile curr = tiles.get(((Tile)tiles.values().toArray()[i]).getKey());
            curr.x += curr.dx;
            curr.y += curr.dy;
            curr.dx = (curr.dy = 0);
            curr.dPosX = (curr.dPosY = 0);
            curr.posX = 0.05f + 0.9f * ((float)(curr.x + 0.05) / board.gridSize);
            curr.posY = 0.05f + 0.9f * ((float)(curr.y + 0.05) / board.gridSize);
        }
        
        for (int x = 0; x < board.gridSize; x++) {
            for (int y = 0; y < board.gridSize; y++) {
                
                ArrayList<Tile> tilesInOneCell = new ArrayList<>();
                for (int i = 0; i < tiles.values().size(); i++) {
                    Tile curr = (Tile)tiles.values().toArray()[i];
                    if (curr.x != x || curr.y != y) continue;
                    tilesInOneCell.add(curr);
                }
                
                if (tilesInOneCell.size() == 2) {
                    tiles.remove(tilesInOneCell.get(0).getKey());
                    
                    tiles.get(tilesInOneCell.get(1).getKey()).setVal(tilesInOneCell.get(0).value + 1);
                    
                    if (Animator.speed < 5000f) {
                        new Thread(() -> {
                            int currentState = 0;
                            long currentTime = System.nanoTime();
                            try {
                                while (currentState < FPS) {
                                    if (!(System.nanoTime() - currentTime >= (long) (100000000.0f / Animator.speed / FPS))) continue;
                                    currentTime = System.nanoTime();
                                    currentState++;
                                    tiles.get(tilesInOneCell.get(1).getKey()).size = Animator.mergeCurve(currentState / (float) FPS);
                                }
                            } catch (NullPointerException e) {
                            
                            }
                        }, "Resizing when two tiles merged").start();
                    }
                }
            }
        }
        
        Object[] current = tiles.values().toArray();
        for (int i = 0; i < tiles.values().size(); i++) {
            ((Tile) current[i]).update();
        }
        
        ArrayList<Object> buffer = new ArrayList<>(tiles.values());
        tiles.clear();
        for (int i = 0; i < buffer.size(); i++) {
            tiles.put(((Tile)buffer.get(i)).getKey(), (Tile)buffer.get(i));
        }
        
        for (int i = 0; i < 1; i++) {
            board.isFull = initIsFull(tiles, board.gridSize, board.gridSize);
            if (board.gridChanged && !board.isFull) randomTile();
            else break;
        }
        
        board.moving = false;
        
        if (!initIsFull(board.tiles, board.gridSize, board.gridSize)) {
            board.isOver = false;
            return;
        }
        
        board.isOver = true;
        
        for (int x = 0; x < board.gridSize - 1; x++) {
            for (int y = 0; y < board.gridSize; y++) {
                board.isOver &= !(get(x, y).getVal() == (get(x + 1, y).getVal()));
            }
        }
        
        for (int x = 0; x < board.gridSize; x++) {
            for (int y = 0; y < board.gridSize - 1; y++) {
                board.isOver &= !(get(x, y).getVal() == (get(x, y + 1).getVal()));
            }
        }
        
        if (board.isOver) new Thread(() -> {
            long lastTime = System.nanoTime();
            while (IOManager.timer > 0) {
                IOManager.timer = (int) (3000L - (System.nanoTime() - lastTime) / 1000000L);
            }
            System.exit(0);
        }).start();
    }
    
    public static boolean initIsFull(HashMap<Long, Tile> tilesOfWindow, int gridWidth, int gridHeight) {
        return tilesOfWindow.values().size() == gridWidth * gridHeight;
    }
    
    public static void randomTile() {
        // empty tiles
        ArrayList<int[]> availableTiles = new ArrayList<>();
        
        // if the tile is empty, add it to available tiles list
        for (int x = 0; x < board.gridSize; x++) for (int y = 0; y < board.gridSize; y++)
            if (isEmpty(get(x, y))) availableTiles.add(new int[]{x, y});
            
        // pick random (x, y) from available tiles list
        int[] pos = availableTiles.get((int)(availableTiles.size() * Math.random()));
        
        // add a new tile with this position
        new Tile(pos[0], pos[1], Math.random() > 0.9 ? 2 : 1);
    }
    
    public static Tile get(int x, int y) {
        return board.tiles.get(getKey(x, y));
    }
}
