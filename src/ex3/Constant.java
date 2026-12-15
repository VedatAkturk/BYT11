package ex3;

public final class Constant extends Expression {
	private final int value;

	public Constant(int value) {
		this.value = value;
	}

	@Override
	public int evaluate() {
		return value;
	}
}
