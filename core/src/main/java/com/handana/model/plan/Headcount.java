package com.handana.model.plan;

import com.handana.annotations.Author;

/** Guest count (design doc 1.9). Basis for seating, food portions and satisfaction. */
@Author(name = "TBD", date = "2026-12-01")
public class Headcount {
    public static final int BASE_LOCALS = 20;
    public static final int BASE_VENDORS = 5;
    public static final int PADRE = 1;
    public static final int CELEBRITY_CROWD = 10;
    public static final int LOCAL_ARTIST_CROWD = 5;
    public static final int MAX_INVITED = 25;
    public static final int VIRAL_POST_CROWD = 15;

    /** Most guests the fiesta could ever have: used to warn about buying far more than needed. */
    public static final int MAX_POSSIBLE =
            BASE_LOCALS
                    + BASE_VENDORS
                    + MAX_INVITED
                    + PADRE
                    + CELEBRITY_CROWD
                    + LOCAL_ARTIST_CROWD
                    + VIRAL_POST_CROWD;

    /** Counts guests: locals, vendors, invited, padre and crowds. */
    public int calculate(FiestaPlan plan, boolean hasCelebrity, boolean hasLocalArtist) {
        int total = BASE_LOCALS + BASE_VENDORS;
        total += plan.getInvitedGuests().size();
        if (plan.isChurchContacted()) total += PADRE;
        if (hasCelebrity) total += CELEBRITY_CROWD;
        if (hasLocalArtist) total += LOCAL_ARTIST_CROWD;
        total += plan.getExtraCrowd();
        return total;
    }

    /** Convenience: works out the crowd bonuses from whoever is booked in the plan. */
    public int calculate(FiestaPlan plan) {
        boolean celeb = plan.getTalents().stream().anyMatch(t -> t.isCelebrity());
        boolean artist = plan.getTalents().stream().anyMatch(t -> !t.isCelebrity());
        return calculate(plan, celeb, artist);
    }
}
