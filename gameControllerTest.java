package solitaire;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
 

class gameControllerTest {
 
    private gameController controller;
    private TestListener   listener;
    //simple test double that records which callbacks were fired
    static class TestListener implements gameListener {
        int boardChangedCount = 0;
        int gameOverCount     = 0;
        int invalidMoveCount  = 0;
        int lastPegsLeft      = -1;
 
        @Override public void onBoardChanged() { boardChangedCount++; }
        @Override public void onGameOver(int pegsLeft) {
            gameOverCount++;
            lastPegsLeft = pegsLeft;
        }
        @Override public void onInvalidMove() { invalidMoveCount++; }
    }
 
    @BeforeEach
    void setUp() {
        controller = new gameController(7);
        listener   = new TestListener();
        controller.setListener(listener);
    }
    //new game
    @Test
    void testNewGameResetsPegCount() {
        //make a move, then new game should reset
        controller.handleCellClick(3, 1);  //select
        controller.handleCellClick(3, 3);  //move
        assertEquals(31, controller.getBoard().getPegCount());
 
        controller.newGame();
        assertEquals(32, controller.getBoard().getPegCount(),
            "newGame() must reset peg count to 32.");
    }
 
    @Test
    void testNewGameClearsSelection() {
        controller.handleCellClick(3, 1);   
        assertTrue(controller.hasSelection());
        controller.newGame();
        assertFalse(controller.hasSelection(), "newGame() must clear any pending selection");
    }
 
    @Test
    void testNewGameFiresBoardChanged() {
        int before = listener.boardChangedCount;
        controller.newGame();
        assertTrue(listener.boardChangedCount > before,
            "newGame() must fire onBoardChanged().");
    }
    //selection
    @Test
    void testClickPegSelectsIt() {
        controller.handleCellClick(3, 1);  
        assertTrue(controller.hasSelection());
        assertEquals(3, controller.getSelectedRow());
        assertEquals(1, controller.getSelectedCol());
    }
 
    @Test
    void testClickEmptyCellDoesNotSelect() {
        controller.handleCellClick(3, 3);   
        assertFalse(controller.hasSelection(),
            "Clicking an empty cell when nothing is selected must not create a selection");
    }
 
    @Test
    void testClickSameCellTwiceDeselects() {
        controller.handleCellClick(3, 2);   //select peg at (3,2)
        assertTrue(controller.hasSelection(), "Peg at (3,2) must be selected");
        assertEquals(3, controller.getSelectedRow());
        assertEquals(2, controller.getSelectedCol());
 
        controller.handleCellClick(3, 2);   //click the same cell again → deselect
        assertFalse(controller.hasSelection(),
            "Clicking the already-selected peg a second time must deselect it");
        assertEquals(-1, controller.getSelectedRow(),
            "selectedRow must be reset to -1 after deselection");
    }
 
    @Test
    void testClickDifferentPegChangesSelection() {
        controller.handleCellClick(3, 1);   //select first peg
        controller.handleCellClick(1, 3);   //select a different peg
        assertTrue(controller.hasSelection());
        assertEquals(1, controller.getSelectedRow());
        assertEquals(3, controller.getSelectedCol());
    }
    //valid move
    @Test
    void testValidMoveMakesMoveAndClearsSelection() {
        controller.handleCellClick(3, 1);   //select
        controller.handleCellClick(3, 3);   //valid spot
        assertFalse(controller.hasSelection(), "Selection must be cleared after a successful move");
        assertEquals(31, controller.getBoard().getPegCount());
    }
 
    @Test
    void testValidMoveFiresBoardChanged() {
        int before = listener.boardChangedCount;
        controller.handleCellClick(3, 1);
        controller.handleCellClick(3, 3);
        assertTrue(listener.boardChangedCount > before);
    }
    //invalid move
    @Test
    void testInvalidMoveFiresInvalidMoveCallback() {
        //make one move so (3,1) is now EMPTY
        controller.handleCellClick(3, 1);
        controller.handleCellClick(3, 3);   
        controller.handleCellClick(3, 3);   //select peg now at (3,3)
        controller.handleCellClick(3, 1);   //(3,1) is EMPTY but (3,2) is also EMPTY;invalid
        assertTrue(listener.invalidMoveCount > 0,
            "Attempting a move with an empty jumped cell must fire onInvalidMove()");
    }
 
    @Test
    void testInvalidMoveClearsSelection() {
        controller.handleCellClick(3, 1);
        controller.handleCellClick(3, 3);
        controller.handleCellClick(3, 3);
        assertTrue(controller.hasSelection());
        controller.handleCellClick(3, 1);   //EMPTY cell, not a valid jump target
        assertFalse(controller.hasSelection(),
            "An invalid move attempt to an EMPTY non-jumpable cell must clear the selection");
    }
 
    @Test
    void testClickInvalidCellWithoutSelectionDoesNothing() {
        //(0,0) is INVALID on a 7x7 English board
        controller.handleCellClick(0, 0);
        assertFalse(controller.hasSelection());
        assertEquals(0, listener.invalidMoveCount);
    }
    //board size
    @Test
    void testSetBoardSizeAffectsNewGame() {
        controller.setBoardSize(5);
        controller.newGame();
        assertEquals(5, controller.getBoardSize());
        assertEquals(5, controller.getBoard().getSize());
    }
}