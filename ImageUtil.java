import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageUtil {
    private static final int DEFAULT_PANEL_SIZE = 600;
    
    public static BufferedImage loadImage(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            throw new IOException("图片文件不存在: " + path);
        }
        return ImageIO.read(file);
    }
    
    public static BufferedImage scaleImage(BufferedImage original, int targetSize) {
        int type = original.getType() == 0 ? BufferedImage.TYPE_INT_ARGB : original.getType();
        
        BufferedImage scaled = new BufferedImage(targetSize, targetSize, type);
        Graphics2D g2d = scaled.createGraphics();
        
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.drawImage(original, 0, 0, targetSize, targetSize, null);
        g2d.dispose();
        
        return scaled;
    }
    
    public static BufferedImage[] splitImage(BufferedImage image, int gridSize) {
        int tileWidth = image.getWidth() / gridSize;
        int tileHeight = image.getHeight() / gridSize;
        
        BufferedImage[] tiles = new BufferedImage[gridSize * gridSize];
        
        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                int index = row * gridSize + col;
                tiles[index] = image.getSubimage(
                    col * tileWidth,
                    row * tileHeight,
                    tileWidth,
                    tileHeight
                );
            }
        }
        
        return tiles;
    }
    
    public static BufferedImage createTileWithBorder(BufferedImage tile, int borderSize, Color borderColor) {
        int width = tile.getWidth() + 2 * borderSize;
        int height = tile.getHeight() + 2 * borderSize;
        
        BufferedImage tileWithBorder = new BufferedImage(width, height, tile.getType());
        Graphics2D g2d = tileWithBorder.createGraphics();
        
        g2d.setColor(borderColor);
        g2d.fillRect(0, 0, width, height);
        
        g2d.drawImage(tile, borderSize, borderSize, null);
        g2d.dispose();
        
        return tileWithBorder;
    }
    
    public static BufferedImage createDefaultImage(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        Color[] colors = {
            new Color(255, 100, 100),
            new Color(100, 255, 100),
            new Color(100, 100, 255),
            new Color(255, 255, 100)
        };
        
        int cellSize = size / 2;
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                g2d.setColor(colors[i * 2 + j]);
                g2d.fillRect(j * cellSize, i * cellSize, cellSize, cellSize);
            }
        }
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 48));
        g2d.drawString("拼图游戏", 140, 280);
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        g2d.drawString("请加载图片开始游戏", 180, 350);
        
        g2d.dispose();
        return image;
    }
    
    public static BufferedImage createBlankTile(int width, int height) {
        BufferedImage blank = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = blank.createGraphics();
        
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.fillRect(0, 0, width, height);
        
        g2d.setColor(Color.DARK_GRAY);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(1, 1, width - 2, height - 2);
        
        g2d.dispose();
        return blank;
    }
    
    public static int getDefaultPanelSize() {
        return DEFAULT_PANEL_SIZE;
    }
}
