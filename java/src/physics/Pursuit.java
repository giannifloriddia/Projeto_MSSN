package physics;

import processing.core.PVector;

public class Pursuit extends Behavior{

    public Pursuit(float weight) {
        super(weight);
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        Body bodyTarget = (Body) me.eye.preyTarget;

        if (bodyTarget == null)
            return new PVector(0, 0);

        PVector d = bodyTarget.getVel().copy().mult(me.dna.deltaTPursuit);
        PVector target = PVector.add(bodyTarget.getPos(), d);
        return PVector.sub(target, me.getPos()).normalize().mult(me.dna.maxSpeed);
    }
}
