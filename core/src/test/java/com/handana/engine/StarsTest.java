package com.handana.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.handana.engine.dice.FixedRoller;
import com.handana.engine.dice.StarTable;
import com.handana.model.plan.QualityStar;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Every boundary of the d20 table in design doc 1.13. */
class StarsTest {
    private final StarTable table = new StarTable();

    private void check(String source, boolean morning, int roll, QualityStar expected) {
        assertEquals(
                expected,
                table.rollStar(source, morning, new FixedRoller(roll)),
                source + " roll " + roll);
    }

    @ParameterizedTest
    @CsvSource({
        "1,BROKEN",
        "2,BROKEN",
        "3,NONE",
        "8,NONE",
        "9,BRONZE",
        "15,BRONZE",
        "16,SILVER",
        "19,SILVER",
        "20,GOLD"
    })
    void grocery(int roll, QualityStar star) {
        check("GS", false, roll, star);
    }

    @ParameterizedTest
    @CsvSource({
        "1,NONE",
        "2,BRONZE",
        "5,BRONZE",
        "6,SILVER",
        "11,SILVER",
        "12,GOLD",
        "17,GOLD",
        "18,PRISMATIC",
        "20,PRISMATIC"
    })
    void publicMarketMorning(int roll, QualityStar star) {
        check("PB", true, roll, star);
    }

    @ParameterizedTest
    @CsvSource({
        "1,BROKEN",
        "2,NONE",
        "3,NONE",
        "4,BRONZE",
        "7,BRONZE",
        "8,SILVER",
        "13,SILVER",
        "14,GOLD",
        "19,GOLD",
        "20,PRISMATIC"
    })
    void publicMarketLater(int roll, QualityStar star) {
        check("PB", false, roll, star);
    }

    @ParameterizedTest
    @CsvSource({
        "1,NONE",
        "2,BRONZE",
        "3,BRONZE",
        "4,SILVER",
        "8,SILVER",
        "9,GOLD",
        "18,GOLD",
        "19,PRISMATIC",
        "20,PRISMATIC"
    })
    void outsourced(int roll, QualityStar star) {
        check("OS", false, roll, star);
    }
}
