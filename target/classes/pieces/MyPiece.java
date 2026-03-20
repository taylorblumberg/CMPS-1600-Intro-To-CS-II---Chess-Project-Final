package pieces;

import java.util.ArrayList;
import movesets.DiagonalMoveset;
import movesets.HorizontalMoveset;
import movesets.VerticalMoveset;
import state.Board;
import state.Square;
import util.Color;


public class MyPiece extends Piece{
   public MyPiece(Color color) {
      super(color);
   }

    @Override
    public int getValue() {
        return 21;
    };

    /**
    * Gets all possible moves for this rook.
    * Includes all horizontal left, vertical up, and diagonalup/left moves.
    * refer to MyPieceMoveset for more information
    * 
    * @param board The board state to determine possible moves
    * @return A list of squares MyPiece can move to
    */

    @Override
    public ArrayList<Square> possibleMoves(Board board) {
        // MyPiece can only move forward and left. It can move vertically up, horizontally left, or diagnonally left
        // it cannot move backwards. Once it reaches the top left corner of the board, it is "stuck" and cannot move anymore 
        ArrayList<Square> moves = new ArrayList<>();
        moves.addAll(new MyPieceMoveset(board, board.getSize()).getPossibleMoves(this));

        return moves;
    };

    @Override
    public Piece copy() {
        return new MyPiece(this.color);
    };
}

