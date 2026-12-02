package com.handana.events.daily;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.events.base.DailyEvent;
import com.handana.model.items.Decoration;

import java.util.ArrayList;
import java.util.List;

/** Low and medium durability decorations roll a d20 and may break. */
@Author(name = "TBD", date = "2026-12-01")
public class DecorationBreaks extends DailyEvent {
    public DecorationBreaks() {
        super("DecorationBreaks", "Decoration Breaks");
    }

    @Override
    public void apply(GameContext context) {
        List<Decoration> broken = new ArrayList<>();
        for (Decoration d : context.getPlan().getDecorations()) {
            if (d.rollBreak(context.getEventRoller()) && context.passesEventScale()) broken.add(d);
        }
        broken.forEach(context.getPlan()::removeDecoration);
    }

    @Override
    public boolean isGood() {
        return false;
    }
}
