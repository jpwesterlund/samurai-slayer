public final class DamageCalculator {

    private static final double CRITICAL_HIT_CHANCE = 0.20;
    private static final double CRITICAL_HIT_MULTIPLIER = 1.50;
    private static final int MINIMUM_DAMAGE = 1;

    // Utility class; prevent instantiation
    private DamageCalculator() {
    }

    /**
     * Represents the result of damage calculation
     */
    public static class DamageResult {
        private final int damage;
        private final boolean critical;

        public DamageResult(int damage, boolean critical) {
            this.damage = damage;
            this.critical = critical;
        }

        public int getDamage() {
            return damage;
        }

        public boolean isCritical() {
            return critical;
        }
    }

    /**
     * Calculates damage dealt by one unit to another:
     *
     * Damage is based on the difference between the attacker's Attack
     * vs the target's Defense (modified by the supplied multiplier)
     * Every successful attack deals at least 1 point of damage
     *
     * Standard attacks may land critical hits for 1.5 times normal damage
     * when critical hits are enabled
     *
     * @param attacker   unit performing the attack
     * @param target     unit receiving the attack
     * @param multiplier damage multiplier applied to the attack
     * @param allowCrit  whether the attack can land critical hits
     * @return calculated damage + critical hit status
     */
    public static DamageResult calc(
            Unit attacker,
            Unit target,
            double multiplier,
            boolean allowCrit) {

        if (attacker == null || target == null) {
            throw new IllegalArgumentException(
                    "Attacker and target cannot be null.");
        }

        if (multiplier < 0) {
            throw new IllegalArgumentException(
                    "Damage multiplier cannot be negative.");
        }

        int baseDamage = (int) (
                (attacker.getAttack() - target.getDefense()) * multiplier);

        baseDamage = Math.max(baseDamage, MINIMUM_DAMAGE);

        boolean critical = allowCrit && Math.random() < CRITICAL_HIT_CHANCE;

        if (critical) {
            baseDamage = (int) (baseDamage * CRITICAL_HIT_MULTIPLIER);
        }

        return new DamageResult(
                Math.max(baseDamage, MINIMUM_DAMAGE),
                critical);
    }
}