package com.handana.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.archetypes.Archetype;
import com.handana.archetypes.BaseGuy;
import com.handana.archetypes.Idgaf;
import com.handana.archetypes.Perfectionist;
import com.handana.engine.core.EventManager;
import com.handana.engine.core.GameContext;
import com.handana.engine.dice.FixedRoller;
import com.handana.events.daily.DecorationBreaks;
import com.handana.events.daily.PowerOutage;
import com.handana.events.daily.PriceHike;
import com.handana.events.daily.RandomDonation;
import com.handana.events.daily.SurpriseDiscount;
import com.handana.events.daily.TalentCancels;
import com.handana.events.guaranteed.Bagyo;
import com.handana.events.guaranteed.ElectionTakeover;
import com.handana.events.guaranteed.ViralPost;
import com.handana.model.items.Decoration;
import com.handana.model.player.Player;

import org.junit.jupiter.api.Test;

class EventsTest {
    private GameContext ctx(Archetype a, int roll) {
        GameContext c = GameContext.create(TestData.get(), new Player("T", a));
        c.useRoller(new FixedRoller(roll));
        c.getScheduler().startDay(c.getPlayer(), new FixedRoller(3));
        return c;
    }

    private Decoration deco(String name, String store) {
        return TestData.get().decoration(name, store);
    }

    // ---- Bagyo
    // --------------------------------------------------------------------------------------------
    @Test
    void bagyoBreakageFollowsDurabilityTiers() {
        GameContext c =
                ctx(new BaseGuy(), 12); // 12: breaks LOW (1-12), not MEDIUM (1-6), never HIGH
        c.getPlan().addDecoration(deco("Paper Banderitas", "D1")); // LOW
        c.getPlan().addDecoration(deco("String and Stage Lights", "D1")); // MEDIUM
        c.getPlan().addDecoration(deco("Cloth Banderitas", "D2")); // HIGH
        new Bagyo().run(c);
        assertEquals(2, c.getPlan().getDecorations().size());
        assertFalse(c.getPlan().hasKind("Paper Banderitas"));
        assertTrue(c.getPlan().hasKind("String and Stage Lights"));
    }

    @Test
    void bagyoMediumBreaksOnSix() {
        GameContext c = ctx(new BaseGuy(), 6);
        c.getPlan().addDecoration(deco("String and Stage Lights", "D1"));
        new Bagyo().run(c);
        assertTrue(c.getPlan().getDecorations().isEmpty());
    }

    @Test
    void canopySkipsTheBagyoRollButFreshFlowersAreStillLost() {
        GameContext c = ctx(new BaseGuy(), 1);
        c.getPlan().addDecoration(deco("Canopy Tent", "D2"));
        c.getPlan().addDecoration(deco("Paper Banderitas", "D1"));
        c.getPlan().addDecoration(deco("Fresh Flowers & Sampaguita Garlands", "D2"));
        new Bagyo().run(c);
        assertTrue(c.getPlan().hasKind("Paper Banderitas"));
        assertFalse(c.getPlan().hasKind("Fresh Flowers & Sampaguita Garlands"));
    }

    @Test
    void bagyoCostsTwentyApTomorrowAndClosesTheMarket() {
        GameContext c = ctx(new BaseGuy(), 20);
        new Bagyo().run(c);
        assertEquals(30, c.getScheduler().startDay(c.getPlayer(), new FixedRoller(3)));
        assertFalse(
                c.getWorld().getPublicMarket().isAvailable(com.handana.engine.time.Phase.MORNING));
        c.getWorld().startNewDay();
        assertFalse(
                c.getWorld().getPublicMarket().isAvailable(com.handana.engine.time.Phase.MORNING));
    }

    // ---- daily
    // ---------------------------------------------------------------------------------------------
    @Test
    void decorationBreaksUsesTheDailyTiers() {
        GameContext c = ctx(new BaseGuy(), 8); // 8 breaks LOW (1-10) and MEDIUM (6-10)
        c.getPlan().addDecoration(deco("Paper Banderitas", "D1"));
        c.getPlan().addDecoration(deco("String and Stage Lights", "D1"));
        new DecorationBreaks().run(c);
        assertTrue(c.getPlan().getDecorations().isEmpty());
        GameContext c2 = ctx(new BaseGuy(), 3); // 3 breaks LOW only
        c2.getPlan().addDecoration(deco("Paper Banderitas", "D1"));
        c2.getPlan().addDecoration(deco("String and Stage Lights", "D1"));
        new DecorationBreaks().run(c2);
        assertEquals(1, c2.getPlan().getDecorations().size());
    }

    @Test
    void powerOutageCutsTheDay() throws Exception {
        GameContext c = ctx(new BaseGuy(), 1);
        new PowerOutage().run(c);
        c.getPlayer().spendAp(40);
        assertTrue(c.getScheduler().isDayOver(c.getPlayer()));
    }

    @Test
    void priceEventsAreScaledForIdgaf() {
        GameContext normal = ctx(new BaseGuy(), 1);
        new PriceHike(1.2).run(normal);
        assertEquals(12, normal.getPriceCalculator().calculate(10));

        GameContext idgaf = ctx(new Idgaf(), 1);
        new PriceHike(1.2).run(idgaf); // bad event halved: +10%
        assertEquals(11, idgaf.getPriceCalculator().calculate(10));

        GameContext idgafGood = ctx(new Idgaf(), 1);
        new SurpriseDiscount(0.8).run(idgafGood); // good event doubled: -40%
        assertEquals(6, idgafGood.getPriceCalculator().calculate(10));
    }

    @Test
    void donationIsDiceTimesThreeAndDoubledForIdgaf() {
        GameContext c = ctx(new BaseGuy(), 10);
        new RandomDonation(20, 3).run(c);
        assertEquals(80, c.getPlayer().getAp());
        GameContext i = ctx(new Idgaf(), 10);
        new RandomDonation(20, 3).run(i);
        assertEquals(50 + 60, i.getPlayer().getAp());
    }

    @Test
    void idgafBadEventsOnlyHappenHalfTheTime() {
        GameContext lucky = ctx(new Idgaf(), 100); // roll 100 > 50: the halved effect is skipped
        lucky.getPlan().addTalent(TestData.get().talent("Celebrity"));
        new TalentCancels().run(lucky);
        assertEquals(1, lucky.getPlan().getTalents().size());
        GameContext unlucky = ctx(new Idgaf(), 1);
        unlucky.getPlan().addTalent(TestData.get().talent("Celebrity"));
        new TalentCancels().run(unlucky);
        assertTrue(unlucky.getPlan().getTalents().isEmpty());
    }

    // ---- guaranteed
    // ------------------------------------------------------------------------------------------
    @Test
    void viralPostAddsVisitorsPricesAndCancelRisk() {
        GameContext c = ctx(new BaseGuy(), 1);
        new ViralPost(15, 1.3).run(c);
        assertEquals(15, c.getPlan().getExtraCrowd());
        assertEquals(13, c.getPriceCalculator().calculate(10));
        assertTrue(c.isTalentCancelRisk());
    }

    @Test
    void electionNeutralGivesFiveAndCandidatesCostSix() {
        GameContext c = ctx(new BaseGuy(), 1);
        ElectionTakeover e = new ElectionTakeover(-6, 5);
        e.run(c);
        assertEquals(5, c.getStoryPoints());
        e.setChoice(ElectionTakeover.Choice.CANDIDATE_A);
        e.run(c);
        assertEquals(-1, c.getStoryPoints());
    }

    @Test
    void guaranteedEventHappensOnTheMiddleDayOnly() {
        var data = TestData.get();
        EventManager m = new EventManager(30);
        data.getGuaranteedEvents().forEach(m::registerGuaranteed);
        data.getDailyEvents().forEach(m::registerDaily);
        assertEquals(4, EventManager.guaranteedDay(7));
        assertEquals(3, EventManager.guaranteedDay(5));
        assertEquals(4, EventManager.guaranteedDay(8));
        assertTrue(
                m.rollDayEvent(4, 7, new FixedRoller(1)).get()
                        instanceof com.handana.events.base.GuaranteedEvent);
        assertTrue(
                m.rollDayEvent(2, 7, new FixedRoller(1)).get()
                        instanceof com.handana.events.base.DailyEvent);
        assertTrue(m.rollDayEvent(2, 7, new FixedRoller(31)).isEmpty()); // 31 > 30%
        assertTrue(m.rollDayEvent(2, 7, new FixedRoller(30)).isPresent()); // boundary
    }

    @Test
    void viralPostRaisesPerformerFeesByThirtyPercentToo() {
        var data = TestData.get();
        GameContext c = ctx(new BaseGuy(), 1);
        assertEquals(10, c.getPriceCalculator().calculate(data.talent("Local Artist")));
        new ViralPost(15, 1.3).run(c);
        assertEquals(13, c.getPriceCalculator().calculate(data.talent("Local Artist"))); // 10 x 1.3
        assertEquals(
                33, c.getPriceCalculator().calculate(data.talent("Celebrity"))); // 32.5 rounds up
    }

    @Test
    void perfectionistTalentOnlyPaysTheViralPostRise() {
        var data = TestData.get();
        GameContext c = ctx(new Perfectionist(), 1);
        new ViralPost(15, 1.3).run(c);
        assertEquals(13, c.getPriceCalculator().calculate(data.talent("Local Artist"))); // no 2x
        assertEquals(
                31, c.getPriceCalculator().calculate(data.dish("Pork Barbeque"))); // 12 x 2 x 1.3
    }
}
