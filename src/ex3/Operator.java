package ex3;

import java.util.function.IntBinaryOperator;

public enum Operator {
	ADD('+', (a, b) -> a + b),
	SUBTRACT('-', (a, b) -> a - b),
	MULTIPLY('*', (a, b) -> a * b),
	DIVIDE('/', (a, b) -> a / b);

	private final char symbol;
	private final IntBinaryOperator function;

	Operator(char symbol, IntBinaryOperator function) {
		this.symbol = symbol;
		this.function = function;
	}

	public int apply(int left, int right) {
		return function.applyAsInt(left, right);
	}

	/** Rejects an unknown symbol when the expression is built, not later when it is evaluated. */
	public static Operator fromSymbol(char symbol) {
		for (Operator op : values())
			if (op.symbol == symbol)
				return op;
		throw new IllegalArgumentException("Unknown operator: " + symbol);
	}
}
