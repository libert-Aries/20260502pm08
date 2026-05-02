import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("拼图游戏");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            
            PuzzlePanel puzzlePanel = new PuzzlePanel();
            frame.add(puzzlePanel, BorderLayout.CENTER);
            
            JMenuBar menuBar = createMenuBar(puzzlePanel);
            frame.setJMenuBar(menuBar);
            
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
    
    private static JMenuBar createMenuBar(PuzzlePanel puzzlePanel) {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu gameMenu = new JMenu("游戏");
        
        JMenuItem loadImageItem = new JMenuItem("加载图片");
        loadImageItem.addActionListener(e -> puzzlePanel.loadImage());
        gameMenu.add(loadImageItem);
        
        gameMenu.addSeparator();
        
        JMenu difficultyMenu = new JMenu("难度选择");
        ButtonGroup difficultyGroup = new ButtonGroup();
        
        JRadioButtonMenuItem easyItem = new JRadioButtonMenuItem("简单 (3×3)");
        easyItem.addActionListener(e -> puzzlePanel.setDifficulty(3));
        difficultyGroup.add(easyItem);
        difficultyMenu.add(easyItem);
        
        JRadioButtonMenuItem mediumItem = new JRadioButtonMenuItem("中等 (4×4)");
        mediumItem.setSelected(true);
        mediumItem.addActionListener(e -> puzzlePanel.setDifficulty(4));
        difficultyGroup.add(mediumItem);
        difficultyMenu.add(mediumItem);
        
        JRadioButtonMenuItem hardItem = new JRadioButtonMenuItem("困难 (5×5)");
        hardItem.addActionListener(e -> puzzlePanel.setDifficulty(5));
        difficultyGroup.add(hardItem);
        difficultyMenu.add(hardItem);
        
        gameMenu.add(difficultyMenu);
        
        gameMenu.addSeparator();
        
        JMenuItem shuffleItem = new JMenuItem("重新打乱");
        shuffleItem.addActionListener(e -> puzzlePanel.shuffle());
        gameMenu.add(shuffleItem);
        
        JMenuItem resetItem = new JMenuItem("重置拼图");
        resetItem.addActionListener(e -> puzzlePanel.reset());
        gameMenu.add(resetItem);
        
        gameMenu.addSeparator();
        
        JMenuItem saveItem = new JMenuItem("保存进度");
        saveItem.addActionListener(e -> puzzlePanel.saveGame());
        gameMenu.add(saveItem);
        
        JMenuItem loadGameItem = new JMenuItem("加载进度");
        loadGameItem.addActionListener(e -> puzzlePanel.loadGame());
        gameMenu.add(loadGameItem);
        
        gameMenu.addSeparator();
        
        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.addActionListener(e -> System.exit(0));
        gameMenu.add(exitItem);
        
        menuBar.add(gameMenu);
        
        return menuBar;
    }
}
