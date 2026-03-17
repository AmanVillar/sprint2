package solitaire;
 
public class gameController {
 
    private Board board;
    private int boardSize;
 
    private int selectedRow = -1;
    private int selectedCol = -1;
 
    private gameListener listener;
    //default 7×7 English board 
    public gameController() {
        this(7);
    }
    //board of the specified size
    public gameController(int size) {
        this.boardSize = size;
        this.board = new Board(size);
    }
 
    public void setListener(gameListener listener) {
        this.listener = listener;
    }
 
    private void notifyBoardChanged() {
        if (listener != null) listener.onBoardChanged();
    }
 
    private void notifyGameOver() {
        if (listener != null) listener.onGameOver(board.getPegCount());
    }
 
    private void notifyInvalidMove() {
        if (listener != null) listener.onInvalidMove();
    }

    public void newGame() {
        board = new Board(boardSize);
        clearSelection();
        notifyBoardChanged();
    }
    //first click selects. double clicks deselects peg
    public void handleCellClick(int row, int col) {
        if (!hasSelection()) {
            if (board.getCell(row, col) == Board.PEG) {
                selectedRow = row;
                selectedCol = col;
                notifyBoardChanged();
            }
            return;  
        }
        
        if (row == selectedRow && col == selectedCol) {
            clearSelection();
            notifyBoardChanged();
            return;
        }
        //attempt the move
        if (board.isValidMove(selectedRow, selectedCol, row, col)) {
            board.makeMove(selectedRow, selectedCol, row, col);
            clearSelection();
            notifyBoardChanged();
            if (board.isGameOver()) {
                notifyGameOver();
            }
        } else {
            //not a valid move
            if (board.getCell(row, col) == Board.PEG) {
                selectedRow = row;
                selectedCol = col;
                notifyBoardChanged();
            } else {
                clearSelection();
                notifyInvalidMove();
                notifyBoardChanged();
            }
        }
    }

    public Board  getBoard()       { return board; }
    public int    getBoardSize()   { return boardSize; }
    public boolean hasSelection()  { return selectedRow >= 0; }
    public int    getSelectedRow() { return selectedRow; }
    public int    getSelectedCol() { return selectedCol; }
 
    public void setBoardSize(int size) {
        this.boardSize = size;
    }
 
    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
    }
}