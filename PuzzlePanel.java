import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class PuzzlePanel extends JPanel {
    private PuzzleGame game;
    private BufferedImage defaultImage;
    private int panelSize;
    private int tileSize;
    private Timer timer;
    private JLabel statusLabel;
    private JLabel timeLabel;
    private JLabel moveLabel;
    private JLabel progressLabel;
    
    public PuzzlePanel() {
        this.game = new PuzzleGame();
        this.panelSize = ImageUtil.getDefaultPanelSize();
        this.defaultImage = ImageUtil.createDefaultImage(panelSize);
        
        setPreferredSize(new Dimension(panelSize, panelSize + 60));
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        createStatusPanel();
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
        
        timer = new Timer(1000, e -> updateStatus());
        timer.start();
    }
    
    private void createStatusPanel() {
        JPanel statusPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        statusPanel.setBackground(new Color(240, 240, 240));
        
        statusLabel = new JLabel("请加载图片开始游戏", SwingConstants.CENTER);
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        
        timeLabel = new JLabel("时间: 00:00", SwingConstants.CENTER);
        timeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        moveLabel = new JLabel("步数: 0", SwingConstants.CENTER);
        moveLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        progressLabel = new JLabel("进度: 0/0", SwingConstants.CENTER);
        progressLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        statusPanel.add(statusLabel);
        statusPanel.add(timeLabel);
        statusPanel.add(moveLabel);
        statusPanel.add(progressLabel);
        
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    private void updateStatus() {
        if (game.isGameStarted() && !game.isGameFinished()) {
            timeLabel.setText("时间: " + game.getFormattedTime());
            moveLabel.setText("步数: " + game.getMoveCount());
            
            int progress = game.getProgress();
            int total = game.getTotalTiles();
            progressLabel.setText("进度: " + progress + "/" + total);
        }
        repaint();
    }
    
    private void handleMouseClick(int x, int y) {
        if (!game.isGameStarted() || game.isGameFinished() || game.getTiles() == null) {
            return;
        }
        
        int gridSize = game.getGridSize();
        tileSize = panelSize / gridSize;
        
        int col = x / tileSize;
        int row = y / tileSize;
        
        if (row >= gridSize || col >= gridSize) {
            return;
        }
        
        int clickedIndex = row * gridSize + col;
        
        if (game.moveTile(clickedIndex)) {
            moveLabel.setText("步数: " + game.getMoveCount());
            
            int progress = game.getProgress();
            int total = game.getTotalTiles();
            progressLabel.setText("进度: " + progress + "/" + total);
            
            if (game.isGameFinished()) {
                timer.stop();
                statusLabel.setText("恭喜完成！");
                showVictoryDialog();
            }
            
            repaint();
        }
    }
    
    private void showVictoryDialog() {
        String message = String.format(
            "恭喜你完成拼图！\n\n用时: %s\n步数: %d",
            game.getFormattedTime(),
            game.getMoveCount()
        );
        
        JOptionPane.showMessageDialog(
            this,
            message,
            "拼图完成！",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        g2d.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );
        
        if (!game.isGameStarted() || game.getTiles() == null) {
            g2d.drawImage(defaultImage, 0, 0, this);
            return;
        }
        
        int[] puzzleState = game.getPuzzleState();
        BufferedImage[] tiles = game.getTiles();
        int gridSize = game.getGridSize();
        tileSize = panelSize / gridSize;
        
        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                int index = row * gridSize + col;
                int tileValue = puzzleState[index];
                
                int x = col * tileSize;
                int y = row * tileSize;
                
                if (tileValue == -1) {
                    g2d.setColor(Color.LIGHT_GRAY);
                    g2d.fillRect(x, y, tileSize, tileSize);
                    
                    g2d.setColor(Color.GRAY);
                    g2d.setStroke(new BasicStroke(2));
                    g2d.drawRect(x + 1, y + 1, tileSize - 2, tileSize - 2);
                } else {
                    g2d.drawImage(tiles[tileValue], x, y, tileSize, tileSize, this);
                    
                    g2d.setColor(Color.WHITE);
                    g2d.setStroke(new BasicStroke(1));
                    g2d.drawRect(x, y, tileSize, tileSize);
                    
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("Arial", Font.BOLD, 14));
                    String numStr = String.valueOf(tileValue + 1);
                    FontMetrics fm = g2d.getFontMetrics();
                    int textX = x + tileSize - fm.stringWidth(numStr) - 8;
                    int textY = y + fm.getHeight() + 5;
                    
                    g2d.setColor(new Color(0, 0, 0, 100));
                    g2d.fillRect(textX - 4, textY - fm.getHeight() + 2, 
                                fm.stringWidth(numStr) + 8, fm.getHeight());
                    g2d.setColor(Color.WHITE);
                    g2d.drawString(numStr, textX, textY);
                }
            }
        }
    }
    
    public void loadImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择图片");
        fileChooser.setFileFilter(new FileNameExtensionFilter(
            "图片文件 (*.jpg, *.jpeg, *.png)", "jpg", "jpeg", "png"
        ));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                BufferedImage image = ImageUtil.loadImage(selectedFile.getAbsolutePath());
                game.loadImage(image, selectedFile.getAbsolutePath());
                
                statusLabel.setText("游戏进行中...");
                if (!timer.isRunning()) {
                    timer.start();
                }
                
                updateStatus();
                repaint();
                
                JOptionPane.showMessageDialog(this, 
                    "图片加载成功！\n难度: " + game.getGridSize() + "×" + game.getGridSize(),
                    "加载成功", JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, 
                    "图片加载失败: " + e.getMessage(),
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public void setDifficulty(int size) {
        if (game.getOriginalImage() == null) {
            JOptionPane.showMessageDialog(this, 
                "请先加载图片！",
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this,
            "切换难度将重置当前游戏，是否继续？",
            "确认切换难度",
            JOptionPane.YES_NO_OPTION);
            
        if (result == JOptionPane.YES_OPTION) {
            game.setDifficulty(size);
            statusLabel.setText("游戏进行中...");
            if (!timer.isRunning()) {
                timer.start();
            }
            updateStatus();
            repaint();
        }
    }
    
    public void shuffle() {
        if (!game.isGameStarted() || game.getTiles() == null) {
            JOptionPane.showMessageDialog(this, 
                "请先加载图片并开始游戏！",
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this,
            "重新打乱将重置当前进度，是否继续？",
            "确认重新打乱",
            JOptionPane.YES_NO_OPTION);
            
        if (result == JOptionPane.YES_OPTION) {
            game.shuffle();
            statusLabel.setText("游戏进行中...");
            if (!timer.isRunning()) {
                timer.start();
            }
            updateStatus();
            repaint();
        }
    }
    
    public void reset() {
        if (!game.isGameStarted() || game.getTiles() == null) {
            JOptionPane.showMessageDialog(this, 
                "请先加载图片并开始游戏！",
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this,
            "重置拼图将恢复到初始状态（无打乱），是否继续？",
            "确认重置",
            JOptionPane.YES_NO_OPTION);
            
        if (result == JOptionPane.YES_OPTION) {
            game.reset();
            statusLabel.setText("已重置（无打乱）");
            if (!timer.isRunning()) {
                timer.start();
            }
            updateStatus();
            repaint();
        }
    }
    
    public void saveGame() {
        if (!game.isGameStarted() || game.getPuzzleState() == null) {
            JOptionPane.showMessageDialog(this, 
                "没有可保存的游戏进度！",
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (game.saveGame()) {
            JOptionPane.showMessageDialog(this, 
                "游戏进度已保存！",
                "保存成功", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, 
                "保存失败！",
                "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void loadGame() {
        GameRecord record = game.loadGameRecord();
        if (record == null) {
            JOptionPane.showMessageDialog(this, 
                "没有找到保存的游戏进度！",
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (record.getImagePath() == null || record.getImagePath().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "保存的游戏记录中没有图片路径！",
                "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        File imageFile = new File(record.getImagePath());
        if (!imageFile.exists()) {
            JOptionPane.showMessageDialog(this, 
                "原始图片不存在: " + record.getImagePath() + "\n请手动选择图片文件。",
                "图片不存在", JOptionPane.WARNING_MESSAGE);
            
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("选择原始图片");
            fileChooser.setFileFilter(new FileNameExtensionFilter(
                "图片文件 (*.jpg, *.jpeg, *.png)", "jpg", "jpeg", "png"
            ));
            
            int result = fileChooser.showOpenDialog(this);
            if (result != JFileChooser.APPROVE_OPTION) {
                return;
            }
            imageFile = fileChooser.getSelectedFile();
        }
        
        try {
            BufferedImage image = ImageUtil.loadImage(imageFile.getAbsolutePath());
            game.loadFromRecord(record, image);
            
            statusLabel.setText("游戏进行中...");
            if (!timer.isRunning()) {
                timer.start();
            }
            
            updateStatus();
            repaint();
            
            JOptionPane.showMessageDialog(this, 
                "游戏进度已加载！\n难度: " + record.getDifficulty() + "×" + record.getDifficulty() +
                "\n已用时: " + GameUtil.formatTime(record.getElapsedTime()) +
                "\n步数: " + record.getMoveCount(),
                "加载成功", JOptionPane.INFORMATION_MESSAGE);
                
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "图片加载失败: " + e.getMessage(),
                "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}
