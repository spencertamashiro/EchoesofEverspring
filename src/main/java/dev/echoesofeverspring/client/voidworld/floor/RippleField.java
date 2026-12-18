package dev.echoesofeverspring.client.voidworld.floor;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.List;

/**
 * Rings spreading on the water where things walk, land or stand. Pure bookkeeping, fed once a tick with whatever is
 * touching the water; rendering reads {@link #rings()}. Bounded: at most {@link #MAX_RINGS} live, the oldest dropped
 * first, and per-entity state is forgotten as soon as an entity stops being reported.
 */
public final class RippleField {
    public static final int MAX_RINGS = 160;
    /** A ring lives this long; ripple.png has {@link #FRAMES} frames, each shown LIFETIME / FRAMES ticks. */
    public static final int LIFETIME = 24;
    public static final int FRAMES = 8;
    /** Feet within this height of the surface count as touching it. */
    public static final double CONTACT = 0.1;
    /** Feet higher than this, then touching, count as a landing. */
    public static final double LANDING_DROP = 0.5;
    /** Walking leaves a ring every this many blocks (times the entity's width, if wider than a block). */
    public static final double STRIDE = 1.15;
    /** Standing still sends out a slow ring at about this interval. */
    public static final int IDLE_INTERVAL = 70;

    /** One thing near the water this tick. {@code height} is the feet's height above the surface. */
    public record Contact(int id, double x, double z, double height, double width) {}

    public record Ring(double x, double z, float scale, long born) {
        /** Frame of ripple.png at this moment, or -1 once the ring is gone. */
        public int frame(long gameTime, float partialTick) {
            double age = gameTime - born + partialTick;
            if (age < 0 || age >= LIFETIME) return -1;
            return (int) (age * FRAMES / LIFETIME);
        }
    }

    private static final class Track {
        double lastX, lastZ, lastHeight;
        long lastRing;
    }

    private final Deque<Ring> rings = new ArrayDeque<>();
    private final Int2ObjectMap<Track> tracks = new Int2ObjectOpenHashMap<>();

    public void tick(long gameTime, Collection<Contact> contacts) {
        while (!rings.isEmpty() && gameTime - rings.peekFirst().born() >= LIFETIME) rings.removeFirst();
        IntSet seen = new IntOpenHashSet();
        for (Contact c : contacts) {
            seen.add(c.id());
            Track t = tracks.get(c.id());
            boolean touching = c.height() <= CONTACT && c.height() >= -CONTACT;
            float scale = (float) Math.max(0.6, Math.min(6.0, c.width() * 0.9));
            if (t == null) {
                t = new Track();
                t.lastX = c.x();
                t.lastZ = c.z();
                t.lastHeight = c.height();
                t.lastRing = gameTime - Math.floorMod(c.id() * 31, IDLE_INTERVAL);
                tracks.put(c.id(), t);
            } else if (touching) {
                double stride = STRIDE * Math.max(1.0, c.width());
                double dx = c.x() - t.lastX, dz = c.z() - t.lastZ;
                if (t.lastHeight > LANDING_DROP) {
                    add(c.x(), c.z(), scale * 1.6F, gameTime);
                    add(c.x(), c.z(), scale * 0.9F, gameTime + 4);
                    t.lastRing = gameTime;
                    t.lastX = c.x();
                    t.lastZ = c.z();
                } else if (dx * dx + dz * dz >= stride * stride) {
                    add(c.x(), c.z(), scale, gameTime);
                    t.lastRing = gameTime;
                    t.lastX = c.x();
                    t.lastZ = c.z();
                } else if (gameTime - t.lastRing >= IDLE_INTERVAL) {
                    add(c.x(), c.z(), scale * 0.7F, gameTime);
                    t.lastRing = gameTime;
                }
            } else {
                // Off the water: forget the stride, so the next touch starts fresh.
                t.lastX = c.x();
                t.lastZ = c.z();
            }
            t.lastHeight = c.height();
        }
        tracks.keySet().retainAll(seen);
    }

    private void add(double x, double z, float scale, long born) {
        if (rings.size() >= MAX_RINGS) rings.removeFirst();
        rings.addLast(new Ring(x, z, scale, born));
    }

    public List<Ring> rings() {
        return new ArrayList<>(rings);
    }

    public int trackedEntities() {
        return tracks.size();
    }

    public void clear() {
        rings.clear();
        tracks.clear();
    }
}
