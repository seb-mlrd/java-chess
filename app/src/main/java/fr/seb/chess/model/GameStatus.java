package fr.seb.chess.model;

public enum GameStatus {
    IN_PROGRESS,
    CHECK,
    CHECKMATE,
    STALEMATE,
    INSUFFICIENT_MATERIAL,
    FIFTY_MOVE_RULE,
    THREEFOLD_REPETITION;

    public boolean isOver() {
        return this != IN_PROGRESS && this != CHECK;
    }
}