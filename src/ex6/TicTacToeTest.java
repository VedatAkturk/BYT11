package ex6;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class TicTacToeTest {
	@Test
	public void testDefaultMove() {
		TicTacToe game = new TicTacToe("XOXOX-OXO");
		assertEquals(5, game.suggestMove('X'));

		game = new TicTacToe("XOXOXOOX-");
		assertEquals(8, game.suggestMove('O'));

		game = new TicTacToe("---------");
		assertEquals(0, game.suggestMove('X'));

		game = new TicTacToe("XXXXXXXXX");
		assertEquals(-1, game.suggestMove('X'));
	}
	@Test
	public void testFindWinningMove() {
		TicTacToe game = new TicTacToe("XO-XX-OO-");
		assertEquals(5, game.suggestMove('X'));
		assertEquals(8, game.suggestMove('O'));
	}
	@Test
	public void testWinConditions() {
		assertWinner("---XXX---", 'X');
		assertWinner("XXX------", 'X');
		assertWinner("------XXX", 'X');
		assertWinner("X--X--X--", 'X');
		assertWinner("-X--X--X-", 'X');
		assertWinner("--X--X--X", 'X');
		assertWinner("X---X---X", 'X');
		assertWinner("--X-X-X--", 'X');
		
		assertWinner("---OOO---", 'O');
		assertWinner("OOO------", 'O');
		assertWinner("------OOO", 'O');
		assertWinner("O--O--O--", 'O');
		assertWinner("-O--O--O-", 'O');
		assertWinner("--O--O--O", 'O');
		assertWinner("O---O---O", 'O');
		assertWinner("--O-O-O--", 'O');

		assertWinner("---------", '-');
		assertWinner("XXOOOXXOO", '-');
	}

	// Added after refactoring: invalid input is rejected instead of failing later.
	@Test(expected = IllegalArgumentException.class)
	public void testBoardOfWrongSizeIsRejected() {
		new TicTacToe("XO-");
	}
	@Test(expected = IllegalArgumentException.class)
	public void testMoveOnTakenSquareIsRejected() {
		new TicTacToe("X--------").makeMove(0, 'O');
	}
	@Test
	public void testMakeMoveDoesNotChangeOriginalGame() {
		TicTacToe game = new TicTacToe("XX-------");
		assertEquals('X', game.makeMove(2, 'X').winner());
		assertEquals('-', game.winner());
	}

	private void assertWinner(String s, char w) {
		TicTacToe game = new TicTacToe(s);
		assertEquals(w, game.winner());		
	}
}