package ex6;

public class TicTacToe {
	public static final char EMPTY = '-';
	public static final int NO_MOVE = -1;
	private static final int SQUARES = 9;

	/** Every row, column and diagonal, as board indexes (0..8, row by row). */
	private static final int[][] LINES = {
			{ 0, 1, 2 }, { 3, 4, 5 }, { 6, 7, 8 }, // rows
			{ 0, 3, 6 }, { 1, 4, 7 }, { 2, 5, 8 }, // columns
			{ 0, 4, 8 }, { 2, 4, 6 }               // diagonals
	};

	private final String board;

	public TicTacToe(String board) {
		if (board == null || board.length() != SQUARES)
			throw new IllegalArgumentException("Board must have exactly " + SQUARES + " squares: " + board);
		this.board = board;
	}

	/** Returns a winning square for player if there is one, otherwise the first empty square, otherwise NO_MOVE. */
	public int suggestMove(char player) {
		int winningMove = findWinningMove(player);
		return winningMove != NO_MOVE ? winningMove : firstEmptySquare();
	}

	/** Returns a new game with player's mark on the given square. This game is not changed. */
	public TicTacToe makeMove(int square, char player) {
		if (!isEmpty(square))
			throw new IllegalArgumentException("Square " + square + " is already taken");
		StringBuilder next = new StringBuilder(board);
		next.setCharAt(square, player);
		return new TicTacToe(next.toString());
	}

	/** Returns the mark that fills a whole line, or EMPTY if nobody has won yet. */
	public char winner() {
		for (int[] line : LINES) {
			char owner = lineOwner(line);
			if (owner != EMPTY)
				return owner;
		}
		return EMPTY;
	}

	private int findWinningMove(char player) {
		for (int square = 0; square < SQUARES; square++)
			if (isEmpty(square) && makeMove(square, player).winner() == player)
				return square;
		return NO_MOVE;
	}

	private int firstEmptySquare() {
		int square = board.indexOf(EMPTY);
		return square >= 0 ? square : NO_MOVE;
	}

	private boolean isEmpty(int square) {
		return board.charAt(square) == EMPTY;
	}

	private char lineOwner(int[] line) {
		char first = board.charAt(line[0]);
		boolean sameMark = board.charAt(line[1]) == first && board.charAt(line[2]) == first;
		return sameMark ? first : EMPTY;
	}
}
