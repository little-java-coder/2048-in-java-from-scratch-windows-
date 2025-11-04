package main;

import container.Tile;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ConcurrentModificationException;

import static container.Tile.*;
import static initializers.Colors.*;

public class IOManager extends JPanel implements Runnable {
    
    private final static Toolkit toolkit = Toolkit.getDefaultToolkit();
    
    public static int gridSize;
    
    public final static int SIDE_OF_WINDOW = (int) ((int) (toolkit.getScreenSize().width / 1.618) * 9 / 16.0);
    public static final double ARC = 0.05;
    public static final JFrame MAIN_FRAME;
    private static final float[] CHECKERBOARD_OFFSETS_X = {0.5f, 0.75f, 0.25f, 0.5f, 0.25f, 0.0f};
    private static final float[] CHECKERBOARD_OFFSETS_Y = {0.0f, 0.25f, 0.5f, 0.25f, 0.75f, 0.5f};
    
    public static Font font;
    public static int FPS =
            GraphicsEnvironment
                    .getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice()
                    .getDisplayMode()
                    .getRefreshRate();
    
    private static int objectCount = 0;
    
    public static int timer = 3000;
    
    private IOManager() {
        objectCount++;
        if (objectCount > 1) {
            objectCount = 0;
            throw new UnsupportedOperationException("cannot instantiate 2 singletons");
        }
    }
    
    static {
        // ============================================== font loading ===========================================
        try {
            File f = new File("ClearSans-Bold.ttf");
            font = Font.createFont(Font.TRUETYPE_FONT, f);
        } catch (Exception e) {
            System.err.println("404: missing font");
            System.exit(404);
        }
        
        IOManager singleton = new IOManager();
        
        // ============================================== frame settings ===========================================
        MAIN_FRAME = new JFrame("2048");
        MAIN_FRAME.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        MAIN_FRAME.pack();
        MAIN_FRAME.setSize(SIDE_OF_WINDOW + 16, SIDE_OF_WINDOW + 39);
        MAIN_FRAME.add(singleton);
        MAIN_FRAME.setLocationRelativeTo(null);
        
        // ============================================== controls ============================================
        MAIN_FRAME.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_W || e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_KP_UP) Tile.move(Direction.UP);
                if (e.getKeyCode() == KeyEvent.VK_A || e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_KP_LEFT) Tile.move(Direction.LEFT);
                if (e.getKeyCode() == KeyEvent.VK_S || e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_KP_DOWN) Tile.move(Direction.DOWN);
                if (e.getKeyCode() == KeyEvent.VK_D || e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_KP_RIGHT) Tile.move(Direction.RIGHT);
            }
        });
        
        MAIN_FRAME.setVisible(true);
        
        new Thread(singleton).start();
    }
    
    public static void main(String[] args) {
        if (args.length == 1)
            gridSize = Integer.parseInt(args[0]);
        else gridSize = 4;
    }
    
    @Override
    public void run() {
        long startTime = System.nanoTime();
        while (true) {
            if (System.nanoTime() - startTime > 1000000000 / FPS) {
                repaint();
                startTime = System.nanoTime();
            }
        }
    }
    
    @Override
    protected void paintComponent(Graphics gg) {
        super.paintComponent(gg);
        Graphics2D g = (Graphics2D) gg;
        
        // ============================================== general ============================================
        
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // background
        g.setColor(new Color(250, 248, 239));
        g.fillRect(0, 0, WIDTH, SIDE_OF_WINDOW);
        
        // ============================================= game field ===========================================
        
        // background
        g.setColor(new Color(187, 173, 160));
        g.fillRoundRect(
                (int) (0.05 * SIDE_OF_WINDOW),
                (int) (0.05 * SIDE_OF_WINDOW),
                (int) (0.9 * SIDE_OF_WINDOW),
                (int) (0.9 * SIDE_OF_WINDOW),
                (int) (ARC / gridSize * SIDE_OF_WINDOW),
                (int) (ARC / gridSize * SIDE_OF_WINDOW)
        );
        
        // cells
        g.setColor(new Color(205, 193, 180));
        for (int x = 0; x < gridSize; x++)
            for (int y = 0; y < gridSize; y++) {
                g.fillRoundRect(
                        (int) ((
                                0.05 + 0.9 * ((float) (x + 0.05) / gridSize)
                        ) * SIDE_OF_WINDOW),
                        (int) ((
                                0.05 + 0.9 * ((float) (y + 0.05) / gridSize)
                        ) * SIDE_OF_WINDOW),
                        (int) (
                                0.81 / gridSize
                                        * SIDE_OF_WINDOW),
                        (int) (
                                0.81 / gridSize
                                        * SIDE_OF_WINDOW),
                        (int) (
                                ARC / gridSize
                                        * SIDE_OF_WINDOW),
                        (int) (
                                ARC / gridSize
                                        * SIDE_OF_WINDOW)
                );
            }
        
        // tiles
        
        // copy the values from the main hashmap
        Collection<Tile> lastValues = new ArrayList<>();
        Object[] tileArr;
        
        try {
            tileArr = Tile.board.tiles.values().toArray();
            for (int i = 0; i < Tile.board.tiles.values().size(); i++)
                if (!isEmpty((Tile) tileArr[i])) lastValues.add((Tile) tileArr[i]);
        } catch (ConcurrentModificationException | ArrayIndexOutOfBoundsException ignored) {}
        
        Object[] lastValues0 = lastValues.toArray();
        
        // draw the tiles
        for (int j = 0; j < lastValues0.length; j++) {
            Tile tile = (Tile) lastValues0[j];
            
            double rectangleX = tile.getPosX() - 0.405f / gridSize * (tile.getSize() - 1);
            double rectangleY = tile.getPosY() - 0.405f / gridSize * (tile.getSize() - 1);
            
            double side = 0.81f / gridSize * tile.getSize();
            
            g.setColor(tile.getColor());
            
            // main rectangle
            g.fillRoundRect(
                    (int) (rectangleX * SIDE_OF_WINDOW),
                    (int) (rectangleY * SIDE_OF_WINDOW),
                    (int) (side * SIDE_OF_WINDOW),
                    (int) (side * SIDE_OF_WINDOW),
                    (int) (ARC / gridSize * tile.getSize() * SIDE_OF_WINDOW),
                    (int) (ARC / gridSize * tile.getSize() * SIDE_OF_WINDOW)
            );
            
            if (tile.getColoringType() == ColoringType.CHECKERBOARD) {
                final double halfSide = side / 2.0;
                final double quarterSide = side / 4.0;
                final double roundRadius = ARC / gridSize * tile.getSize();
                
                g.setColor(secondaryColors[tile.getVal()]);
                
                // other rectangles, if tile has checkerboard pattern
                g.fillRoundRect(
                        (int) ((rectangleX + halfSide) * SIDE_OF_WINDOW),
                        (int) (rectangleY * SIDE_OF_WINDOW),
                        (int) (halfSide * SIDE_OF_WINDOW),
                        (int) (halfSide * SIDE_OF_WINDOW),
                        (int) (roundRadius * SIDE_OF_WINDOW),
                        (int) (roundRadius * SIDE_OF_WINDOW)
                );
                
                g.fillRoundRect(
                        (int) (rectangleX * SIDE_OF_WINDOW),
                        (int) ((rectangleY + halfSide) * SIDE_OF_WINDOW),
                        (int) (halfSide * SIDE_OF_WINDOW),
                        (int) (halfSide * SIDE_OF_WINDOW),
                        (int) (roundRadius * SIDE_OF_WINDOW),
                        (int) (roundRadius * SIDE_OF_WINDOW)
                );
                
                
                
                for (int i = 0; i < CHECKERBOARD_OFFSETS_X.length; i++) {
                    g.fillRect(
                            (int) ((rectangleX + CHECKERBOARD_OFFSETS_X[i] * side) * SIDE_OF_WINDOW),
                            (int) ((rectangleY + CHECKERBOARD_OFFSETS_Y[i] * side) * SIDE_OF_WINDOW),
                            (int) (quarterSide * SIDE_OF_WINDOW),
                            (int) (quarterSide * SIDE_OF_WINDOW)
                    );
                }
            }
            
            // text display
            g.setColor(fontColors[tile.getVal()]);
            g.setFont(font.deriveFont((float) tileFontSizeParser(tile.getSize(), font.getSize(), tile.getName()) / gridSize));
            g.drawString(
                    tile.getName().toString(),
                    (int) ((rectangleX + 0.5f * side) * SIDE_OF_WINDOW - 0.5f * MAIN_FRAME.getFontMetrics(g.getFont()).stringWidth(tile.getName())),
                    (int) ((rectangleY + 0.5f * side) * SIDE_OF_WINDOW) + (MAIN_FRAME.getFontMetrics(g.getFont()).getDescent() + MAIN_FRAME.getFontMetrics(g.getFont()).getHeight()) / 4f);
            
        }
        
        if (Tile.board.isOver) {
            g.setColor(new Color(1f, 1f, 0f, 0.3f));
            g.fillRoundRect((int) (0.05 * SIDE_OF_WINDOW),
                    (int) (0.05 * SIDE_OF_WINDOW),
                    (int) (0.9 * SIDE_OF_WINDOW),
                    (int) (0.9 * SIDE_OF_WINDOW),
                    (int) (ARC / gridSize * SIDE_OF_WINDOW),
                    (int) (ARC / gridSize * SIDE_OF_WINDOW)
            );
            g.setFont(g.getFont().deriveFont(0.1f * SIDE_OF_WINDOW));
            g.setColor(Color.WHITE);
            g.drawString("Game over", (int) (0.5 * SIDE_OF_WINDOW - 0.5 * MAIN_FRAME.getFontMetrics(g.getFont()).stringWidth("Game over")), (int) (0.5f * SIDE_OF_WINDOW + 0.5f * g.getFont().getSize()));
            
            String end = "Close in: " + timer / 1000.0;
            g.drawString(end, (int) (0.5 * SIDE_OF_WINDOW - 0.5 * MAIN_FRAME.getFontMetrics(g.getFont()).stringWidth(end)), (int) (0.7f * SIDE_OF_WINDOW + 0.5f * g.getFont().getSize()));
        }
    }
    
    private static double tileFontSizeParser(double tileSize, double fontSize, String name) {
        return tileSize * 4.1 * IOManager.SIDE_OF_WINDOW / 1.87 * fontSize / Math.pow(4.1 + name.length(), 1.14);
    }
}
