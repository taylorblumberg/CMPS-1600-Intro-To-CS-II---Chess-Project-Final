package movesets;

import java.util.ArrayList;

import pieces.Piece;
import state.Board;
import state.Square;


public class MyPieceMovesetBLACK extends Moveset{
    int maxSquares;

    public MyPieceMovesetBLACK(Board board, int maxSquares) {
        super(board);
        this.maxSquares = maxSquares;
    }

    /**
    * Gets all possible moves for the BLACK MyPiece.
    * Includes all horizontal left, vertical up, and diagonalup/left moves. but since it's the black piece, its the down, downright, and right moves.
    * private helper functions are the same as the respective functions in HorizontalMoveset, DiagonalMoveset, and VerticalMoveset
    * 
    * @param piece The piece state to determine possible moves
    * @return A list of squares MyPiece can move to
    */
    public ArrayList<Square> getPossibleMoves(Piece piece) {
        ArrayList<Square> moves = new ArrayList();
        
        //adds diagnoallyleft moving only up
        moves.addAll(this.getDownRightMoves(piece));
        
        //adds up and adds left moves
        Square square = this.board.getSquare(piece.getRank(), piece.getFile());
        moves.addAll(this.HorizontallyRight(square, this.board));
        moves.addAll(this.VerticallyDown(square, this.board));
        
        return moves;
    }
    
    //copy and pasted from DiagnoalMoveset; only the up and left diagonal set of moves (downright for BLACK)
    private ArrayList<Square> getDownRightMoves(Piece piece) {
        var moves = new ArrayList<Square>();
        var square = board.getSquare(piece);
        var limit = Math.max(square.getRank() - maxSquares, 0);
        for (int r = square.getRank() - 1, f = square.getFile() + 1; r >= limit && f < board.getSize(); r--, f++) {
            var nextSquare = board.getSquare(r, f);
            var nextPiece = nextSquare.getPiece();
            if(!nextSquare.hasPiece() || canCapture(square, nextSquare))
                moves.add(nextSquare);
            if(nextPiece!=null) {
                break;
            }
        }
        return moves;
    }

    //copy and pasted from HorizontalMoveset; only the moving left set of moves (right for BLACK)
    private ArrayList<Square> HorizontallyRight(Square square, Board board) {
        var moves = new ArrayList<Square>();
        var limit = Math.min(square.getFile() + maxSquares, board.getSize() - 1);
        for (int f = square.getFile() + 1; f <= limit; f++) {
            var nextSquare = board.getSquare(square.getRank(), f);
            var piece = nextSquare.getPiece();
            if(!nextSquare.hasPiece() || canCapture(square, nextSquare))
                moves.add(nextSquare);
            if(piece!=null) {
                break;
            }
        }
        return moves;
    }

    //copy and pasted from VerticalMoveset; only the up set of moves (down for BLACK)
    private ArrayList<Square> VerticallyDown(Square square, Board board) {
        var moves = new ArrayList<Square>();
        var limit = Math.max(square.getRank() - maxSquares, 0);
        for (int r = square.getRank() - 1; r >= limit; r--) {
            var nextSquare = board.getSquare(r, square.getFile());
            var piece = nextSquare.getPiece();
            if(!nextSquare.hasPiece() || canCapture(square, nextSquare))
                moves.add(nextSquare);
            if(piece!=null) {
                break;
            }
        }
        return moves;
    }

}
