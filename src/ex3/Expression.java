package ex3;

/**
 * An arithmetic expression tree. Each kind of node is its own subclass and knows
 * how to evaluate itself, so there is no switch on a type code.
 */
public abstract class Expression {

	public abstract int evaluate();

	public static Expression constant(int value) {
		return new Constant(value);
	}

	public static Expression binary(char symbol, Expression left, Expression right) {
		return new BinaryExpression(Operator.fromSymbol(symbol), left, right);
	}
}
