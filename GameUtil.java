import java.util.Random;

public class GameUtil {
    private static final Random random = new Random();
    
    public static boolean isSolved(int[] puzzle, int size) {
        for (int i = 0; i < puzzle.length - 1; i++) {
            if (puzzle[i] != i) {
                return false;
            }
        }
        return puzzle[puzzle.length - 1] == -1;
    }
    
    public static int[] generateSolvablePuzzle(int size) {
        int[] puzzle = new int[size * size];
        for (int i = 0; i < puzzle.length - 1; i++) {
            puzzle[i] = i;
        }
        puzzle[puzzle.length - 1] = -1;
        
        shuffle(puzzle, size);
        
        while (!isSolvable(puzzle, size)) {
            shuffle(puzzle, size);
        }
        
        return puzzle;
    }
    
    public static void shuffle(int[] puzzle, int size) {
        for (int i = puzzle.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int temp = puzzle[i];
            puzzle[i] = puzzle[j];
            puzzle[j] = temp;
        }
    }
    
    public static boolean isSolvable(int[] puzzle, int size) {
        int inversions = countInversions(puzzle);
        int blankRow = findBlankRowFromBottom(puzzle, size);
        
        if (size % 2 == 1) {
            return inversions % 2 == 0;
        } else {
            return (inversions + blankRow) % 2 == 1;
        }
    }
    
    public static int countInversions(int[] puzzle) {
        int inversions = 0;
        for (int i = 0; i < puzzle.length - 1; i++) {
            for (int j = i + 1; j < puzzle.length; j++) {
                if (puzzle[i] != -1 && puzzle[j] != -1 && puzzle[i] > puzzle[j]) {
                    inversions++;
                }
            }
        }
        return inversions;
    }
    
    public static int findBlankRowFromBottom(int[] puzzle, int size) {
        int blankIndex = -1;
        for (int i = 0; i < puzzle.length; i++) {
            if (puzzle[i] == -1) {
                blankIndex = i;
                break;
            }
        }
        int row = blankIndex / size;
        return size - row;
    }
    
    public static boolean canMove(int clickedIndex, int blankIndex, int size) {
        int clickedRow = clickedIndex / size;
        int clickedCol = clickedIndex % size;
        int blankRow = blankIndex / size;
        int blankCol = blankIndex % size;
        
        if (Math.abs(clickedRow - blankRow) + Math.abs(clickedCol - blankCol) == 1) {
            return true;
        }
        return false;
    }
    
    public static void swap(int[] puzzle, int index1, int index2) {
        int temp = puzzle[index1];
        puzzle[index1] = puzzle[index2];
        puzzle[index2] = temp;
    }
    
    public static int findBlankIndex(int[] puzzle) {
        for (int i = 0; i < puzzle.length; i++) {
            if (puzzle[i] == -1) {
                return i;
            }
        }
        return -1;
    }
    
    public static int calculateProgress(int[] puzzle) {
        int correct = 0;
        for (int i = 0; i < puzzle.length - 1; i++) {
            if (puzzle[i] == i) {
                correct++;
            }
        }
        return correct;
    }
    
    public static String formatTime(long milliseconds) {
        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        long hours = minutes / 60;
        minutes = minutes % 60;
        
        if (hours > 0) {
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format("%02d:%02d", minutes, seconds);
        }
    }
}
