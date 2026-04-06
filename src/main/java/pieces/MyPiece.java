package pieces;

import java.util.ArrayList;
import movesets.MyPieceMovesetBLACK;
import movesets.MyPieceMovesetWHITE;
import state.Board;
import state.Square;
import util.Color;


public class MyPiece extends Piece{
   public MyPiece(Color color) {
      super(color);
   }

    //returns value of 21 becaue 21 is my favorite number and is not the value of any other piece.
    @Override
    public int getValue() {
        return 21;
    };

    /**
    * Gets all possible moves for MyPiece.
    * Includes all horizontal left, vertical up, and diagonalup/left moves in Queen-Style movement (can move as far as it wants to in the up, left, or up-left diagnoal directions)
    * refer to MyPieceMoveset for more information on the specific movements and functions
    * 
    * @param board The board state to determine possible moves
    * @return A list of squares MyPiece can move to
    */

    @Override
    public ArrayList<Square> possibleMoves(Board board) {
        // MyPiece can only move forward and left. It can move vertically up, horizontally left, or diagnonally left
        // it cannot move backwards. Once it reaches the top left corner of the board, it is "stuck" and cannot move anymore 
        ArrayList<Square> moves = new ArrayList<>();
        if (this.color.equals(color.WHITE)) {
            moves.addAll(new MyPieceMovesetWHITE(board, board.getSize()).getPossibleMoves(this));
        }
        else {
            moves.addAll(new MyPieceMovesetBLACK(board, board.getSize()).getPossibleMoves(this));
        }
        

        return moves;
    };

    @Override
    public Piece copy() {
        return new MyPiece(this.color);
    };

    /**
     * Returns the string representation of this rook.
     * 
     * @return "M" for white myPiece, "m" for black myPiece
     */
    @Override
    public String toString() {
        return color == Color.WHITE ? "M" : "m";
    }
}

