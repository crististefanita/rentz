package ro.rentzlab.core.card;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import ro.rentzlab.core.Card;
import ro.rentzlab.core.Card.Suit;
import ro.rentzlab.testing.RentzUnitLayer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RentzUnitLayer
class CardUnitTest {
    @ParameterizedTest
    @CsvSource({"CLUBS,2,2♣", "DIAMONDS,11,J♦", "HEARTS,12,Q♥", "SPADES,13,K♠", "CLUBS,14,A♣"})
    void labelsNumericAndFaceRanksWithTheirSuit(Suit suit, int rank, String label) {
        assertEquals(label, new Card(suit, rank).label());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 15})
    void rejectsRanksOutsideTheCardRange(int rank) {
        assertThrows(IllegalArgumentException.class, () -> new Card(Suit.CLUBS, rank));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 7})
    void rejectsTableSizesOutsideTheDeckRange(int players) {
        assertThrows(IllegalArgumentException.class, () -> Card.deck(players));
    }
}
