package fr.seb.chess.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoveTest {

    private static Move move(String from, String to) {
        return new Move(Position.of(from), Position.of(to));
    }

    @Test
    void ofParsesUciNotation() {
        assertEquals(move("e2", "e4"), Move.of("e2e4"));
    }

    @Test
    void ofParsesCornerSquares() {
        assertEquals(move("a1", "h8"), Move.of("a1h8"));
    }

    @Test
    void ofRejectsWrongLength() {
        assertThrows(IllegalArgumentException.class, () -> Move.of("e"));
        assertThrows(IllegalArgumentException.class, () -> Move.of("e2e"));
        assertThrows(IllegalArgumentException.class, () -> Move.of("e2e45"));
    }

    @Test
    void ofRejectsEmptyNotation() {
        assertThrows(IllegalArgumentException.class, () -> Move.of(""));
    }

    @Test
    void ofRejectsNullNotation() {
        assertThrows(IllegalArgumentException.class, () -> Move.of(null));
    }

    @Test
    void ofRejectsInvalidSquares() {
        assertThrows(IllegalArgumentException.class, () -> Move.of("z9a1"));
        assertThrows(IllegalArgumentException.class, () -> Move.of("e2e9"));
    }

    @Test
    void toStringUsesUciNotation() {
        assertEquals("e2e4", Move.of("e2e4").toString());
    }
}