package ex3;

import java.util.Objects;

public final class BinaryExpression extends Expression {
	private final Operator operator;
	private final Expression left;
	private final Expression right;

	public BinaryExpression(Operator operator, Expression left, Expression right) {
		this.operator = Objects.requireNonNull(operator);
		this.left = Objects.requireNonNull(left);
		this.right = Objects.requireNonNull(right);
	}

	@Override
	public int evaluate() {
		return operator.apply(left.evaluate(), right.evaluate());
	}
}
