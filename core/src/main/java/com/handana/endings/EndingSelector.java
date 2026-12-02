package com.handana.endings;

import com.handana.annotations.Author;
import com.handana.data.content.EndingInfo;
import com.handana.endings.rules.AmbulanceRule;
import com.handana.endings.rules.EndingRule;
import com.handana.endings.rules.LechonLangRule;
import com.handana.endings.rules.ScoreRule;
import com.handana.endings.rules.WalangFiestaRule;
import com.handana.scoring.core.ScoreResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Checks the secret endings first (in priority order), then picks the normal ending from the score.
 */
@Author(name = "TBD", date = "2026-12-01")
public class EndingSelector {
    private final Map<EndingId, EndingRule> orderedRules;

    /** Rules are checked in the order given. Depends on EndingRule only (DIP). */
    public EndingSelector(Map<EndingId, EndingRule> orderedRules) {
        this.orderedRules = new LinkedHashMap<>(orderedRules);
    }

    /** The bands from the design doc: BAD 0-39, MEH 40-64, GOOD 65-84, BEST 85-100. */
    public static EndingSelector standard() {
        return fromRanges(
                List.of(
                        new EndingInfo("BAD", 0, 39, "", ""), new EndingInfo("MEH", 40, 64, "", ""),
                        new EndingInfo("GOOD", 65, 84, "", ""),
                                new EndingInfo("BEST", 85, 100, "", "")));
    }

    /** Builds the bands from endings.json so the thresholds are data, not code. */
    public static EndingSelector fromRanges(List<EndingInfo> ranges) {
        Map<EndingId, EndingRule> rules = new LinkedHashMap<>();
        rules.put(EndingId.AMBULANCE_FIESTA, new AmbulanceRule());
        rules.put(EndingId.WALANG_FIESTA, new WalangFiestaRule());
        rules.put(EndingId.LECHON_LANG, new LechonLangRule());
        List<EndingInfo> byMinDesc = new ArrayList<>(ranges);
        byMinDesc.sort(Comparator.comparingInt(EndingInfo::min).reversed());
        double upper = Double.POSITIVE_INFINITY;
        for (EndingInfo band : byMinDesc) {
            rules.put(EndingId.valueOf(band.id()), new ScoreRule(band.min(), upper));
            upper = band.min();
        }
        return new EndingSelector(rules);
    }

    /** Returns the first ending whose rule matches. Secret endings are checked first. */
    public EndingId select(ScoreResult result) {
        for (Map.Entry<EndingId, EndingRule> e : orderedRules.entrySet()) {
            if (e.getValue().matches(result)) return e.getKey();
        }
        return EndingId.BAD;
    }
}
