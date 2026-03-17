package solitaire;

public class Board {
    //cell states
    public static final int INVALID =  2;  //off-board cell (corners of English cross)
    public static final int EMPTY   =  0;  //valid hole, no peg
    public static final int PEG     =  1;  //valid hole with a peg
 
    private final int size;          //board dimension (default 7)
    private final int[][] grid;      //size x size grid of cell states
    private int pegCount;           
 
    public Board(int size) {
        if (size < 3 || size % 2 == 0) {
            throw new IllegalArgumentException("Board size must be an odd number >= 3.");
        }
        this.size = size;
        this.grid = new int[size][size];
        initEnglish();
    }
 
    //English board size 7
    public Board() {
        this(7);
    }
    //set up English layout
    private void initEnglish() {
        int arm = size / 3;           
        int center = size / 2;
 
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (isValidEnglishCell(r, c, arm)) {
                    grid[r][c] = PEG;
                } else {
                    grid[r][c] = INVALID;
                }
            }
        }
        //center starts empty
        grid[center][center] = EMPTY;
        //count pegs
        pegCount = 0;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (grid[r][c] == PEG) pegCount++;
            }
        }
    }
    //returns true if cell (r, c) is a valid English board cell
    private boolean isValidEnglishCell(int r, int c, int arm) {
        boolean inColArm = (c >= arm && c < size - arm);
        boolean inRowArm = (r >= arm && r < size - arm);
        return inColArm || inRowArm;
    }
 
    public int getSize() { 
    	return size; 
    	}
    public int getPegCount() { 
    	return pegCount; 
    	}
    public int getCell(int r, int c) { 
    	return grid[r][c]; 
    	}
 
    public int[][] getGridCopy() {
        int[][] copy = new int[size][size];
        for (int r = 0; r < size; r++) {
            copy[r] = grid[r].clone();
        }
        return copy;
    }
 
    //move logic
    public boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol) {
        //bounds check
        if (!inBounds(fromRow, fromCol) || !inBounds(toRow, toCol)) 
        	return false;
        //source must have a peg, destination must be EMPTY 
        if (grid[fromRow][fromCol] != PEG)    
        	return false;
        if (grid[toRow][toCol] != EMPTY)  
        	return false;  
        //mid cell must also be in-bounds and be a PEG 
        int dr = toRow - fromRow;
        int dc = toCol - fromCol;
        //must be exactly 2 steps in one orthogonal direction only
        boolean orthogonal2 = (Math.abs(dr) == 2 && dc == 0)
                           || (Math.abs(dc) == 2 && dr == 0);
        if (!orthogonal2) 
        	return false;
        int midRow = fromRow + dr / 2;
        int midCol = fromCol + dc / 2;
        return grid[midRow][midCol] == PEG;
    }
 
    public void makeMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!isValidMove(fromRow, fromCol, toRow, toCol)) {
            throw new IllegalArgumentException(
                String.format("Invalid move: (%d,%d) -> (%d,%d)", fromRow, fromCol, toRow, toCol));
        }
        int midRow = (fromRow + toRow) / 2;
        int midCol = (fromCol + toCol) / 2;
 
        grid[fromRow][fromCol] = EMPTY;
        grid[midRow][midCol]   = EMPTY;
        grid[toRow][toCol]     = PEG;
 
        pegCount--;
    }
 
    //returns true when no valid move exists anywhere on the board.
    public boolean isGameOver() {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (grid[r][c] == PEG && hasAnyValidMove(r, c)) {
                    return false;
                }
            }
        }
        return true;
    }
 
    //returns true if the peg at (r, c) has at least one valid move
    private boolean hasAnyValidMove(int r, int c) {
        int[][] directions = {{-2,0},{2,0},{0,-2},{0,2}};
        for (int[] d : directions) {
            if (isValidMove(r, c, r + d[0], c + d[1])) return true;
        }
        return false;
    }
 
    private boolean inBounds(int r, int c) {
        return r >= 0 && r < size && c >= 0 && c < size;
    }
 
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                switch (grid[r][c]) {
                    case PEG:     sb.append(" O"); break;
                    case EMPTY:   sb.append(" ."); break;
                    default:      sb.append("  "); break;  //INVALID
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}