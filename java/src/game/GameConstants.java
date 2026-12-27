package game;
public class GameConstants {
    //World
    public final static double[] WINDOW = {0, 10, 0, 10};

    //Terrain
    public static int NROWS = 60, NCOLS = 75;
    public static int radius = 2;

    public enum PatchType{
        WATER, OBSTACLES, FERTILE, GRASS, ROCKS, UNFERTILE
    }

    public final static double[] PATCH_TYPE_PROB = {0.19f, 0.15f, 0f, 0.23f, 0.195f, 0.235f};
    public final static int NSTATES = PatchType.values().length;
    public static int[][] TERRAIN_COLORS = {
            {37, 109, 123}, {0, 0, 0}, {169, 156, 149}, {86, 125, 70}, {128,128,128},{169, 156, 149}
    };
    public final static float[] REGENERATION_TIME = {20f, 60f}; //seconds

    //Game Population
    public static float OBJECT_SIZE = .2f;
    public static float OBJECT_MASS = 1f;
    public static int INIT_HERON_POPULATION = 15;
    public static int INIT_VIPER_POPULATION = 15;
    public static int INIT_RAT_POPULATION = 15;
    public static float INIT_OBJECT_ENERGY = 500f;
    public static int MAX_NUM_OBJECTS = 250;
    public static int[] VIPER_COLOR = {46, 46, 46};
    public static int[] HERON_COLOR = {244, 243, 239};
    public static int[] RAT_COLOR = {205, 92, 92};

    public static long TIME_TO_HATCH = 5000;

    //Mutação e limites do Genoma
    // Mutation (configuráveis na GUI)
    public static boolean MUTATION_ON = true;
    public static float MUTATION_RATE = 0.3f;          // probabilidade por gene (0..1)
    public static float MUTATION_STD  = 0.15f;         // desvio padrão Gaussiano (sigma)
    // Limites (clamping) dos traits evolutivos
    public static float MIN_SPEED = 0.5f,              MAX_SPEED = 4.0f;
    public static float MIN_VISION_DIST = 0.6f,        MAX_VISION_DIST = 4.0f;
    public static float MIN_VISION_ANGLE = (float) (Math.PI * 0.1);
    public static float MAX_VISION_ANGLE = (float) (Math.PI * 0.5);
    public final static float MIN_TOLERANCE = 0.0f,    MAX_TOLERANCE = 1.0f;
    public static float TOLERANCE_SPEED_PENALTY = 0.35f; // alpha: trade-off tolerância vs velocidade

    //Metabolismo/Tradeoffs/Terrenos
    //Dano Ambiente
    public static boolean DAMAGE_ON = true;
    //TradeOffs metabolismo
    public static float BASE_METABOLIC_COST  = 2.0f;   // gasto basal/seg
    public static float SPEED_ENERGY_WEIGHT  = 1.5f;   // w_v: custo * v_max^2
    public static float VISION_ENERGY_WEIGHT = 1.0f;   // w_s: custo * r_sense
    // Efeitos do terreno (por segundo)
    public static float HERON_WATER_DRAIN       = 8.0f;
    public static float VIPER_GRASS_DRAIN       = 6.0f;
    public static float VIPER_ROCK_BASKING_GAIN = 10.0f;
    public static float VIPER_BASKING_CAP       = 450.0f;
    public static float RAT_ROCK_DRAIN          = 6.0f;
    public static float HAZARD_NONLETHAL_DRAIN  = 60.0f;

    //Alimentação, Predação e Reprodução
    // Ganhos de energia por alimentação / predação
    public static float ENERGY_EAT_GRASS = 25f;
    public static float ENERGY_EAT_EGG   = 120f; // Rat saqueia ninho
    public static float ENERGY_EAT_RAT   = 150f; // Viper caça Rat
    public static float ENERGY_EAT_VIPER = 180f; // Heron caça Viper
    // Reprodução baseada em energia
    public static float MAX_OBJECT_ENERGY      = 900f;
    public static float REPRO_ENERGY_THRESHOLD = 650f;
    public static float REPRO_ENERGY_COST      = 250f;
    public static float REPRO_COOLDOWN         = 5.0f;
    public static int   MAX_NUM_EGGS           = 80;
    public static float PROB_LAY_EGG           = 0.3f;


    //Comportamentos
    // Steering weights
    public static float WEIGHT_WANDER         = 1.0f;
    public static float WEIGHT_PURSUIT        = 8.0f;
    public static float WEIGHT_SEEK           = 6.0f;  // Rat -> Egg / Grass
    public static float WEIGHT_EVADE          = 15.0f; // prioridade > perseguir
    public static float WEIGHT_AVOID_OBSTACLE = 50.0f; // prioridade máxima

    public static float MIN_BEHAVIOR_WEIGHT = 0.5f;
    public static float MAX_BEHAVIOR_WEIGHT = 100f;

    public static float MATING_RADIUS = 2;
    public static boolean CROSSOVER = true;

    // Velocidade da simulação (0 = Pausa, 1 = 1x, 2 = 2x, 4 = 4x, 8 = 8x)
    public static int SIM_SPEED = 1;
}
