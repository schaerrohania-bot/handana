package com.handana.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.handana.TestData;
import com.handana.archetypes.BaseGuy;
import com.handana.archetypes.Perfectionist;
import com.handana.archetypes.Procrastinator;
import com.handana.engine.pricing.PriceCalculator;
import com.handana.engine.pricing.PriceHike;
import com.handana.engine.pricing.SurpriseDiscount;
import com.handana.engine.pricing.ViralPostSurcharge;
import com.handana.model.items.PriceCategory;

import org.junit.jupiter.api.Test;

class PricingTest {
    @Test
    void baseGuyPaysBase() {
        assertEquals(10, PriceCalculator.forArchetype(new BaseGuy()).calculate(10));
    }

    @Test
    void procrastinatorPaysThreeQuarters() {
        PriceCalculator c = PriceCalculator.forArchetype(new Procrastinator());
        assertEquals(8, c.calculate(10)); // 7.5 rounds half up
        assertEquals(5, c.calculate(7)); // 5.25
    }

    @Test
    void perfectionistPaysDoubleAndViralPostStacksToTwoPointSix() {
        PriceCalculator c = PriceCalculator.forArchetype(new Perfectionist());
        assertEquals(20, c.calculate(10));
        c.addLasting(new ViralPostSurcharge(1.3));
        assertEquals(26, c.calculate(10));
    }

    @Test
    void hikeAndDiscountApplyAndDailyOnesAreCleared() {
        PriceCalculator c = new PriceCalculator();
        c.addDaily(new PriceHike(1.2));
        assertEquals(12, c.calculate(10));
        c.clearDaily();
        assertEquals(10, c.calculate(10));
        c.addDaily(new SurpriseDiscount(0.8));
        assertEquals(8, c.calculate(10));
    }

    @Test
    void lastingModifiersSurviveClearDaily() {
        PriceCalculator c = new PriceCalculator();
        c.addLasting(new ViralPostSurcharge(1.3));
        c.clearDaily();
        assertEquals(13, c.calculate(10));
    }

    @Test
    void somethingThatCostsNeverBecomesFree() {
        PriceCalculator c = PriceCalculator.forArchetype(new Procrastinator());
        c.addDaily(new SurpriseDiscount(0.1));
        assertEquals(1, c.calculate(2));
        assertEquals(0, c.calculate(0));
    }

    @Test
    void perfectionistPaysDoubleForFoodAndDecorationsButNormalForTalent() {
        var data = TestData.get();
        PriceCalculator c = PriceCalculator.forArchetype(new Perfectionist());
        assertEquals(14, c.calculate(data.dish("Spaghetti"))); // 7 x 2
        assertEquals(16, c.calculate(data.decoration("Plastic Chair & Table Set", "D1"))); // 8 x 2
        assertEquals(10, c.calculate(data.talent("Local Artist"))); // normal
        assertEquals(25, c.calculate(data.talent("Celebrity"))); // normal
    }

    @Test
    void otherArchetypesPayTheSameForEveryKind() {
        var data = TestData.get();
        PriceCalculator base = PriceCalculator.forArchetype(new BaseGuy());
        assertEquals(10, base.calculate(data.talent("Local Artist")));
        PriceCalculator procrastinator = PriceCalculator.forArchetype(new Procrastinator());
        assertEquals(8, procrastinator.calculate(data.talent("Local Artist"))); // 7.5 rounds up
        assertEquals(5, procrastinator.calculate(data.dish("Spaghetti")));
    }

    @Test
    void categoryIsWorkedOutFromTheItem() {
        var data = TestData.get();
        assertEquals(PriceCategory.FOOD, PriceCategory.of(data.dish("Puto")));
        assertEquals(PriceCategory.TALENT, PriceCategory.of(data.talent("Celebrity")));
        assertEquals(PriceCategory.DECORATION, PriceCategory.of(data.decoration("Karaoke", "D1")));
    }
}
