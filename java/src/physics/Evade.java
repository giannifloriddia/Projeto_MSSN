package physics;

import processing.core.PVector;

public class Evade extends Behavior{
    public Evade(float weight) {
        super(weight);
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        Body bodyTarget = (Body) me.eye.preyTarget;

        if (bodyTarget == null) {
            return new PVector(0, 0);
        }

        PVector d = bodyTarget.getVel().copy().mult(me.dna.deltaTPursuit);
        PVector target = PVector.add(bodyTarget.getPos(), d);
        System.out.println("object: " + me.getClass().getName() + " evaded with vector " + target);
        return PVector.sub(me.getPos(), target).normalize().mult(me.dna.maxSpeed);
    }
}
