package com.autopilot.service.deployment.runtime.lifecycle;

import java.util.List;
import java.util.ArrayList;

public class RuntimeTransitionTimeline {
    private List<Transition> transitions;

    public RuntimeTransitionTimeline() {
        this.transitions = new ArrayList<>();
    }

    public RuntimeTransitionTimeline(List<Transition> transitions) {
        this.transitions = transitions != null ? transitions : new ArrayList<>();
    }

    public List<Transition> getTransitions() { return transitions; }
    public void setTransitions(List<Transition> transitions) { this.transitions = transitions; }

    public void recordTransition(ApplicationRuntimeState from, ApplicationRuntimeState to, long durationMs) {
        transitions.add(new Transition(from, to, durationMs, System.currentTimeMillis()));
    }

    public static class Transition {
        private final ApplicationRuntimeState from;
        private final ApplicationRuntimeState to;
        private final long durationMs;
        private final long timestamp;

        public Transition(ApplicationRuntimeState from, ApplicationRuntimeState to, long durationMs, long timestamp) {
            this.from = from;
            this.to = to;
            this.durationMs = durationMs;
            this.timestamp = timestamp;
        }

        public ApplicationRuntimeState getFrom() { return from; }
        public ApplicationRuntimeState getTo() { return to; }
        public long getDurationMs() { return durationMs; }
        public long getTimestamp() { return timestamp; }
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private List<Transition> transitions = new ArrayList<>();

        public Builder transitions(List<Transition> transitions) { this.transitions = transitions; return this; }

        public RuntimeTransitionTimeline build() {
            return new RuntimeTransitionTimeline(transitions);
        }
    }
}
