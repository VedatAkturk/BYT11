package ex3;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static ex3.Expression.binary;
import static ex3.Expression.constant;

public class ExpressionTest {

	@Test
	public void testConstant() {
		Expression e = constant(-43);

		assertEquals(e.evaluate(), -43);
	}
	@Test
	public void testAddition() {
		Expression e = binary('+', constant(100), constant(-100));
		assertEquals(e.evaluate(), 0);
	}
	@Test
	public void testSubtraction() {
		Expression e = binary('-', constant(100), constant(-100));
		assertEquals(e.evaluate(), 200);
	}
	@Test
	public void testMultiplication() {
		Expression e = binary('*', constant(100), constant(-100));
		assertEquals(e.evaluate(), -10000);
	}
	@Test
	public void testDivision() {
		Expression e = binary('/', constant(100), constant(-100));
		assertEquals(e.evaluate(), -1);
	}
	@Test
	public void testComplexExpression() {
		// 1+2-3*4/5
		Expression e = binary('-',
				binary('+', constant(1), constant(2)),
				binary('/', binary('*', constant(3), constant(4)), constant(5)));
		assertEquals(e.evaluate(), 1);
	}
	// Added after refactoring: an unknown operator now fails when the expression is built.
	@Test(expected = IllegalArgumentException.class)
	public void testUnknownOperator() {
		binary('%', constant(1), constant(2));
	}

}
