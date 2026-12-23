package physics;

import processing.core.PVector;

public class Seek extends Behavior{
    public Seek(float weight) {
        super(weight);
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        Body bodyTarget = (Body) me.eye.preyTarget;

        if (bodyTarget == null)
            return new PVector(0, 0);

        return PVector.sub(bodyTarget.getPos(), me.getPos()).normalize().mult(me.dna.maxSpeed);
    }
}
