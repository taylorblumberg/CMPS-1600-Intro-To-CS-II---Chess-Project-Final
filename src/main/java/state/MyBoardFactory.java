package state;
import pieces.Bishop;
import pieces.MyPiece;
import pieces.King;
import pieces.Knight;
import pieces.Pawn;
import pieces.Queen;
import pieces.Rook;
import util.Color;

public class MyBoardFactory {

    public MyBoardFactory() {}

    //standard size board
    //uses helper methods to add peices
    public static Board create() {
        Board board = new Board(8, 8);
        addPieces(Color.WHITE, 0, board);
        addPieces(Color.BLACK, 7, board);
        addPawns(Color.WHITE, 1, board);
        addPawns(Color.BLACK, 6, board);
        
        return board;
    }

    //copied and pasted from ConventionalBoard class
    private static void addPawns(Color color, int rank, Board board) {
        for(int file = 0; file < 8; ++file) {
            board.getSquare(rank, file).setPiece(new Pawn(color));
        }
    }

    private static void addPieces(Color color, int rank, Board board) {
        //adds MyPiece! --instead of the right hand rook, it's a MyPiece
        //since it only moves up, left, and up-left, it needs to be on the right side for both the white and black player
        //use if statements to check the player/side of the board we are adding it to
        //add Rook and MyPiece at the same time since MyPiece replaces the right rook
        if(color.equals(color.WHITE)) {
            board.getSquare(rank, 0).setPiece(new Rook(color));
            board.getSquare(rank, 7).setPiece(new MyPiece(color));
        }
        else if(color.equals(color.BLACK)) {
            board.getSquare(rank, 7).setPiece(new Rook(color));
            board.getSquare(rank, 0).setPiece(new MyPiece(color));
        }

        //adds other pieces
        board.getSquare(rank, 1).setPiece(new Knight(color));
        board.getSquare(rank, 6).setPiece(new Knight(color));
        board.getSquare(rank, 2).setPiece(new Bishop(color));
        board.getSquare(rank, 5).setPiece(new Bishop(color));
        board.getSquare(rank, 3).setPiece(new Queen(color));
        board.getSquare(rank, 4).setPiece(new King(color));
    }
}