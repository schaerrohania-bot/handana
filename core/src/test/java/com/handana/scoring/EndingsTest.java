package com.handana.scoring;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.handana.TestData;
import com.handana.endings.EndingId;
import com.handana.endings.EndingSelector;
import com.handana.scoring.core.ScoreResult;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EndingsTest {
    private final EndingSelector selector = EndingSelector.standard();

    private static ScoreResult score(double total, int allergic, int ap, boolean lechon) {
        return new ScoreResult.Builder()
                .totalScore(total)
                .allergicGuestsAffected(allergic)
                .totalApSpent(ap)
                .lechonOnly(lechon)
                .build();
    }

    @ParameterizedTest
    @CsvSource({"0,BAD", "39,BAD", "40,MEH", "64,MEH", "65,GOOD", "84,GOOD", "85,BEST", "100,BEST"})
    void normalRanges(double total, EndingId expected) {
        assertEquals(expected, selector.select(score(total, 0, 10, false)));
    }

    @Test
    void jsonRangesGiveTheSameBands() {
        EndingSelector fromData = EndingSelector.fromRanges(TestData.get().getEndingRanges());
        assertEquals(EndingId.BEST, fromData.select(score(85, 0, 10, false)));
        assertEquals(EndingId.GOOD, fromData.select(score(84, 0, 10, false)));
        assertEquals(EndingId.BAD, fromData.select(score(0, 0, 10, false)));
    }

    @Test
    void secretEndingsReplaceNormalOnes() {
        assertEquals(EndingId.AMBULANCE_FIESTA, selector.select(score(95, 3, 10, false)));
        assertEquals(EndingId.WALANG_FIESTA, selector.select(score(95, 0, 0, false)));
        assertEquals(EndingId.LECHON_LANG, selector.select(score(95, 0, 10, true)));
        assertEquals(EndingId.BEST, selector.select(score(95, 2, 10, false)));
    }

    @Test
    void whenSeveralTriggerTheFirstInTheTableWins() {
        assertEquals(EndingId.AMBULANCE_FIESTA, selector.select(score(10, 4, 0, true)));
        assertEquals(EndingId.WALANG_FIESTA, selector.select(score(10, 0, 0, true)));
    }
}
