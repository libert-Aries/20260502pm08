import java.io.Serializable;

public class GameRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int difficulty;
    private int[] puzzleState;
    private long elapsedTime;
    private int moveCount;
    private String imagePath;
    
    public GameRecord() {
    }
    
    public GameRecord(int difficulty, int[] puzzleState, long elapsedTime, int moveCount, String imagePath) {
        this.difficulty = difficulty;
        this.puzzleState = puzzleState;
        this.elapsedTime = elapsedTime;
        this.moveCount = moveCount;
        this.imagePath = imagePath;
    }
    
    public int getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }
    
    public int[] getPuzzleState() {
        return puzzleState;
    }
    
    public void setPuzzleState(int[] puzzleState) {
        this.puzzleState = puzzleState;
    }
    
    public long getElapsedTime() {
        return elapsedTime;
    }
    
    public void setElapsedTime(long elapsedTime) {
        this.elapsedTime = elapsedTime;
    }
    
    public int getMoveCount() {
        return moveCount;
    }
    
    public void setMoveCount(int moveCount) {
        this.moveCount = moveCount;
    }
    
    public String getImagePath() {
        return imagePath;
    }
    
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
