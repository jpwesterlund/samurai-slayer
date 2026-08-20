public class Samurai extends Unit {

    // Creates a Samurai with the specified stats/ability
    public Samurai(String name, int hp, int attack, int defense,
                   int speed, String ability) {
        super(name, hp, attack, defense, speed, ability);
    }


    // Performs a standard attack; attempts to activate ability
    @Override
    public void attack(Unit target, BattleLogger logger) {
        DamageCalculator.DamageResult result =
                DamageCalculator.calc(this, target, 1.0, true);

        target.takeDamage(result.getDamage());

        logger.logBlankLine();
        logger.log(getName() + " attacks " + target.getName()
                + " for " + result.getDamage() + " damage.");

        if (result.isCritical()) {
            logger.log("Critical hit!");
        }

        useAbility(target, logger);
    }


    // Attempts to activate ability

    @Override
    protected void useAbility(Unit target, BattleLogger logger) {
        double primaryRNG = Math.random();
        double secondaryRNG = Math.random();

        switch (getAbility()) {

            case "Determined Strike":
                if (primaryRNG < 0.40) {
                    logger.log("Determined Strike activated!");

                    DamageCalculator.DamageResult extraHit =
                            DamageCalculator.calc(
                                    this, target, 0.50, false);

                    target.takeDamage(extraHit.getDamage());

                    logger.log(getName()
                            + " follows up with an additional strike on "
                            + target.getName() + " for "
                            + extraHit.getDamage() + " damage.");
                }
                break;

            case "Swift Riposte":
                if (primaryRNG < 0.30) {
                    logger.log("Swift Riposte activated!");

                    DamageCalculator.DamageResult extraDamage =
                            DamageCalculator.calc(
                                    this, target, 0.25, false);

                    target.takeDamage(extraDamage.getDamage());

                    logger.log(getName() + " deals "
                            + extraDamage.getDamage()
                            + " extra damage to "
                            + target.getName() + ".");

                    modifyDefense(1);
                    logger.log(getName() + " gains +1 Defense!");

                    if (secondaryRNG < 0.20) {
                        modifySpeed(-1);
                        logger.log(getName() + " loses 1 Speed!");
                    }
                }
                break;

            case "Iron Wall":
                if (primaryRNG < 0.50) {
                    logger.log("Iron Wall activated!");

                    modifyDefense(2);
                    logger.log(getName() + " gains +2 Defense!");

                    if (secondaryRNG < 0.20) {
                        modifySpeed(-1);
                        logger.log(getName() + " loses 1 Speed!");
                    }
                }
                break;

            case "Dragon's Gambit":
                if (primaryRNG < 0.30) {
                    logger.log("Dragon's Gambit activated!");

                    modifyAttack(2);
                    modifyDefense(-1);

                    logger.log(getName()
                            + " gains +2 Attack but loses 1 Defense!");
                }
                break;

            case "Strategic Advance":
                if (primaryRNG < 0.40) {
                    logger.log("Strategic Advance activated!");

                    DamageCalculator.DamageResult extraDamage =
                            DamageCalculator.calc(
                                    this, target, 0.30, false);

                    target.takeDamage(extraDamage.getDamage());

                    logger.log(getName()
                            + " strikes with precision, dealing an additional "
                            + extraDamage.getDamage() + " damage to "
                            + target.getName() + ".");

                    if (secondaryRNG < 0.20) {
                        takeDamage(1);

                        logger.log(getName()
                                + " suffers backlash and loses 1 HP!");
                    }
                }
                break;

            default:
                logger.log(getName() + " has no special ability.");
                break;
        }
    }
}