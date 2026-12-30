package dev.got2bekidden.pvparena.core;

import java.util.ArrayList;
import java.util.List;

/** Compact event replay. Game adapter supplies events and interprets them during playback. */
public final class ReplayRecorder {
    public record Event(long tick, String type, String actor, String data) {}
    private final List<Event> events = new ArrayList<>();
    private boolean recording;

    public void start() { events.clear(); recording = true; }
    public void record(long tick, String type, String actor, String data) {
        if (recording) events.add(new Event(tick, type, actor, data));
    }
    public List<Event> stop() { recording = false; return List.copyOf(events); }
    public List<Event> snapshot() { return List.copyOf(events); }
    public boolean isRecording() { return recording; }
}
