public abstract class Unit {

    private final String name;
    private int hp;
    private int attack;
    private int defense;
    private int speed;
    private final String ability;

    /**
     * Creates combat unit with starting stats/ability
     *
     * @param name    unit's name
     * @param hp      starting HP
     * @param attack  starting attack value
     * @param defense starting defense value
     * @param speed   starting speed value
     * @param ability name of unit's ability
     */
    protected Unit(String name, int hp, int attack, int defense,
                   int speed, String ability) {

        if (hp < 0 || attack < 0 || defense < 0 || speed < 0) {
            throw new IllegalArgumentException(
                    "Unit statistics cannot be negative.");
        }

        this.name = name;
        this.hp = hp;
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
        this.ability = ability;
    }

    public String getName() {
        return name;
    }

    public int getHP() {
        return hp;
    }

    public int getAttack() {
        return attack;
    }

    public int getDefense() {
        return defense;
    }

    public int getSpeed() {
        return speed;
    }

    public String getAbility() {
        return ability;
    }

    /**
     * Returns whether unit is still able to participate in battle
     */
    public boolean isAlive() {
        return hp > 0;
    }

    /**
     * Applies damage; prevents HP from falling below 0
     *
     * @param damage amount of damage received
     */
    public void takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException(
                    "Damage cannot be negative.");
        }

        hp = Math.max(0, hp - damage);
    }

    /**
     * Modifies Attack; prevents negative stat values
     */
    protected void modifyAttack(int amount) {
        attack = Math.max(0, attack + amount);
    }

    /**
     * Modifies Defense; prevents negative stat values
     */
    protected void modifyDefense(int amount) {
        defense = Math.max(0, defense + amount);
    }

    /**
     * Modifies Speed; prevents negative stat values
     */
    protected void modifySpeed(int amount) {
        speed = Math.max(0, speed + amount);
    }

    /**
     * Performs unit's standard attack
     *
     * @param target unit being attacked
     * @param logger logger used to record battle events
     */
    public abstract void attack(Unit target, BattleLogger logger);

    /**
     * Attempts to activate unit's ability
     *
     * @param target target of ability
     * @param logger logger used to record battle events
     */
    protected abstract void useAbility(Unit target, BattleLogger logger);
}