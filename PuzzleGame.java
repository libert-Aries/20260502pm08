import java.awt.image.BufferedImage;
import java.io.*;

public class PuzzleGame {
    private int gridSize;
    private int[] puzzleState;
    private BufferedImage[] tiles;
    private BufferedImage originalImage;
    private String imagePath;
    private long startTime;
    private long elapsedTime;
    private int moveCount;
    private boolean gameStarted;
    private boolean gameFinished;
    
    private static final String SAVE_FILE = "game_save.dat";
    
    public PuzzleGame() {
        this.gridSize = 4;
        this.gameStarted = false;
        this.gameFinished = false;
        this.moveCount = 0;
        this.elapsedTime = 0;
    }
    
    public void loadImage(BufferedImage image, String path) {
        this.originalImage = image;
        this.imagePath = path;
        
        int panelSize = ImageUtil.getDefaultPanelSize();
        BufferedImage scaledImage = ImageUtil.scaleImage(image, panelSize);
        this.tiles = ImageUtil.splitImage(scaledImage, gridSize);
        
        initPuzzle();
    }
    
    private void initPuzzle() {
        this.puzzleState = GameUtil.generateSolvablePuzzle(gridSize);
        this.startTime = System.currentTimeMillis();
        this.elapsedTime = 0;
        this.moveCount = 0;
        this.gameStarted = true;
        this.gameFinished = false;
    }
    
    public void shuffle() {
        if (!gameStarted || tiles == null) {
            return;
        }
        initPuzzle();
    }
    
    public void reset() {
        if (!gameStarted || tiles == null) {
            return;
        }
        
        puzzleState = new int[gridSize * gridSize];
        for (int i = 0; i < puzzleState.length - 1; i++) {
            puzzleState[i] = i;
        }
        puzzleState[puzzleState.length - 1] = -1;
        
        this.startTime = System.currentTimeMillis();
        this.elapsedTime = 0;
        this.moveCount = 0;
        this.gameStarted = true;
        this.gameFinished = false;
    }
    
    public boolean moveTile(int clickedIndex) {
        if (!gameStarted || gameFinished || puzzleState == null) {
            return false;
        }
        
        int blankIndex = GameUtil.findBlankIndex(puzzleState);
        if (blankIndex == -1) {
            return false;
        }
        
        if (GameUtil.canMove(clickedIndex, blankIndex, gridSize)) {
            GameUtil.swap(puzzleState, clickedIndex, blankIndex);
            moveCount++;
            
            if (GameUtil.isSolved(puzzleState, gridSize)) {
                gameFinished = true;
                elapsedTime = System.currentTimeMillis() - startTime;
            }
            
            return true;
        }
        
        return false;
    }
    
    public boolean saveGame() {
        if (!gameStarted || puzzleState == null) {
            return false;
        }
        
        if (!gameFinished) {
            elapsedTime = System.currentTimeMillis() - startTime;
        }
        
        GameRecord record = new GameRecord(
            gridSize,
            puzzleState.clone(),
            elapsedTime,
            moveCount,
            imagePath
        );
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(record);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public GameRecord loadGameRecord() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) {
            return null;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (GameRecord) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public void loadFromRecord(GameRecord record, BufferedImage image) {
        this.gridSize = record.getDifficulty();
        this.puzzleState = record.getPuzzleState().clone();
        this.elapsedTime = record.getElapsedTime();
        this.moveCount = record.getMoveCount();
        this.imagePath = record.getImagePath();
        this.originalImage = image;
        
        int panelSize = ImageUtil.getDefaultPanelSize();
        BufferedImage scaledImage = ImageUtil.scaleImage(image, panelSize);
        this.tiles = ImageUtil.splitImage(scaledImage, gridSize);
        
        this.startTime = System.currentTimeMillis() - elapsedTime;
        this.gameStarted = true;
        this.gameFinished = GameUtil.isSolved(puzzleState, gridSize);
    }
    
    public void setDifficulty(int size) {
        if (size < 3 || size > 5) {
            return;
        }
        this.gridSize = size;
        
        if (originalImage != null) {
            int panelSize = ImageUtil.getDefaultPanelSize();
            BufferedImage scaledImage = ImageUtil.scaleImage(originalImage, panelSize);
            this.tiles = ImageUtil.splitImage(scaledImage, gridSize);
            initPuzzle();
        }
    }
    
    public int getProgress() {
        if (puzzleState == null) {
            return 0;
        }
        return GameUtil.calculateProgress(puzzleState);
    }
    
    public int getTotalTiles() {
        return gridSize * gridSize - 1;
    }
    
    public long getElapsedTime() {
        if (gameFinished) {
            return elapsedTime;
        }
        if (gameStarted) {
            return System.currentTimeMillis() - startTime;
        }
        return elapsedTime;
    }
    
    public int getGridSize() {
        return gridSize;
    }
    
    public int[] getPuzzleState() {
        return puzzleState;
    }
    
    public BufferedImage[] getTiles() {
        return tiles;
    }
    
    public BufferedImage getOriginalImage() {
        return originalImage;
    }
    
    public String getImagePath() {
        return imagePath;
    }
    
    public int getMoveCount() {
        return moveCount;
    }
    
    public boolean isGameStarted() {
        return gameStarted;
    }
    
    public boolean isGameFinished() {
        return gameFinished;
    }
    
    public String getFormattedTime() {
        return GameUtil.formatTime(getElapsedTime());
    }
}
