package physics;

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

    public DNA() {
        //Physics
        maxSpeed = random(1f,2f);
        maxForce = random(4f,7f);
        //Vision
        visionDistance = random(1.5f,2.5f);
        visionSafeDistance = (float) (0.4*visionDistance);
        visionAngle = (float) Math.PI * 0.2f;
        //Pursuit
        deltaTPursuit = random(0.5f,1f);
        radiusPursuit = random(1f,2f);
        //Arrive
        radiusArrive = random(3,5);
        //Wander
        deltaTWander = random(.3f,.6f);
        radiusWander = random(1f,3f);
        deltaPhiWander = (float)Math.PI/8;

    }

    public DNA(DNA dna, boolean mutate){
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

        if (mutate)
            mutate();
    }

    private void mutate() {

        if (!game.GameConstants.MUTATION_ON)
            return;

        // maxSpeed: mutação Gaussiana limitada por MIN/MAX_SPEED
        if (Math.random() < game.GameConstants.MUTATION_RATE) {
            maxSpeed += gauss(0, game.GameConstants.MUTATION_STD);
            maxSpeed = clamp(maxSpeed, game.GameConstants.MIN_SPEED, game.GameConstants.MAX_SPEED);
        }

        // visionDistance: mutação Gaussiana limitada por MIN/MAX_VISION_DIST
        if (Math.random() < game.GameConstants.MUTATION_RATE) {
            visionDistance += gauss(0, game.GameConstants.MUTATION_STD);
            visionDistance = clamp(visionDistance, game.GameConstants.MIN_VISION_DIST, game.GameConstants.MAX_VISION_DIST);
            visionSafeDistance = (float) (0.4 * visionDistance);
        }

        // visionAngle: mutação Gaussiana limitada por MIN/MAX_VISION_ANGLE
        if (Math.random() < game.GameConstants.MUTATION_RATE) {
            visionAngle += gauss(0, game.GameConstants.MUTATION_STD);
            visionAngle = clamp(visionAngle, game.GameConstants.MIN_VISION_ANGLE, game.GameConstants.MAX_VISION_ANGLE);
        }
    }

    private static float gauss(float mean, float std) {
        return (float) (mean + std * new java.util.Random().nextGaussian());
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    public float getMaxSpeed(){
        return maxSpeed;
    }

    public static float random(float min, float max) {
        return (float) (min + (max-min)*Math.random());
    }
}
