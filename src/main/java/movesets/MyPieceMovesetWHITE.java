package movesets;

import java.util.ArrayList;

import pieces.Piece;
import state.Board;
import state.Square;

public class MyPieceMovesetWHITE extends Moveset{
    int maxSquares;

    public MyPieceMovesetWHITE(Board board, int maxSquares) {
        super(board);
        this.maxSquares = maxSquares;
    }

    /**
    * Gets all possible moves for MyPiece.
    * Includes all horizontal left, vertical up, and diagonalup/left moves.
    * private helper functions are the same as the respective functions in HorizontalMoveset, DiagonalMoveset, and VerticalMoveset
    * 
    * @param piece The piece state to determine possible moves
    * @return A list of squares MyPiece can move to
    */
    public ArrayList<Square> getPossibleMoves(Piece piece) {
        ArrayList<Square> moves = new ArrayList();
        
        //adds diagnoallyleft moving only up
        moves.addAll(this.getUpLeftMoves(piece));
        
        //adds up and adds left moves
        Square square = this.board.getSquare(piece.getRank(), piece.getFile());
        moves.addAll(this.HorizontallyLeft(square, this.board));
        moves.addAll(this.VerticallyUp(square, this.board));
        
        return moves;
    }
    
    //copy and pasted from DiagnoalMoveset; only the up and left diagonal set of moves
    private ArrayList<Square> getUpLeftMoves(Piece piece) {
      ArrayList<Square> moves = new ArrayList();
      Square square = this.board.getSquare(piece);
      int limit = Math.min(square.getRank() + this.maxSquares, this.board.getSize() - 1);
      int r = square.getRank() + 1;

      for(int f = square.getFile() - 1; r <= limit && f >= 0; --f) {
         Square nextSquare = this.board.getSquare(r, f);
         Piece nextPiece = nextSquare.getPiece();
         if (!nextSquare.hasPiece() || this.canCapture(square, nextSquare)) {
            moves.add(nextSquare);
         }

         if (nextPiece != null) {
            break;
         }

         ++r;
      }

      return moves;
    }

    //copy and pasted from HorizontalMoveset; only the moving left set of moves
    private ArrayList<Square> HorizontallyLeft(Square square, Board board) {
      ArrayList<Square> moves = new ArrayList();
      int limit = Math.max(square.getFile() - this.maxSquares, 0);

      for(int f = square.getFile() - 1; f >= limit; --f) {
         Square nextSquare = board.getSquare(square.getRank(), f);
         Piece piece = nextSquare.getPiece();
         if (!nextSquare.hasPiece() || this.canCapture(square, nextSquare)) {
            moves.add(nextSquare);
         }

         if (piece != null) {
            break;
         }
      }

      return moves;
    }

    //copy and pasted from VerticalMoveset; only the up set of moves
    private ArrayList<Square> VerticallyUp(Square square, Board board) {
      ArrayList<Square> moves = new ArrayList();
      int limit = Math.min(square.getRank() + this.maxSquares, board.getSize() - 1);

      for(int r = square.getRank() + 1; r <= limit; ++r) {
         Square nextSquare = board.getSquare(r, square.getFile());
         Piece piece = nextSquare.getPiece();
         if (!nextSquare.hasPiece() || this.canCapture(square, nextSquare)) {
            moves.add(nextSquare);
         }

         if (piece != null) {
            break;
         }
      }

      return moves;
    }

}
