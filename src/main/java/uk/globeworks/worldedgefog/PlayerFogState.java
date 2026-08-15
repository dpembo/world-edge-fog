package uk.globeworks.worldedgefog;

/**
 * Tracks whatever we've changed for a player so it can be cleanly restored
 * once they're back in clear air, or on plugin disable.
 */
public final class PlayerFogState {

    private final int originalViewDistance;
    private boolean viewDistanceOverridden;
    private boolean darknessApplied;
    private boolean blindnessApplied;

    public PlayerFogState(int originalViewDistance) {
        this.originalViewDistance = originalViewDistance;
    }

    public int originalViewDistance() {
        return originalViewDistance;
    }

    public boolean viewDistanceOverridden() {
        return viewDistanceOverridden;
    }

    public void setViewDistanceOverridden(boolean viewDistanceOverridden) {
        this.viewDistanceOverridden = viewDistanceOverridden;
    }

    public boolean darknessApplied() {
        return darknessApplied;
    }

    public void setDarknessApplied(boolean darknessApplied) {
        this.darknessApplied = darknessApplied;
    }

    public boolean blindnessApplied() {
        return blindnessApplied;
    }

    public void setBlindnessApplied(boolean blindnessApplied) {
        this.blindnessApplied = blindnessApplied;
    }
}
