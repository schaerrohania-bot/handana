package com.handana.model.plan;

import com.handana.annotations.Author;
import com.handana.engine.contracts.GameObserver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

/**
 * Required and optional tasks and their progress, read straight from the plan (design doc 1.1 /
 * 1.7).
 */
@Author(name = "TBD", date = "2026-12-01")
public class ToDoList implements GameObserver {

    public enum Task {
        PROCESSION("Contact the church", true, FiestaPlan::isChurchContacted),
        FOOD("Prepare food for everyone", true, p -> !p.getTrays().isEmpty()),
        SEATING("Chairs and tables for everyone", true, p -> p.totalSeats() > 0),
        DECORATIONS(
                "Decorate the plaza",
                false,
                p ->
                        p.getDecorations().stream()
                                .anyMatch(d -> d.isCountsAsKind() && d.getSeatCapacity() == 0)),
        ENTERTAINMENT(
                "Book entertainment",
                false,
                p ->
                        !p.getTalents().isEmpty()
                                || p.hasKind("Pabitin Materials")
                                || p.hasKind("Karaoke")),
        INVITATIONS("Invite relatives and friends", false, p -> !p.getInvitedGuests().isEmpty());

        private final String label;
        private final boolean required;
        private final Predicate<FiestaPlan> done;

        Task(String label, boolean required, Predicate<FiestaPlan> done) {
            this.label = label;
            this.required = required;
            this.done = done;
        }

        public String getLabel() {
            return label;
        }

        public boolean isRequired() {
            return required;
        }

        public boolean isDone(FiestaPlan plan) {
            return done.test(plan);
        }
    }

    private final FiestaPlan plan;
    private final List<String> history = new ArrayList<>();

    public ToDoList(FiestaPlan plan) {
        this.plan = plan;
    }

    /** Required tasks that are not done yet. */
    public List<Task> remainingRequired() {
        List<Task> out = new ArrayList<>();
        for (Task t : Task.values()) if (t.isRequired() && !t.isDone(plan)) out.add(t);
        return out;
    }

    /** Optional tasks that are not done yet. */
    public List<Task> remainingOptional() {
        List<Task> out = new ArrayList<>();
        for (Task t : Task.values()) if (!t.isRequired() && !t.isDone(plan)) out.add(t);
        return out;
    }

    public boolean isDone(Task task) {
        return task.isDone(plan);
    }

    @Override
    public void onChange(Object event) {
        if (event != null) history.add(event.toString());
    }

    public List<String> getHistory() {
        return Collections.unmodifiableList(history);
    }
}
