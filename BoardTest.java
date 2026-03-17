package solitaire;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
 

class BoardTest {
 
    private Board board;
 
    @BeforeEach
    void setUp() {
        board = new Board(7);
    }
    //board starts with all valid cells except the centre
    @Test
    void testInitialBoardCentreIsEmpty() {
        assertEquals(Board.EMPTY, board.getCell(3, 3),
            "Centre cell (3,3) must be empty at the start of the game");
    }
    //total peg count on a size-7 board
    @Test
    void testInitialPegCount() {
        assertEquals(32, board.getPegCount(),
            "A standard English 7x7 board starts with 32 pegs");
    }

    @Test
    void testCornerCellsAreInvalid() {
        assertEquals(Board.INVALID, board.getCell(0, 0), "Top-left corner must be INVALID");
        assertEquals(Board.INVALID, board.getCell(0, 6), "Top-right corner must be INVALID");
        assertEquals(Board.INVALID, board.getCell(6, 0), "Bottom-left corner must be INVALID");
        assertEquals(Board.INVALID, board.getCell(6, 6), "Bottom-right corner must be INVALID");
    }
    @Test
    void testCellConstantsAreDistinct() {
        assertNotEquals(Board.INVALID, Board.EMPTY, "INVALID must not equal EMPTY");
        assertNotEquals(Board.INVALID, Board.PEG,   "INVALID must not equal PEG");
        assertNotEquals(Board.EMPTY,   Board.PEG,   "EMPTY must not equal PEG");
    }
 
    @Test
    void testDefaultBoardSizeIsSeven() {
        Board defaultBoard = new Board();
        assertEquals(7, defaultBoard.getSize(),
            "Default constructor must produce a 7x7 board.");
    }
 
    @Test
    void testNewBoardResetsState() {
        board.makeMove(3, 1, 3, 3);
        assertEquals(31, board.getPegCount(), "Board should have 31 pegs after one move");
        Board freshBoard = new Board(7);
        assertEquals(Board.EMPTY, freshBoard.getCell(3, 3),
            "A fresh board must have an empty centre regardless of other Board instances");
        assertEquals(32, freshBoard.getPegCount(),
            "A fresh board must start with 32 pegs");
    }
    //7x7 English board
    @Test
    void testValidCellCount() {
        int validCount = 0;
        for (int r = 0; r < 7; r++)
            for (int c = 0; c < 7; c++)
                if (board.getCell(r, c) != Board.INVALID) validCount++;
        assertEquals(33, validCount,
            "A 7x7 English board has 33 valid cells (32 pegs + 1 empty centre)");
    }
 
    @Test
    void testSize5BoardInitialisation() {
        Board b5 = new Board(5);
        // arm = 5/3 = 1, valid zone: c in [1,3] OR r in [1,3] → 21 valid cells, 20 pegs
        assertEquals(20, b5.getPegCount(), "A 5x5 English board (arm=1) starts with 20 pegs");
        assertEquals(Board.EMPTY,   b5.getCell(2, 2), "Centre of 5x5 board must be empty");
        assertEquals(Board.INVALID, b5.getCell(0, 0), "Corner of 5x5 board must be INVALID");
    }
 
    //valid moves
    @Test
    void testValidMoveRight() {
        assertTrue(board.isValidMove(3, 1, 3, 3),
            "Jumping right over an adjacent peg into the empty centre must be valid");
    }
 
    @Test
    void testValidMoveLeft() {
        assertTrue(board.isValidMove(3, 5, 3, 3),
            "Jumping left over an adjacent peg into the empty centre must be valid");
    }
 
    @Test
    void testValidMoveUp() {
        assertTrue(board.isValidMove(5, 3, 3, 3),
            "Jumping up over an adjacent peg into the empty centre must be valid");
    }
 
    @Test
    void testValidMoveDown() {
        assertTrue(board.isValidMove(1, 3, 3, 3),
            "Jumping down over an adjacent peg into the empty centre must be valid");
    }
 
    @Test
    void testAllFourDirectionsValidFromCentre() {
        assertTrue(board.isValidMove(3, 1, 3, 3), "Right into centre must be valid");
        assertTrue(board.isValidMove(3, 5, 3, 3), "Left into centre must be valid");
        assertTrue(board.isValidMove(1, 3, 3, 3), "Down into centre must be valid");
        assertTrue(board.isValidMove(5, 3, 3, 3), "Up into centre must be valid");
    }
 
    //invalid moves
    @Test
    void testDiagonalMoveIsInvalid() {
        assertFalse(board.isValidMove(2, 2, 4, 4), "Diagonal jumps must not be allowed.");
        assertFalse(board.isValidMove(2, 4, 4, 2), "Diagonal jumps must not be allowed.");
    }
 
    @Test
    void testOneCellMoveIsInvalid() {
        assertFalse(board.isValidMove(3, 2, 3, 3),
            "Moving one cell without jumping must be invalid");
    }
 
    @Test
    void testThreeCellMoveIsInvalid() {
        assertFalse(board.isValidMove(3, 0, 3, 3),
            "Moving three cells must be invalid");
    }
 
    @Test
    void testMoveToOccupiedCellIsInvalid() {
        assertFalse(board.isValidMove(3, 0, 3, 2),
            "Moving to a cell that already contains a peg must be invalid");
    }
 
    @Test
    void testMoveFromEmptyCellIsInvalid() {
        assertFalse(board.isValidMove(3, 3, 3, 1),
            "Attempting to move from an empty cell must be invalid");
    }
 
    @Test
    void testMoveFromInvalidCellIsInvalid() {
        assertFalse(board.isValidMove(0, 0, 0, 2),
            "Attempting to move from an INVALID cell must be invalid");
    }
 
    @Test
    void testMoveToInvalidCellIsInvalid() {
        assertFalse(board.isValidMove(2, 0, 0, 0),
            "Moving to an INVALID off-board cell must be rejected");
    }
 
    @Test
    void testMoveOverEmptyCellIsInvalid() {
        board.makeMove(3, 1, 3, 3);   // clears (3,2)
        assertFalse(board.isValidMove(3, 0, 3, 2),
            "Jumping over an empty cell must be invalid");
    } 
    //peg count decreases by exactly 1
    @Test
    void testMakeMoveDecreasesPegCount() {
        int before = board.getPegCount();
        board.makeMove(3, 1, 3, 3);
        assertEquals(before - 1, board.getPegCount(),
            "Each move removes one peg, so peg count must decrease by 1");
    }

    @Test
    void testMakeMoveUpdatesGrid() {
        board.makeMove(3, 1, 3, 3);
        assertEquals(Board.EMPTY, board.getCell(3, 1), "Source must be empty after move");
        assertEquals(Board.EMPTY, board.getCell(3, 2), "Jumped cell must be empty after move");
        assertEquals(Board.PEG,   board.getCell(3, 3), "Destination must have a peg after move");
    }
    //multiple moves 
    @Test
    void testMultipleMovesDecreasePegCount() {
        board.makeMove(3, 1, 3, 3);  // 32 -> 31
        board.makeMove(3, 4, 3, 2);  // 31 -> 30
        assertEquals(30, board.getPegCount(), "Two moves must reduce peg count by 2");
    }
 
    @Test
    void testMakeMoveThrowsOnInvalidMove() {
        assertThrows(IllegalArgumentException.class,
            () -> board.makeMove(0, 0, 0, 2),
            "makeMove must throw for an invalid move");
    }
 
    @Test
    void testMakeMoveThrowsWhenJumpingOverEmpty() {
        board.makeMove(3, 1, 3, 3);
        assertThrows(IllegalArgumentException.class,
            () -> board.makeMove(3, 0, 3, 2),
            "makeMove must throw when the jumped cell is empty");
    }
    //detect end game
    @Test
    void testFreshBoardIsNotGameOver() {
        assertFalse(board.isGameOver(),
            "A fresh board has many valid moves and must not be game over");
    }
 
    @Test
    void testSize3BoardIsImmediatelyGameOver() {
        Board b = new Board(3);
        assertTrue(b.isGameOver(),
            "A 3x3 English board has no legal moves from its initial state");
    }
 
    @Test
    void testBoardNotGameOverAfterOneMove() {
        board.makeMove(3, 1, 3, 3);
        assertFalse(board.isGameOver(),
            "Board with 31 pegs still has many valid moves");
    }
    //Invalid board size 
    @Test
    void testEvenSizeThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Board(6),
            "An even board size must throw IllegalArgumentException");
    }
 
    @Test
    void testTooSmallSizeThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Board(1),
            "A board size smaller than 3 must throw IllegalArgumentException");
    }
}