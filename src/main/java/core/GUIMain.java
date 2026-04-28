package core;

import game.HumanPlayer;
import game.Match;
import state.MyBoardFactory;
import ui.SwingGUI;
import util.Color;

/**
 * Alternative entry point that launches the chess game with a Swing GUI.
 * Identical to Main.java except the Console is replaced by a SwingGUI.
 * No other existing files are changed.
 */
public class GUIMain {
    public static void main(String[] args) {
        var board   = MyBoardFactory.create();
        var player1 = new HumanPlayer(Color.WHITE, board);
        var player2 = new HumanPlayer(Color.BLACK, board);
        var gui     = new SwingGUI();
        var match   = new Match(player1, player2, board, new rules.Rulebook(), gui);
        match.start();
    }
}
