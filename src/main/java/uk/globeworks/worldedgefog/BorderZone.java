package uk.globeworks.worldedgefog;

/**
 * The rectangular fog zone for a single world. Should mirror the rectangle
 * configured in ChunkyBorder for the same world (see config.yml comments).
 */
public final class BorderZone {

    private final double minX;
    private final double maxX;
    private final double minZ;
    private final double maxZ;
    private final double fadeStartDistance;
    private final double fadeFullDistance;
    private final int minViewDistance;

    public BorderZone(double minX, double maxX, double minZ, double maxZ,
                       double fadeStartDistance, double fadeFullDistance,
                       int minViewDistance) {
        this.minX = minX;
        this.maxX = maxX;
        this.minZ = minZ;
        this.maxZ = maxZ;
        this.fadeStartDistance = fadeStartDistance;
        this.fadeFullDistance = fadeFullDistance;
        this.minViewDistance = minViewDistance;
    }

    /**
     * Shortest distance from the given coordinates to any edge of this
     * rectangle. Negative values mean the point is outside the rectangle
     * (shouldn't normally happen while ChunkyBorder is enforcing the border,
     * but we clamp defensively in the caller).
     */
    public double distanceToEdge(double x, double z) {
        double distMinX = x - minX;
        double distMaxX = maxX - x;
        double distMinZ = z - minZ;
        double distMaxZ = maxZ - z;
        return Math.min(Math.min(distMinX, distMaxX), Math.min(distMinZ, distMaxZ));
    }

    /**
     * Fog factor in the range [0, 1], where 0 means "clear" and 1 means
     * "fully fogged / at the edge".
     */
    public double fogFactor(double x, double z) {
        double edgeDist = distanceToEdge(x, z);
        if (edgeDist <= fadeFullDistance) {
            return 1.0;
        }
        if (edgeDist >= fadeStartDistance) {
            return 0.0;
        }
        return (fadeStartDistance - edgeDist) / (fadeStartDistance - fadeFullDistance);
    }

    public int minViewDistance() {
        return minViewDistance;
    }

    public double fadeStartDistance() {
        return fadeStartDistance;
    }

    public double fadeFullDistance() {
        return fadeFullDistance;
    }
}
