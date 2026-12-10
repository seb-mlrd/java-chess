package fr.seb.chess.model;

public enum Color {
    WHITE(1),
    BLACK(-1);

    private final int forward;

    Color(int forward) {
        this.forward = forward;
    }

    public int forward() {
        return forward;
    }

    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}
