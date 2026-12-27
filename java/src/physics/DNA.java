package physics;

import game.GameConstants;

public class DNA {
    public float maxSpeed;
    public float maxForce;
    public float visionDistance;
    public float visionSafeDistance;
    public float visionAngle;
    public float deltaTPursuit;
    public float radiusArrive;
    public float deltaTWander;
    public float radiusWander;
    public float radiusPursuit;
    public float deltaPhiWander;
    public float biomeTolerance;
    public float weightPursuit;
    public float weightAvoid;
    public float weightSeek;
    public float weightEvade;

    public DNA() {
        //Physics
        maxSpeed = clamp(random(1f, 2f), GameConstants.MIN_SPEED, GameConstants.MAX_SPEED);
        maxForce = random(4f, 7f);
        //Vision
        visionDistance = clamp(random(1.5f, 2.5f), GameConstants.MIN_VISION_DIST, GameConstants.MAX_VISION_DIST);
        visionSafeDistance = 0.4f * visionDistance;
        visionAngle = clamp((float) Math.PI * 0.2f, GameConstants.MIN_VISION_ANGLE, GameConstants.MAX_VISION_ANGLE);
        //Pursuit
        deltaTPursuit = random(0.5f, 1f);
        radiusPursuit = random(1f, 2f);
        //Arrive
        radiusArrive = random(3, 5);
        //Wander
        deltaTWander = random(.3f, .6f);
        radiusWander = random(1f, 3f);
        deltaPhiWander = (float) Math.PI / 8;

        biomeTolerance = clamp(random(0.0f, 0.5f), GameConstants.MIN_TOLERANCE, GameConstants.MAX_TOLERANCE);

        weightPursuit = clamp(GameConstants.WEIGHT_PURSUIT, GameConstants.MIN_BEHAVIOR_WEIGHT, GameConstants.MAX_BEHAVIOR_WEIGHT);
        weightSeek = clamp(GameConstants.WEIGHT_SEEK, GameConstants.MIN_BEHAVIOR_WEIGHT, GameConstants.MAX_BEHAVIOR_WEIGHT);
        weightEvade = clamp(GameConstants.WEIGHT_EVADE, GameConstants.MIN_BEHAVIOR_WEIGHT, GameConstants.MAX_BEHAVIOR_WEIGHT);
        weightAvoid = clamp(GameConstants.WEIGHT_AVOID_OBSTACLE, GameConstants.MIN_BEHAVIOR_WEIGHT, GameConstants.MAX_BEHAVIOR_WEIGHT);

    }

    public DNA(DNA dna, boolean mutate) {
        maxSpeed = dna.maxSpeed;
        maxForce = dna.maxForce;

        visionDistance = dna.visionDistance;
        visionSafeDistance = dna.visionSafeDistance;
        visionAngle = dna.visionAngle;

        deltaTPursuit = dna.deltaTPursuit;
        radiusPursuit = dna.radiusPursuit;
        radiusArrive = dna.radiusArrive;

        deltaTWander = dna.deltaTWander;
        deltaPhiWander = dna.deltaPhiWander;
        radiusWander = dna.radiusWander;

        biomeTolerance = dna.biomeTolerance;

        weightAvoid = dna.weightAvoid;
        weightSeek = dna.weightSeek;
        weightEvade = dna.weightEvade;
        weightPursuit = dna.weightPursuit;

        if (mutate)
            mutate();
    }

    public DNA(DNA p1, DNA p2, boolean mutate) {
        maxSpeed = (Math.random() < 0.5) ? p1.maxSpeed : p2.maxSpeed;
        maxForce = (Math.random() < 0.5) ? p1.maxForce : p2.maxForce;

        visionDistance = (Math.random() < 0.5) ? p1.visionDistance : p2.visionDistance;
        visionSafeDistance = 0.4f * visionDistance;
        visionAngle = (Math.random() < 0.5) ? p1.visionAngle : p2.visionAngle;

        deltaTPursuit = (Math.random() < 0.5) ? p1.deltaTPursuit : p2.deltaTPursuit;
        radiusPursuit = (Math.random() < 0.5) ? p1.radiusPursuit : p2.radiusPursuit;
        radiusArrive = (Math.random() < 0.5) ? p1.radiusArrive : p2.radiusArrive;

        deltaTWander = (Math.random() < 0.5) ? p1.deltaTWander : p2.deltaTWander;
        deltaPhiWander = (Math.random() < 0.5) ? p1.deltaPhiWander : p2.deltaPhiWander;
        radiusWander = (Math.random() < 0.5) ? p1.radiusWander : p2.radiusWander;

        biomeTolerance = (Math.random() < 0.5) ? p1.biomeTolerance : p2.biomeTolerance;

        weightPursuit = (Math.random() < 0.5) ? p1.weightPursuit : p2.weightPursuit;
        weightSeek = (Math.random() < 0.5) ? p1.weightSeek : p2.weightSeek;
        weightEvade = (Math.random() < 0.5) ? p1.weightEvade : p2.weightEvade;
        weightAvoid = (Math.random() < 0.5) ? p1.weightAvoid : p2.weightAvoid;

        if (mutate)
            mutate();
    }

    private void mutate() {

        if (!game.GameConstants.MUTATION_ON)
            return;

        if (Math.random() < game.GameConstants.MUTATION_RATE) {
            maxSpeed += gauss(0, game.GameConstants.MUTATION_STD);
            maxSpeed = clamp(maxSpeed, game.GameConstants.MIN_SPEED, game.GameConstants.MAX_SPEED);
        }

        if (Math.random() < game.GameConstants.MUTATION_RATE) {
            visionDistance += gauss(0, game.GameConstants.MUTATION_STD);
            visionDistance = clamp(visionDistance, game.GameConstants.MIN_VISION_DIST, game.GameConstants.MAX_VISION_DIST);
            visionSafeDistance = (float) (0.4 * visionDistance);
        }

        if (Math.random() < game.GameConstants.MUTATION_RATE) {
            visionAngle += gauss(0, game.GameConstants.MUTATION_STD);
            visionAngle = clamp(visionAngle, game.GameConstants.MIN_VISION_ANGLE, game.GameConstants.MAX_VISION_ANGLE);
        }

        if (Math.random() < game.GameConstants.MUTATION_RATE) {
            biomeTolerance += gauss(0, game.GameConstants.MUTATION_STD);
            biomeTolerance = clamp(biomeTolerance, GameConstants.MIN_TOLERANCE, GameConstants.MAX_TOLERANCE);
        }

        if (Math.random() < game.GameConstants.MUTATION_RATE) {
            weightPursuit = clamp(weightPursuit * (1f + gauss(0, GameConstants.MUTATION_STD)), GameConstants.MIN_BEHAVIOR_WEIGHT, GameConstants.MAX_BEHAVIOR_WEIGHT);
        }

        if (Math.random() < game.GameConstants.MUTATION_RATE) {
            weightSeek = clamp(weightSeek * (1f + gauss(0, GameConstants.MUTATION_STD)), GameConstants.MIN_BEHAVIOR_WEIGHT, GameConstants.MAX_BEHAVIOR_WEIGHT);
        }

        if (Math.random() < game.GameConstants.MUTATION_RATE) {
            weightEvade = clamp(weightEvade * (1f + gauss(0, GameConstants.MUTATION_STD)), GameConstants.MIN_BEHAVIOR_WEIGHT, GameConstants.MAX_BEHAVIOR_WEIGHT);
        }

        if (Math.random() < game.GameConstants.MUTATION_RATE) {
            weightAvoid = clamp(weightAvoid * (1f + gauss(0, GameConstants.MUTATION_STD)), GameConstants.MIN_BEHAVIOR_WEIGHT, GameConstants.MAX_BEHAVIOR_WEIGHT);
        }
    }

    public float getEffectiveMaxSpeed() {
        return maxSpeed * (1f - GameConstants.TOLERANCE_SPEED_PENALTY * biomeTolerance);
    }

    private static float gauss(float mean, float std) {
        return (float) (mean + std * new java.util.Random().nextGaussian());
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    public float getMaxSpeed() {
        return maxSpeed;
    }

    public static float random(float min, float max) {
        return (float) (min + (max - min) * Math.random());
    }
}
