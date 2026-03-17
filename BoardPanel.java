package solitaire;
 
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
 
public class BoardPanel extends JPanel implements MouseListener {
    //visual constants
    private static final int CELL_SIZE    = 60;
    private static final int PEG_RADIUS   = 22;
    private static final int MARGIN       = 20;
 
    private static final Color BG_COLOR       = new Color(245, 222, 179);   //wheat
    private static final Color INVALID_COLOR  = new Color(200, 190, 170);   //muted board
    private static final Color EMPTY_COLOR    = new Color(160, 110,  60);   //dark hole
    private static final Color PEG_COLOR      = new Color( 70,  50, 150);   //indigo peg
    private static final Color SELECT_COLOR   = new Color(255, 200,   0);   //gold highlight
    private static final Color VALID_HINT_CLR = new Color(100, 220, 100, 180); //green hint
 
    private final gameController controller;
 
    public BoardPanel(gameController controller) {
        this.controller = controller;
        setBackground(BG_COLOR);
        addMouseListener(this);
    }

    @Override
    public Dimension getPreferredSize() {
        int sz = controller.getBoardSize();
        int px = sz * CELL_SIZE + 2 * MARGIN;
        return new Dimension(px, px);
    }
 
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
 
        Board board = controller.getBoard();
        int size = board.getSize();
        int selR = controller.getSelectedRow();
        int selC = controller.getSelectedCol();
 
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                int cellState = board.getCell(r, c);
                int x = MARGIN + c * CELL_SIZE;
                int y = MARGIN + r * CELL_SIZE;
 
                if (cellState == Board.INVALID) {
                    continue;
                }
                //draw cell background
                g2.setColor(new Color(210, 170, 110));
                g2.fillRect(x + 2, y + 2, CELL_SIZE - 4, CELL_SIZE - 4);
 
                if (cellState == Board.EMPTY) {
                    //draw hole
                    g2.setColor(EMPTY_COLOR);
                    int holeSize = PEG_RADIUS - 6;
                    g2.fillOval(x + CELL_SIZE/2 - holeSize/2,
                                y + CELL_SIZE/2 - holeSize/2,
                                holeSize, holeSize);
                    //draw valid-move hint if a peg is selected and this is a valid target
                    if (controller.hasSelection() &&
                        board.isValidMove(selR, selC, r, c)) {
                        g2.setColor(VALID_HINT_CLR);
                        g2.fillOval(x + CELL_SIZE/2 - PEG_RADIUS/2,
                                    y + CELL_SIZE/2 - PEG_RADIUS/2,
                                    PEG_RADIUS, PEG_RADIUS);
                    }
                } else {
                    boolean isSelected = (r == selR && c == selC);
                    //check if this peg has any valid moves (grey out if not)
                    boolean canMove = false;
                    for (int[] d : new int[][]{{-2,0},{2,0},{0,-2},{0,2}}) {
                        if (board.isValidMove(r, c, r+d[0], c+d[1])) { canMove = true; break; }
                    }
                    Color pegColor = isSelected ? SELECT_COLOR
                                   : canMove    ? PEG_COLOR
                                   :              new Color(130, 120, 160);  //grey-purple(no moves)
                    g2.setColor(pegColor);
                    g2.fillOval(x + CELL_SIZE/2 - PEG_RADIUS,
                                y + CELL_SIZE/2 - PEG_RADIUS,
                                PEG_RADIUS * 2, PEG_RADIUS * 2);
 
                    //peg highlight
                    g2.setColor(new Color(255, 255, 255, 80));
                    g2.fillOval(x + CELL_SIZE/2 - PEG_RADIUS + 4,
                                y + CELL_SIZE/2 - PEG_RADIUS + 4,
                                PEG_RADIUS - 4, PEG_RADIUS - 4);
 
                    //peg border
                    g2.setColor(isSelected ? SELECT_COLOR.darker() : pegColor.darker());
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawOval(x + CELL_SIZE/2 - PEG_RADIUS,
                                y + CELL_SIZE/2 - PEG_RADIUS,
                                PEG_RADIUS * 2, PEG_RADIUS * 2);
                }
            }
        }
    }
 
    @Override
    public void mouseClicked(MouseEvent e) {
        int pixelX = e.getX() - MARGIN;
        int pixelY = e.getY() - MARGIN;
        //reject clicks in the margin area
        if (pixelX < 0 || pixelY < 0) return;
        int col = pixelX / CELL_SIZE;
        int row = pixelY / CELL_SIZE;
        int size = controller.getBoardSize();
        if (row < size && col < size) {
            controller.handleCellClick(row, col);
        }
    }
 
    @Override public void mousePressed(MouseEvent e)  {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e)  {}
    @Override public void mouseExited(MouseEvent e)   {}
}