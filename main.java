package solitaire;
 
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class main extends JFrame implements gameListener {
 
    private final gameController controller;
    private final BoardPanel boardPanel;
 
    private JLabel statusLabel;
    private JLabel pegCountLabel;
    private JSpinner sizeSpinner;
    private JComboBox<String> boardTypeCombo;
 
    public main() {
        controller = new gameController(7);
        controller.setListener(this);
 
        boardPanel = new BoardPanel(controller);
 
        setTitle("Peg Solitaire");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
 
        buildUI();
        pack();
        setLocationRelativeTo(null);
    }
    //ui design
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.setBackground(new Color(60, 45, 30));
 
        root.add(buildTopPanel(),    BorderLayout.NORTH);
        root.add(boardPanel,         BorderLayout.CENTER);
        root.add(buildBottomPanel(), BorderLayout.SOUTH);
 
        add(root);
    }
 
    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        panel.setOpaque(false);
        //board size spinner (fixed 7)
        panel.add(styledLabel("Board size:"));
        SpinnerNumberModel sizeModel = new SpinnerNumberModel(7, 3, 15, 2);
        sizeSpinner = new JSpinner(sizeModel);
        sizeSpinner.setPreferredSize(new Dimension(55, 26));
        panel.add(sizeSpinner);
        //board type combo (English only active)
        panel.add(styledLabel("Board type:"));
        boardTypeCombo = new JComboBox<>(new String[]{"English", "Hexagon", "Diamond"});
        boardTypeCombo.setSelectedIndex(0);
        panel.add(boardTypeCombo);
        //new Game 
        JButton newGameBtn = new JButton("New Game");
        newGameBtn.setFont(new Font("Arial", Font.BOLD, 13));
        newGameBtn.addActionListener(e -> startNewGame());
        panel.add(newGameBtn);
 
        return panel;
    }
 
    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 4));
        panel.setOpaque(false);
 
        statusLabel   = new JLabel("Click a peg to select, then click destination.");
        pegCountLabel = new JLabel("Pegs remaining: " + controller.getBoard().getPegCount());
 
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        pegCountLabel.setForeground(new Color(255, 220, 100));
        pegCountLabel.setFont(new Font("Arial", Font.BOLD, 13));
 
        panel.add(statusLabel,   BorderLayout.CENTER);
        panel.add(pegCountLabel, BorderLayout.EAST);
        return panel;
    }
 
    private JLabel styledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        return lbl;
    }

    private void startNewGame() {
        int size = (Integer) sizeSpinner.getValue();
        String type = (String) boardTypeCombo.getSelectedItem();
        if (!"English".equals(type)) {
            JOptionPane.showMessageDialog(this,
                "Only the English board is available",
                "Not yet implemented", JOptionPane.INFORMATION_MESSAGE);
            boardTypeCombo.setSelectedIndex(0);
            return;
        }
        controller.setBoardSize(size);
        controller.newGame();
        statusLabel.setText("New game started. Click a peg to select.");
        boardPanel.revalidate();
        pack();
        setLocationRelativeTo(null);
    }
 
    @Override
    public void onBoardChanged() {
        pegCountLabel.setText("Pegs remaining: " + controller.getBoard().getPegCount());
        if (controller.hasSelection()) {
            int r = controller.getSelectedRow();
            int c = controller.getSelectedCol();
            Board b = controller.getBoard();
            boolean hasMoves = false;
            for (int[] d : new int[][]{{-2,0},{2,0},{0,-2},{0,2}}) {
                if (b.isValidMove(r, c, r+d[0], c+d[1])) { hasMoves = true; break; }
            }
            if (hasMoves) {
                statusLabel.setText(String.format(
                    "Peg selected. Click a green highlighted empty cell to move.", r, c));
            } else {
                statusLabel.setText(String.format(
                    "Peg has no valid moves yet. select a different peg.", r, c));
            }
        } else {
            statusLabel.setText("Click a peg to select.");
        }
        boardPanel.repaint();
    }
 
    @Override
    public void onGameOver(int pegsLeft) {
        boardPanel.repaint();
        pegCountLabel.setText("Pegs remaining: " + pegsLeft);
        statusLabel.setText("Game Over");
        JOptionPane.showMessageDialog(this,
            String.format("Game Over\nPegs remaining: %d", pegsLeft),
            "Game Over", JOptionPane.INFORMATION_MESSAGE);
    }
 
    @Override
    public void onInvalidMove() {
        statusLabel.setText("Invalid move. Try again.");
    }
 
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new main().setVisible(true);
        });
    }
}