package game;

import physics.*;
import processing.core.PApplet;
import processing.core.PVector;
import tools.PopulationLogger;
import tools.SubPlot;

import java.util.ArrayList;
import java.util.List;

public class GamePopulation{

    private final List<GameObject> allObjects;
    private final List<Egg> eggsList;
    private final double[] window;
    private final boolean mutate = true;
    private final List<Body> obstaclesRats;
    private final List<Body> obstaclesVipers;
    private final List<Body> obstaclesHerons;
    private int count;
    public PopulationLogger logger;
    public long timer;

    //debug
    private boolean debugVision = false;

    public GamePopulation(PApplet p, SubPlot plt, GameTerrain terrain){

        window = plt.getWindow();
        allObjects = new ArrayList<>();
        this.count = 0;
        this.eggsList = new ArrayList<>();
        this.timer = System.currentTimeMillis();

        logger = new PopulationLogger();

        Rat exempleRat = new Rat(new PVector(p.random((float) window[0], (float) window[1]), p.random((float) window[2], (float) window[3])), GameConstants.OBJECT_MASS, GameConstants.OBJECT_SIZE, p.color(GameConstants.RAT_COLOR[0], GameConstants.RAT_COLOR[1], GameConstants.RAT_COLOR[2]), plt, p);
        Viper exempleViper = new Viper(new PVector(p.random((float) window[0], (float) window[1]), p.random((float) window[2], (float) window[3])), GameConstants.OBJECT_MASS, GameConstants.OBJECT_SIZE, p.color(GameConstants.VIPER_COLOR[0], GameConstants.VIPER_COLOR[1], GameConstants.VIPER_COLOR[2]), plt, p);
        Heron exempleHeron = new Heron(new PVector(p.random((float) window[0], (float) window[1]), p.random((float) window[2], (float) window[3])), GameConstants.OBJECT_MASS, GameConstants.OBJECT_SIZE, p.color(GameConstants.HERON_COLOR[0], GameConstants.HERON_COLOR[1], GameConstants.HERON_COLOR[2]), plt, p);

        obstaclesRats = terrain.getObstacles(exempleRat);
        obstaclesVipers = terrain.getObstacles(exempleViper);
        obstaclesHerons = terrain.getObstacles(exempleHeron);

        for (int i = 0; i < GameConstants.INIT_EACH_POPULATION; i++){
            PVector pos = new PVector(p.random((float) window[0], (float) window[1]), p.random((float) window[2], (float) window[3]));
            GamePatch patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
            while (patch.getEstado() == GameConstants.PatchType.WATER.ordinal() || patch.getEstado() == GameConstants.PatchType.OBSTACLES.ordinal() || patch.getEstado() == GameConstants.PatchType.ROCKS.ordinal()){
                pos = new PVector(p.random((float) window[0], (float) window[1]), p.random((float) window[2], (float) window[3]));
                patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
            }
            int colorScissor = p.color(GameConstants.RAT_COLOR[0], GameConstants.RAT_COLOR[1], GameConstants.RAT_COLOR[2]);
            GameObject rat = new Rat(pos, GameConstants.OBJECT_MASS, GameConstants.OBJECT_SIZE, colorScissor, plt, p);
            rat.addBehavior(new Wander(GameConstants.WEIGHT_WANDER));
            rat.addBehavior(new Evade(GameConstants.WEIGHT_EVADE));
            rat.addBehavior(new AvoidObstacle(GameConstants.WEIGHT_AVOID_OBSTACLE));
            rat.addBehavior(new AvoidObstacle(GameConstants.WEIGHT_SEEK));
            Eye eye = new Eye(rat, obstaclesRats);
            rat.setEye(eye);
            allObjects.add(rat);
        }
        for (int i = 0; i < GameConstants.INIT_EACH_POPULATION; i++){
            PVector pos = new PVector(p.random((float) window[0], (float) window[1]), p.random((float) window[2], (float) window[3]));
            GamePatch patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
            while (patch.getEstado() == GameConstants.PatchType.OBSTACLES.ordinal() || patch.getEstado() == GameConstants.PatchType.WATER.ordinal() || patch.getEstado() == GameConstants.PatchType.GRASS.ordinal()){
                pos = new PVector(p.random((float) window[0], (float) window[1]), p.random((float) window[2], (float) window[3]));
                patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
            }
            int colorRock = p.color(GameConstants.VIPER_COLOR[0], GameConstants.VIPER_COLOR[1], GameConstants.VIPER_COLOR[2]);
            GameObject viper = new Viper(pos, GameConstants.OBJECT_MASS, GameConstants.OBJECT_SIZE, colorRock, plt, p);
            viper.addBehavior(new Wander(GameConstants.WEIGHT_WANDER));
            viper.addBehavior(new Evade(GameConstants.WEIGHT_EVADE));
            viper.addBehavior(new Pursuit(GameConstants.WEIGHT_PURSUIT));
            viper.addBehavior(new AvoidObstacle(GameConstants.WEIGHT_AVOID_OBSTACLE));
            Eye eye = new Eye(viper, obstaclesVipers);
            viper.setEye(eye);
            allObjects.add(viper);
        }
        for (int i = 0; i < GameConstants.INIT_EACH_POPULATION; i++){
            PVector pos = new PVector(p.random((float) window[0], (float) window[1]), p.random((float) window[2], (float) window[3]));
            GamePatch patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
            while (patch.getEstado() == GameConstants.PatchType.OBSTACLES.ordinal() || patch.getEstado() == GameConstants.PatchType.ROCKS.ordinal() || patch.getEstado() == GameConstants.PatchType.GRASS.ordinal()){
                pos = new PVector(p.random((float) window[0], (float) window[1]), p.random((float) window[2], (float) window[3]));
                patch = (GamePatch) terrain.world2Cell(pos.x, pos.y);
            }
            int colorPaper = p.color(GameConstants.HERON_COLOR[0], GameConstants.HERON_COLOR[1], GameConstants.HERON_COLOR[2]);
            GameObject heron = new Heron(pos, GameConstants.OBJECT_MASS, GameConstants.OBJECT_SIZE, colorPaper, plt, p);
            heron.addBehavior(new Wander(GameConstants.WEIGHT_WANDER));
            heron.addBehavior(new Pursuit(GameConstants.WEIGHT_PURSUIT));
            heron.addBehavior(new AvoidObstacle(GameConstants.WEIGHT_AVOID_OBSTACLE));
            Eye eye = new Eye(heron, obstaclesHerons);
            heron.setEye(eye);
            allObjects.add(heron);
        }

    }

    public void update(float dt, GameTerrain terrain, PApplet p, SubPlot plt){
        logger.logPopulation(getNumVipers(), getNumHeron(), getNumRats());
        reproduce(dt, p, plt, terrain);
        move(dt);
        eat(terrain);
        if (GameConstants.DAMAGE_ON)
            energy_consumption(dt, terrain);
        die();
    }

    public void reproduce(float dt, PApplet p, SubPlot plt, GameTerrain terrain) {
        ArrayList<GameObject> newObjects = new ArrayList<>();

        for (GameObject a : allObjects) {
            a.updateCoolDown(dt);
            if (!(a.getPatch(terrain).getEstado() == GameConstants.PatchType.WATER.ordinal()
                    ||  a.getPatch(terrain).getEstado() == GameConstants.PatchType.OBSTACLES.ordinal())) {
                if (a instanceof Rat || a instanceof Viper) {
                    if (allObjects.size() + newObjects.size() < GameConstants.MAX_NUM_OBJECTS){
                        IReproduceable child = a.reproduce(dt, p, plt);
                        if (child instanceof GameObject go) {
                            newObjects.add(go);
                        }
                    }
                } else if (a instanceof Heron) {
                    if (eggsList.size() < GameConstants.MAX_NUM_EGGS) {
                        IReproduceable child = a.reproduce(dt, p, plt);
                        if (child instanceof Egg egg) {
                            eggsList.add(egg);
                        }
                    }
                }
            }
        }

        allObjects.addAll(newObjects);
        hatchEgg(dt, p, plt);
    }

    public void hatchEgg(float dt, PApplet p, SubPlot plt) {
        eggsList.removeIf(Egg::getHasHatched);

        for (Egg egg : eggsList) {
            if (allObjects.size() >= GameConstants.MAX_NUM_OBJECTS)
                break;

            IReproduceable heron = egg.reproduce(dt, p, plt);
            if (heron instanceof GameObject go) {
                allObjects.add(go);
            }
        }
    }

    private void move(float dt) {
        List<Body> herons = new ArrayList<>();
        List<Body> vipers = new ArrayList<>();
        List<Body> rats   = new ArrayList<>();

        for (GameObject o : allObjects) {
            if (o instanceof Heron) herons.add(o);
            else if (o instanceof Viper) vipers.add(o);
            else if (o instanceof Rat) rats.add(o);
        }

        for (GameObject o : allObjects) {
            Eye eye = o.getEye();
            switch (o) {
                case Heron heron -> eye.setPreyTarget(eye.findClosestInSight(vipers, false));
                case Viper viper -> {
                    eye.setPreyTarget(eye.findClosestInSight(rats, false));
                    eye.setPredatorTarget(eye.findClosestInSight(herons, true));
                }
                case Rat rat -> {
                    eye.setPreyTarget(eye.findClosestInSight(eggsList, false));
                    eye.setPredatorTarget(eye.findClosestInSight(vipers, true));
                }
                default -> {
                }
            }
            o.applyBehaviors(dt);
        }
    }

    private void eat(GameTerrain terrain){
        for (GameObject o : allObjects)
            if (o instanceof Rat)
                o.eat(terrain);
    }

    private void energy_consumption(float dt, GameTerrain terrain){
        for (GameObject o : allObjects)
            o.energy_consuption(dt, terrain);
    }

    private void die(){
        for (int i = allObjects.size()-1; i>= 0; i--){
            GameObject o = allObjects.get(i);
            if (o.die()){
                allObjects.remove(o);
            }
        }
        for (int i = eggsList.size()-1; i>= 0; i--){
            Egg egg = eggsList.get(i);
            if (egg.getHasHatched())
                eggsList.remove(egg);
        }
    }

    public void display(PApplet p, SubPlot plt){
        for (GameObject o : allObjects)
            o.display(p, plt);
        for (Egg egg : eggsList)
            egg.display(p, plt);
        if (debugVision) {
            for (GameObject o : allObjects) {
                o.getEye().displayTargets(p, plt);
                // o.getEye().display(p, plt); // opcional: mostra também os cones de visão
            }
        }
    }

    public int getNumObjects() {
        return allObjects.size();
    }

    public float getMeanMaxSpeed(){
        float sum = 0;
        for (GameObject o : allObjects)
            sum += o.getDna().maxSpeed;
        return sum/allObjects.size();
    }

    public float getStdMaxSpeed(){
        float mean = getMeanMaxSpeed();
        float sum = 0;
        for (GameObject o : allObjects)
            sum += Math.pow(o.getDna().maxSpeed - mean, 2);
        return (float) Math.sqrt(sum/allObjects.size());
    }

    public float[] getMeanWeights(){
        float[] sums = new float[2];
        for (GameObject o : allObjects){
            sums[0] += o.getBehaviors().get(0).getWeight();
            sums[1] += o.getBehaviors().get(1).getWeight();
        }
        sums[0] /= allObjects.size();
        sums[1] /= allObjects.size();

        return sums;
    }

    public void objectColisions(GameTerrain terrain){
        WinnerAndType wins;
        for (int i = 0; i < allObjects.size(); i++){
            GameObject o1 = allObjects.get(i);
            for (int j = i+1; j< allObjects.size(); j++){
                GameObject o2 = allObjects.get(j);
                if (o1.getPatch(terrain)==o2.getPatch(terrain)){
                    wins = winner(o1,o2);
                    if (wins != null) {
                        if (wins.winner() == o1){
                            allObjects.remove(o2);
                            o1.changeEnergy(wins.cost());
                        } else if (wins.winner() == o2) {
                            allObjects.remove(o1);
                            o2.changeEnergy(wins.cost());
                            i--;
                        }
                        break;
                    }
                }
            }
        }
        for (GameObject o : allObjects) {
            if (o instanceof Rat) {
                for (int k = eggsList.size() - 1; k >= 0; k--) {
                    Egg egg = eggsList.get(k);
                    if (o.getPatch(terrain) == egg.getPatch(terrain)) {
                        wins = winner(o, egg);
                        if (wins != null) {
                            o.changeEnergy(wins.cost());
                            eggsList.remove(k);
                        }
                    }
                }
            }
        }
    }

    private WinnerAndType winner(IReproduceable o1, IReproduceable o2){
        if (o1 instanceof Heron){
            if (o2 instanceof Viper) {
                return new WinnerAndType(o1, GameConstants.ENERGY_EAT_VIPER);
            }
        } else if (o1 instanceof Rat) {
            if (o2 instanceof Viper) {
                return new WinnerAndType(o2, GameConstants.ENERGY_EAT_RAT);
            } else if (o2 instanceof Egg) {
                return new WinnerAndType(o1, GameConstants.ENERGY_EAT_EGG);
            }
        } else if (o1 instanceof Viper){
            if(o2 instanceof Rat){
                return new WinnerAndType(o1, GameConstants.ENERGY_EAT_RAT);
            } else if (o2 instanceof Heron) {
                return new WinnerAndType(o2, GameConstants.ENERGY_EAT_VIPER);
            }
        } else if (o1 instanceof Egg) {
            if (o2 instanceof Rat) {
                return new WinnerAndType(o2, GameConstants.ENERGY_EAT_EGG);
            }
        }
        return null;
    }

    public GameObject checkFinalWinner() {
        if (allObjects.isEmpty()) {
            return null;
        }

        GameObject firstObject = allObjects.getFirst();
        for (GameObject obj : allObjects) {
            if (!obj.getClass().equals(firstObject.getClass())) {
                return null;
            }
        }

        return firstObject;
    }

    public int getNumVipers(){
        int num = 0;
        for (GameObject o : allObjects){
            if (o instanceof Viper)
                num++;
        }
        return num;
    }

    public int getNumRats(){
        int num = 0;
        for (GameObject o : allObjects){
            if (o instanceof Rat)
                num++;
        }
        return num;
    }

    public int getNumHeron(){
        int num = 0;
        for (GameObject o : allObjects){
            if (o instanceof Heron)
                num++;
        }
        return num;
    }

    public void printInfo(PApplet p){

        if (checkFinalWinner() == null && count == 0) {
            System.out.println("Numero de Animais: " + getNumObjects());
            System.out.println("Numero de Passaros: " + getNumHeron());
            System.out.println("Numero de Cobras: " + getNumVipers());
            System.out.println("Numero de Ratos: " + getNumRats());
            System.out.println("-------------------------------------------------");
        } else if (count == 0) {
            System.out.println("Vencedor final: " + checkPlayerWinner() + " (" + checkFinalWinner().getClass().getSimpleName() + ")");
            logger.exportToCSV("population_log.csv");
            logger.printLog();
            count++;
        } else {
            alertWinner(p);
        }

    }

    private String checkPlayerWinner(){
        String vencedor = "";
        if (checkFinalWinner() instanceof Heron)
            vencedor = "Passaros";
        else if (checkFinalWinner() instanceof Viper)
            vencedor = "Cobras";
        else if (checkFinalWinner() instanceof Rat)
            vencedor = "Ratos";

        if (vencedor.equals(GameConstants.Player1))
            return "Player1";
        else if (vencedor.equals(GameConstants.Player2))
            return "Player2";
        else
            return "Empate";
    }

    public void alertWinner(PApplet p){
        p.pushStyle();
        p.fill(255.0F, 0.0F, 0.0F);
        p.textSize(24.0F);
        p.textAlign(3, 3);
        p.text("Vencedor final: " + checkPlayerWinner() + " (" + checkFinalWinner().getClass().getSimpleName() + ")", (float)p.width / 2.0F, (float)p.height / 2.0F);
        p.popStyle();
    }

    public void toggleDebugVision() {
        debugVision = !debugVision;
    }

}
