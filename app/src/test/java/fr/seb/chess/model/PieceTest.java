package fr.seb.chess.model;

import org.junit.jupiter.api.Test;
import static  org.junit.jupiter.api.Assertions.*;

public class PieceTest {
    
    @Test
    void whiteKingSymbolIsUpperCase() {
        assertEquals('K', new King(Color.WHITE).symbol());
    }

    @Test
    void blackKnightSymbolIsLowerCase() {
        assertEquals('n', new Knight(Color.BLACK).symbol());
    }

    @Test
    void twoWhitePawnsAreEqual() {
        assertEquals(new Pawn(Color.WHITE), new Pawn(Color.WHITE));
    }

    @Test
    void pawnsOfDifferentColorsAreNotEqual() {
        assertNotEquals(new Pawn(Color.WHITE), new Pawn(Color.BLACK));
    }
}
