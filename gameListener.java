package solitaire;
 
public interface gameListener {
    //every board state change 
    void onBoardChanged();
    //when game ends
    void onGameOver(int pegsLeft);
    //invalid move
    void onInvalidMove();
}