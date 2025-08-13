import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import java.awt.*;
import java.util.*;

public class SudokuSwing extends JFrame {
    private final JTextField[][] cells = new JTextField[9][9];
    private int[][] puzzle = new int[9][9];
    private int[][] solution = new int[9][9];
    private boolean[][] fixed = new boolean[9][9];
    private final JComboBox<String> difficulty = new JComboBox<>(new String[]{"Easy","Medium","Hard"});
    private final JButton newBtn = styledButton("New");
    private final JButton checkBtn = styledButton("Check");
    private final JButton solveBtn = styledButton("Solve");
    private final JButton clearBtn = styledButton("Clear");
    private final JButton hintBtn = styledButton("Hint");

    public SudokuSwing() {
        super("Sudoku — Java Swing Edition");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8,8));
        setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel board = new JPanel(new GridLayout(9,9,2,2)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(245, 247, 250), getWidth(), getHeight(), new Color(230, 240, 255));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        board.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        for (int r=0;r<9;r++) {
            for (int c=0;c<9;c++) {
                JTextField tf = new JTextField();
                tf.setHorizontalAlignment(JTextField.CENTER);
                tf.setFont(new Font("Segoe UI", Font.BOLD, 20));
                tf.setPreferredSize(new Dimension(48,48));
                tf.setBorder(new LineBorder(Color.GRAY, 1));
                tf.setOpaque(true);

                if (((r/3)+(c/3)) % 2 == 0) {
                    tf.setBackground(new Color(240, 240, 255));
                } else {
                    tf.setBackground(Color.WHITE);
                }

                ((AbstractDocument)tf.getDocument()).setDocumentFilter(new DigitFilter());

                final int rr = r, cc = c;
                tf.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        if (tf.isEditable()) tf.setBackground(new Color(220, 245, 255));
                    }
                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        if (tf.isEditable()) {
                            if (((rr/3)+(cc/3)) % 2 == 0)
                                tf.setBackground(new Color(240, 240, 255));
                            else
                                tf.setBackground(Color.WHITE);
                        }
                    }
                });

                cells[r][c]=tf;
                board.add(tf);
            }
        }

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));
        top.setBackground(new Color(200, 220, 255));
        top.setBorder(new MatteBorder(0,0,2,0, Color.GRAY));
        top.add(new JLabel("Difficulty:"));
        top.add(difficulty);
        top.add(newBtn);
        top.add(checkBtn);
        top.add(hintBtn);
        top.add(clearBtn);
        top.add(solveBtn);

        add(top, BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);

        newBtn.addActionListener(e->newGame());
        checkBtn.addActionListener(e->checkBoard());
        solveBtn.addActionListener(e->solveBoard());
        clearBtn.addActionListener(e->clearBoard());
        hintBtn.addActionListener(e->giveHint());

        pack();
        setLocationRelativeTo(null);
        newGame();
    }

    private static JButton styledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(80, 140, 250));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new RoundedBorder(10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(50, 120, 240));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(80, 140, 250));
            }
        });
        return btn;
    }

    static class RoundedBorder implements Border {
        private int radius;
        RoundedBorder(int radius) { this.radius = radius; }
        public Insets getBorderInsets(Component c) { return new Insets(this.radius+1, this.radius+1, this.radius+2, this.radius); }
        public boolean isBorderOpaque() { return false; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            g.drawRoundRect(x, y, width-1, height-1, radius, radius);
        }
    }

    private void newGame() {
        generateSolution(solution);
        copyGrid(solution, puzzle);

        int blanks;
        switch (difficulty.getSelectedIndex()) {
            case 0: blanks = 30; break; // Easy
            case 1: blanks = 40; break; // Medium
            default: blanks = 50; break; // Hard
        }
        removeNumbers(puzzle, blanks);
        updateBoard();
    }

    private void updateBoard() {
        for (int r=0;r<9;r++) {
            for (int c=0;c<9;c++) {
                if (puzzle[r][c] != 0) {
                    cells[r][c].setText(String.valueOf(puzzle[r][c]));
                    cells[r][c].setEditable(false);
                    cells[r][c].setForeground(Color.BLACK);
                    fixed[r][c] = true;
                } else {
                    cells[r][c].setText("");
                    cells[r][c].setEditable(true);
                    cells[r][c].setForeground(Color.BLUE);
                    fixed[r][c] = false;
                }
            }
        }
    }

    private void checkBoard() {
        for (int r=0;r<9;r++) {
            for (int c=0;c<9;c++) {
                String text = cells[r][c].getText().trim();
                if (text.isEmpty() || Integer.parseInt(text) != solution[r][c]) {
                    JOptionPane.showMessageDialog(this, "\u274C Incorrect! Keep trying.");
                    return;
                }
            }
        }
        JOptionPane.showMessageDialog(this, "\u2705 Congratulations! You solved it!");
    }

    private void solveBoard() {
        for (int r=0;r<9;r++) {
            for (int c=0;c<9;c++) {
                cells[r][c].setText(String.valueOf(solution[r][c]));
                cells[r][c].setEditable(false);
            }
        }
    }

    private void clearBoard() {
        for (int r=0;r<9;r++) {
            for (int c=0;c<9;c++) {
                if (!fixed[r][c]) {
                    cells[r][c].setText("");
                }
            }
        }
    }

    private void giveHint() {
        java.util.List<int[]> coords = new ArrayList<>();
        for (int r=0;r<9;r++) {
            for (int c=0;c<9;c++) {
                if (!fixed[r][c] && (cells[r][c].getText().trim().isEmpty() || 
                    Integer.parseInt(cells[r][c].getText()) != solution[r][c])) {
                    coords.add(new int[]{r,c});
                }
            }
        }
        if (!coords.isEmpty()) {
            int[] rc = coords.get(new Random().nextInt(coords.size()));
            cells[rc[0]][rc[1]].setText(String.valueOf(solution[rc[0]][rc[1]]));
            cells[rc[0]][rc[1]].setEditable(false);
        }
    }

    private void copyGrid(int[][] src, int[][] dest) {
        for (int r=0;r<9;r++) System.arraycopy(src[r], 0, dest[r], 0, 9);
    }

    private boolean generateSolution(int[][] grid) {
        for (int row=0; row<9; row++) {
            for (int col=0; col<9; col++) {
                if (grid[row][col] == 0) {
                    java.util.List<Integer> nums = new ArrayList<>();
                    for (int n=1; n<=9; n++) nums.add(n);
                    Collections.shuffle(nums);
                    for (int num : nums) {
                        if (isSafe(grid, row, col, num)) {
                            grid[row][col] = num;
                            if (generateSolution(grid)) return true;
                            grid[row][col] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private void removeNumbers(int[][] grid, int count) {
        java.util.List<int[]> blanks = new ArrayList<>();
        for (int r=0;r<9;r++) {
            for (int c=0;c<9;c++) {
                blanks.add(new int[]{r,c});
            }
        }
        Collections.shuffle(blanks);
        for (int i=0; i<count && i<blanks.size(); i++) {
            int[] rc = blanks.get(i);
            grid[rc[0]][rc[1]] = 0;
        }
    }

    private boolean isSafe(int[][] grid, int row, int col, int num) {
        for (int i=0;i<9;i++) if (grid[row][i]==num || grid[i][col]==num) return false;
        int sr = row - row%3, sc = col - col%3;
        for (int r=0;r<3;r++) for (int c=0;c<3;c++) if (grid[sr+r][sc+c]==num) return false;
        return true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SudokuSwing().setVisible(true));
    }

    static class DigitFilter extends DocumentFilter {
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            String cur = fb.getDocument().getText(0, fb.getDocument().getLength());
            String next = new StringBuilder(cur).replace(offset, offset+length, text==null?"":text).toString();
            next = next.trim();
            if (next.isEmpty()) { super.replace(fb,0,fb.getDocument().getLength(),"",attrs); return; }
            if (next.length()<=1 && next.charAt(0)>='1' && next.charAt(0)<='9') {
                super.replace(fb,0,fb.getDocument().getLength(), next, attrs);
            }
        }
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            replace(fb, offset, 0, string, attr);
        }
    }
}
