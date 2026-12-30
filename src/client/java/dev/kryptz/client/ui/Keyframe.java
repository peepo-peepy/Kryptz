package dev.kryptz.client.ui;

public final class Keyframe {
    private final long startNanos;
    private final long durationNanos;
    private final double from;
    private final double to;

    public Keyframe(double from, double to, long durationMillis) {
        this.from = from;
        this.to = to;
        this.durationNanos = durationMillis * 1_000_000L;
        this.startNanos = System.nanoTime();
    }

    public double value() {
        double progress = Math.min(1.0, (double) (System.nanoTime() - startNanos) / durationNanos);
        double eased = 1.0 - Math.pow(1.0 - progress, 3.0);
        return from + (to - from) * eased;
    }

    public boolean finished() {
        return System.nanoTime() - startNanos >= durationNanos;
    }
}
