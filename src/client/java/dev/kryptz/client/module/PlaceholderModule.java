package dev.kryptz.client.module;

public final class PlaceholderModule {
    private boolean enabled;

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle() {
        enabled = !enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
