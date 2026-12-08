package fr.seb.chess.model;

import org.junit.jupiter.api.Test;
import static  org.junit.jupiter.api.Assertions.*;

class PositionTest {
    
    @Test
    void toStringUsesAlgebraicNotation() {
        assertEquals("e4", new Position(4, 3).toString());
    }

    @Test
    void rejectsPositionOutsideBoard() {
        assertThrows(IllegalArgumentException.class, () -> new Position(8, 0));
    }

    @Test
    void positionsWithSameCoordinatesAreEqual() {
        assertEquals(new Position(0, 0), new Position(0, 0));
    }

    @Test
    void ofParsesAlgebraicNotation() {
        assertEquals( new Position(4, 3), Position.of("e4"));
    }

    @Test
    void ofAndToStringAreInverse() {
        assertEquals("h8", Position.of("h8").toString());
    }
    
    @Test
    void ofRejectsOutOfBoardNotation() {
        assertThrows(IllegalArgumentException.class , () -> Position.of("z9"));
    }

    @Test
    void ofRejectsWrongLength() {
        assertThrows(IllegalArgumentException.class, () -> Position.of("e"));
        assertThrows(IllegalArgumentException.class, () -> Position.of("e44"));
    }

    @Test
    void ofRejectsNullNotation() {
        assertThrows(IllegalArgumentException.class, () -> Position.of(null));
    }
}
