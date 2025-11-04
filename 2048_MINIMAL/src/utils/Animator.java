package utils;

import container.Tile;

import static container.Tile.*;
import static main.IOManager.FPS;

public class Animator {

    public static float speed = 1f;
    
    public static Thread mainAnim;

    public static synchronized void animate() {
        mainAnim = new Thread(() -> {
            int currentState = 0;
            
            double[][] initialPositions = new double[Tile.board.tiles.size()][2];
            double[][] destinationPositions = new double[Tile.board.tiles.size()][2];
            
            int currentIndex = 0;
            try {
                for (int x = 0; x < Tile.board.gridSize; x++) {
                    for (int y = 0; y < Tile.board.gridSize; y++) {
                        Tile tile = Tile.board.tiles.get(getKey(x, y));
                        if (Tile.isEmpty(tile)) continue;
                        initialPositions[currentIndex] = new double[]{tile.getPosX(), tile.getPosY()};
                        destinationPositions[currentIndex] = new double[]{tile.getPosX() + tile.getDPosX(), tile.getPosY() + tile.getDPosY()};
                        currentIndex++;
                    }
                }
            } catch (ArrayIndexOutOfBoundsException ignored) {}

            long currentTime = System.nanoTime();
            while (currentState < FPS) {
                if (!(System.nanoTime() - currentTime >= (long) (50000000.0f / speed / FPS))) continue;
                currentTime = System.nanoTime();
      
                currentState++;
             
                currentIndex = 0;
                for (int x = 0; x < Tile.board.gridSize; x++) {
                    for (int y = 0; y < Tile.board.gridSize; y++) {
                        Tile tile = Tile.board.tiles.get(getKey(x, y));
                        if (Tile.isEmpty(tile)) continue;
                        tile.setPosX((initialPositions[currentIndex][0] * (1 - animationCurve((double) currentState / FPS)) + destinationPositions[currentIndex][0] * animationCurve((double) currentState / FPS)));
                        tile.setPosY((initialPositions[currentIndex][1] * (1 - animationCurve((double) currentState / FPS)) + destinationPositions[currentIndex][1] * animationCurve((double) currentState / FPS)));
                        currentIndex++;
                    }
                }
            }
            end();
        }, "Animation thread");
        mainAnim.start();
    }
    
    private static double animationCurve(double parameter) {
        return Math.pow(Math.sin(0.5 * Math.PI * parameter) / Math.sin(0.5 * Math.PI), 2);
    }
    
    public static double spawnCurve(double parameter) {
        return Math.pow(Math.sin(0.5 * Math.PI * parameter) / Math.sin(0.5 * Math.PI), 2);
    }
    
    public static double mergeCurve(float parameter) {
        return -Math.sqrt(2) / 8 + 1 + Math.sin(Math.PI * (parameter * 0.5 + 0.25)) / 4;
    }
}
