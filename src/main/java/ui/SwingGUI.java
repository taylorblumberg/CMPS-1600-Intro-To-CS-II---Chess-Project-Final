package ui;

import game.Player;
import pieces.Piece;
import rules.Move;
import state.Board;
import state.Square;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * Swing-based GUI that implements the View interface.
 * Drop-in replacement for Console — passes a SwingGUI instance to Match
 * instead of a Console instance, no other code needs changing.
 *
 * Threading model:
 *   - The Match game-loop runs on the thread that called match.start().
 *   - All Swing painting/input runs on the EDT.
 *   - start() blocks the game thread via wait/notify until the human clicks
 *     a valid destination square, then executes the move and returns.
 */
public class SwingGUI implements View {

    //I got the code from Claude AI, but I went in a changed somethings things to make it "Tulane Green-Wave" Themed!
    // ── Board geometry ────────────────────────────────────────────────────────
    private static final int SQ = 78;          // square pixel size

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final Color C_LIGHT    = new Color(65, 143, 222); //light squares changed to official tulane blue
    private static final Color C_DARK     = new Color(0, 103, 71); //darked squared changed to official tulane green
    private static final Color C_SEL      = new Color(67, 176, 42);   // selected piece - changed to official tulane light green
    private static final Color C_LAST     = new Color(205, 210, 106);   // last-move squares, kept same
    private static final Color C_DOT      = new Color( 60, 160,  60, 190);
    private static final Color C_RING     = new Color( 60, 160,  60, 200);
    private static final Color C_BG       = new Color( 211, 211, 211); //changed to light grey
    private static final Color C_BORDER   = new Color( 80,  50,  20); //liked the shade, kept same
    private static final Color C_HIST_BG  = new Color( 255, 255, 255); //background to move history -->changed to white
    private static final Color C_HIST_FG  = new Color(0, 103, 71); //move history text -->changed to official tulane green
    private static final Color C_COORD    = new Color(65, 143, 222); // Move history title text --> changed to tulane blue
    private static final Color C_STATUS_BG= new Color(67, 176, 42); //background for turn, changed to official tulane light green

    // ── Widgets ───────────────────────────────────────────────────────────────
    private JFrame     frame;
    private SquareTile[][] tiles;          // tiles[rank 0-7][file 0-7]
    private JLabel     statusLabel;
    private JTextArea  historyArea;

    private JLabel specialLabel; //for displaying that "My Piece" has been used

    // ── Shared state  (written by game thread, read by EDT) ───────────────────
    private volatile Board            curBoard;
    private volatile Player           curPlayer;
    private volatile ArrayList<Move>  curLegal;

    // ── Selection state  (EDT only) ───────────────────────────────────────────
    private Square        selSquare;
    private final Set<Square> legalDests = new HashSet<>();
    private Square        lastFrom, lastTo;

    // ── Handshake: EDT → game thread ──────────────────────────────────────────
    private volatile Move  chosenMove;
    private final    Object moveLock = new Object();

    // ── Move-history counter ──────────────────────────────────────────────────
    private int halfMoveCount = 0;

    // ══════════════════════════════════════════════════════════════════════════
    // Construction
    // ══════════════════════════════════════════════════════════════════════════

    public SwingGUI() {
        try {
            SwingUtilities.invokeAndWait(this::buildUI);
        } catch (Exception e) {
            throw new RuntimeException("SwingGUI: failed to initialise", e);
        }
    }

    private void buildUI() {

        /* ── board grid ──────────────────────────────────────────────────── */
        JPanel grid = new JPanel(new GridLayout(8, 8));
        grid.setBorder(BorderFactory.createLineBorder(C_BORDER, 10)); //changed the thickness to be thicker
        tiles = new SquareTile[8][8];
        for (int rank = 7; rank >= 0; rank--) {
            for (int file = 0; file < 8; file++) {
                SquareTile t = new SquareTile(rank, file);
                tiles[rank][file] = t;
                grid.add(t);
            }
        }

        /* ── coordinate labels ───────────────────────────────────────────── */
        JPanel rankCol = new JPanel(new GridLayout(8, 1));
        rankCol.setBackground(C_BG);
        for (int r = 7; r >= 0; r--) {
            JLabel l = coordLabel(String.valueOf(r + 1));
            l.setPreferredSize(new Dimension(18, SQ));
            rankCol.add(l);
        }

        JPanel fileRow = new JPanel(new GridLayout(1, 8));
        fileRow.setBackground(C_BG);
        fileRow.setBorder(BorderFactory.createEmptyBorder(3, 4, 0, 4));
        for (int f = 0; f < 8; f++) {
            fileRow.add(coordLabel(String.valueOf((char)('a' + f))));
        }


        // Load and display an image above the board --> I used ai to help me write this
        ImageIcon rawIcon = new ImageIcon("src\\main\\java\\ui\\tulane green wave image.png"); // <-added the relative file path (I added the image to the folders so that anyone can see it)
        Image scaled = rawIcon.getImage().getScaledInstance(425, 125, Image.SCALE_SMOOTH);
        JLabel imageLabel = new JLabel(new ImageIcon(scaled));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel boardWithLabels = new JPanel(new BorderLayout(3, 3));
        boardWithLabels.setBackground(C_BG);
        boardWithLabels.add(imageLabel,  BorderLayout.NORTH);   // ← add this line
        boardWithLabels.add(rankCol,     BorderLayout.WEST);
        boardWithLabels.add(grid,        BorderLayout.CENTER);
        boardWithLabels.add(fileRow,     BorderLayout.SOUTH);


        /* ── status label ────────────────────────────────────────────────── */ //says whether it's white or blacks turn in the upper right
        statusLabel = new JLabel("<html><center>Ready</center></html>", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Times New Roman", Font.BOLD, 20));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(C_STATUS_BG);
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1),
            BorderFactory.createEmptyBorder(10, 8, 10, 8)));

        /* ── move history ────────────────────────────────────────────────── */
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Times New Roman", Font.PLAIN, 15)); //increased size from 13 to 15
        historyArea.setBackground(C_HIST_BG);
        historyArea.setForeground(C_HIST_FG);
        historyArea.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JScrollPane histScroll = new JScrollPane(historyArea);
        histScroll.setBorder(BorderFactory.createLineBorder(C_BORDER, 3)); //increased border

        JLabel histTitle = coordLabel("Move History");
        histTitle.setFont(new Font("Times New Roman", Font.BOLD, 30)); // increased size from 12 to 30
        histTitle.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        histTitle.setHorizontalAlignment(SwingConstants.CENTER);

        /*
        JPanel histPanel = new JPanel(new BorderLayout(3, 3));
        histPanel.setBackground(C_BG);
        histPanel.add(histTitle,   BorderLayout.NORTH);
        histPanel.add(histScroll,  BorderLayout.CENTER); */

        // "White moves | Black moves" legend
        JLabel histLegend = new JLabel("<html><center>"
                + "<font color='#000000'>White</font>"
                + "<font color='#000000'> moves | </font>"
                + "<font color='#000000'>Black</font>"
                + "<font color='#000000'> moves</font>"
                + "</center></html>", SwingConstants.CENTER);
        histLegend.setFont(new Font("Times New Roman", Font.BOLD, 15));
        histLegend.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

        // "Green Wave Special" notification label
        specialLabel = new JLabel(" ", SwingConstants.CENTER);
        specialLabel.setFont(new Font("Times New Roman", Font.BOLD, 25));
        specialLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 3, 0));

        JPanel histHeader = new JPanel(new GridLayout(3, 1));  // ← 3 rows now
        histHeader.setBackground(C_BG);
        histHeader.add(specialLabel);   // ← new, sits at the top
        histHeader.add(histTitle);
        histHeader.add(histLegend);

        JPanel histPanel = new JPanel(new BorderLayout(3, 3));
        histPanel.setBackground(C_BG);
        histPanel.add(histHeader,  BorderLayout.NORTH);  //
        histPanel.add(histScroll,  BorderLayout.CENTER);

        /* ── right panel ─────────────────────────────────────────────────── */
        JPanel right = new JPanel(new BorderLayout(5, 10));
        right.setBackground(C_BG);
        right.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        right.setPreferredSize(new Dimension(190, 0));
        right.add(statusLabel, BorderLayout.NORTH);
        right.add(histPanel,   BorderLayout.CENTER);


        /* ── root ────────────────────────────────────────────────────────── */ //configures the different parts all together
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(C_BG);
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(boardWithLabels, BorderLayout.CENTER);
        root.add(right,           BorderLayout.EAST);

        frame = new JFrame("Green Wave Chess");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(root);
        frame.pack();
        frame.setMinimumSize(new Dimension(720, 640));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JLabel coordLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setForeground(C_COORD);
        l.setFont(new Font("Times New Roman", Font.BOLD, 20)); //increased size from 12 to 20
        return l;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // View interface
    // ══════════════════════════════════════════════════════════════════════════

    /** Refreshes the board display (no move collection, no blocking). */
    @Override
    public void show(Board board) {
        curBoard = board;
        SwingUtilities.invokeLater(() -> {
            selSquare = null;
            legalDests.clear();
            redraw();
        });
    }

    /**
     * Displays the board, collects the current player's legal moves, then
     * BLOCKS the game thread until the player clicks a valid move.
     * Executes the chosen move before returning.
     */
    @Override
    public void start(Player player, Board board) {
        curPlayer  = player;
        curBoard   = board;
        curLegal   = collectMoves(player, board);
        chosenMove = null;

        SwingUtilities.invokeLater(() -> {
            selSquare = null;
            legalDests.clear();
            redraw();
            String color = player.getColor() == util.Color.WHITE ? "White" : "Black";
            statusLabel.setText("<html><center><b>" + color + "'s Turn</b><br>"
                    + "<small>Click a piece, then a destination</small></center></html>");
        });

        // Block game thread until a move is clicked on the EDT
        synchronized (moveLock) {
            while (chosenMove == null) {
                try { moveLock.wait(); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }

        Move mv = chosenMove;

        // Record last-move squares and update history before executing
        SwingUtilities.invokeLater(() -> {
            lastFrom = mv.getCurrent();
            lastTo   = mv.getTarget();
            appendHistory(player.getColor(), mv);
        });

        mv.execute();

        // Check if the opponent's king was just captured and end the game
        util.Color opponent = player.getColor() == util.Color.WHITE ? util.Color.BLACK : util.Color.WHITE;
        if (board.getPieces(opponent, pieces.King.class).isEmpty()) {
            SwingUtilities.invokeLater(() -> {
                redraw();
                String winner = player.getColor() == util.Color.WHITE ? "⬜ White" : "⬛ Black";
                String loser  = player.getColor() == util.Color.WHITE ? "Black"    : "White";
                statusLabel.setText("<html><center><b>" + winner + " wins!</b><br>"
                        + "<small>" + loser + "'s King was captured</small></center></html>");
                JOptionPane.showMessageDialog(frame,
                        winner + " wins!\n" + loser + "'s King has been captured.",
                        "Game Over",
                        JOptionPane.INFORMATION_MESSAGE);
                System.exit(0);
            });
            return;
        }

        SwingUtilities.invokeLater(this::redraw);
    }


    // ══════════════════════════════════════════════════════════════════════════
    // Click handling  (EDT only)
    // ══════════════════════════════════════════════════════════════════════════

    private void handleClick(int rank, int file) {
        if (curBoard == null || curPlayer == null || curLegal == null) return;

        Square clicked = curBoard.getSquare(rank, file);

        if (selSquare == null) {
            trySelect(clicked);
        } else {
            if (isLegalDest(clicked)) {
                commitMove(rank, file);
            } else if (clicked.hasPiece() && clicked.getPiece().getColor() == curPlayer.getColor()) {
                trySelect(clicked);   // re-select different own piece
            } else {
                selSquare = null;     // deselect
                legalDests.clear();
                redraw();
            }
        }
    }

    /** Selects a square if it contains an own piece that has at least one legal move. */
    private void trySelect(Square sq) {
        if (!sq.hasPiece() || sq.getPiece().getColor() != curPlayer.getColor()) return;
        selSquare = sq;
        legalDests.clear();
        for (Move m : curLegal) {
            if (m.getCurrent().getRank() == sq.getRank() &&
                m.getCurrent().getFile() == sq.getFile()) {
                legalDests.add(m.getTarget());
            }
        }
        redraw();
    }

    /** Finds the matching Move object, signals the game thread, and clears selection. */
    private void commitMove(int rank, int file) {
        Move mv = null;
        for (Move m : curLegal) {
            if (m.getCurrent().getRank() == selSquare.getRank() &&
                m.getCurrent().getFile() == selSquare.getFile() &&
                m.getTarget().getRank()  == rank &&
                m.getTarget().getFile()  == file) {
                mv = m;
                break;
            }
        }
        if (mv == null) return;

        selSquare = null;
        legalDests.clear();
        redraw();

        if (mv.getPiece() instanceof pieces.MyPiece) {
        boolean isWhite = mv.getPiece().getColor() == util.Color.WHITE;
        String hexColor = isWhite ? "#ffffff" : "#000000";  // white vs black tint
        specialLabel.setText("<html><center><font color='" + hexColor + "'>"
                + "Green Wave Special has been used!"
                + "</font></center></html>");
        }
        else {
            specialLabel.setText(" ");
        }

        synchronized (moveLock) {
            chosenMove = mv;
            moveLock.notifyAll();
        }
    }

    private boolean isLegalDest(Square sq) {
        for (Square t : legalDests) {
            if (t.getRank() == sq.getRank() && t.getFile() == sq.getFile()) return true;
        }
        return false;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Rendering  (EDT only)
    // ══════════════════════════════════════════════════════════════════════════

    private void redraw() {
        if (curBoard == null) return;
        for (int r = 0; r < 8; r++) {
            for (int f = 0; f < 8; f++) {
                Square sq = curBoard.getSquare(r, f);

                boolean isSel  = selSquare  != null
                              && selSquare.getRank() == r && selSquare.getFile() == f;
                boolean isLast = lastFrom   != null
                              && ((lastFrom.getRank()==r && lastFrom.getFile()==f)
                              ||  (lastTo  .getRank()==r && lastTo  .getFile()==f));
                boolean isHint = !isSel && isLegalDest(sq);

                Color bg;
                if      (isSel)  bg = C_SEL;
                else if (isLast) bg = C_LAST;
                else             bg = (r + f) % 2 == 0 ? C_DARK : C_LIGHT;

                tiles[r][f].update(sq.getPiece(), bg, isHint);
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Move history  (EDT only)
    // ══════════════════════════════════════════════════════════════════════════

    private void appendHistory(util.Color color, Move mv) {
        if (color == util.Color.WHITE) {
            int num = halfMoveCount / 2 + 1;
            historyArea.append(num + ". " + mv);
        } else {
            historyArea.append("  " + mv + "\n");
        }
        halfMoveCount++;
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Helpers
    // ══════════════════════════════════════════════════════════════════════════

    /** Mirrors Console.getMoves — uses possibleMoves() to match existing behaviour. */
    private ArrayList<Move> collectMoves(Player player, Board board) {
        ArrayList<Move> moves = new ArrayList<>();
        for (Piece p : board.getPieces(player.getColor())) {
            Square from = board.getSquare(p);
            for (Square to : p.possibleMoves(board)) {
                moves.add(new Move(from, to));
            }
        }
        return moves;
    }

    /** Maps each piece's toString() to a Unicode chess symbol. */
    private String pieceSymbol(Piece p) {
        boolean w = p.getColor() == util.Color.WHITE;
        String key = p.toString().toUpperCase();
        if      (key.equals("K")) return w ? "♔" : "♚";
        else if (key.equals("Q")) return w ? "♕" : "♛";
        else if (key.equals("R")) return w ? "♖" : "♜";
        else if (key.equals("B")) return w ? "♗" : "♝";
        else if (key.equals("N")) return w ? "♘" : "♞";
        else if (key.equals("P")) return w ? "♙" : "♟";
        else if (key.equals("M")) return w ? "⚜️" : "🌊";
        else                      return p.toString(); // this should never run since I added the above line for my piece.
    }

    // ══════════════════════════════════════════════════════════════════════════
    // SquareTile — custom-painted board square
    // ══════════════════════════════════════════════════════════════════════════

    private class SquareTile extends JPanel {
        private final int rank, file;
        private Piece   piece;
        private Color   bg;
        private boolean showHint;

        SquareTile(int rank, int file) {
            this.rank = rank;
            this.file = file;
            this.bg   = (rank + file) % 2 == 0 ? C_DARK : C_LIGHT;
            setPreferredSize(new Dimension(SQ, SQ));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { handleClick(rank, file); }
            });
        }

        void update(Piece p, Color background, boolean hint) {
            piece    = p;
            bg       = background;
            showHint = hint;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            // ── background ──
            g2.setColor(bg);
            g2.fillRect(0, 0, w, h);

            // ── legal-move hint ──
            if (showHint) {
                if (piece != null) {
                    // capture ring around the square edge
                    g2.setColor(C_RING);
                    g2.setStroke(new BasicStroke(6));
                    g2.drawOval(5, 5, w - 10, h - 10);
                    g2.setStroke(new BasicStroke(1));
                } else {
                    // small filled dot in the centre
                    int d = w / 3;
                    g2.setColor(C_DOT);
                    g2.fillOval((w - d) / 2, (h - d) / 2, d, d);
                }
            }

            // ── piece ──
            if (piece != null) {
                String sym  = pieceSymbol(piece);
                boolean isW = piece.getColor() == util.Color.WHITE;
                Font    fnt = new Font("Serif", Font.PLAIN, (int)(h * 0.74)); //changed this and found out thtat it must stay as is because it is for for the pieces.
                g2.setFont(fnt);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(sym)) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();

                // drop-shadow for contrast on any square colour
                g2.setColor(new Color(0, 0, 0, 100));
                g2.drawString(sym, tx + 1, ty + 2);

                g2.setColor(isW ? Color.WHITE : new Color(25, 18, 10));
                g2.drawString(sym, tx, ty);
            }

            // ── thin inner border on hover / selection cue ──
            g2.setColor(new Color(0, 0, 0, 40));
            g2.drawRect(0, 0, w - 1, h - 1);
        }
    }
}
