public class Beast extends Unit {

    // Creates Beast with the specified combat stats/ability
    public Beast(String name, int hp, int attack, int defense,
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

            case "Crushing Blow":
                if (primaryRNG < 0.30) {
                    logger.log("Crushing Blow activated!");

                    DamageCalculator.DamageResult extraDamage =
                            DamageCalculator.calc(
                                    this, target, 0.25, false);

                    target.takeDamage(extraDamage.getDamage());

                    logger.log(getName()
                            + " delivers a crushing blow to "
                            + target.getName() + " for "
                            + extraDamage.getDamage()
                            + " extra damage!");
                }
                break;

            case "Flight of Shadows":
                if (primaryRNG < 0.30) {
                    logger.log("Flight of Shadows activated!");

                    modifySpeed(1);
                    logger.log(getName() + " gains +1 Speed!");

                    if (secondaryRNG < 0.20) {
                        modifyDefense(-1);
                        logger.log(getName() + " loses 1 Defense!");
                    }
                }
                break;

            case "Water Shield":
                if (primaryRNG < 0.30) {
                    logger.log("Water Shield activated!");

                    modifyDefense(1);
                    logger.log(getName() + " gains +1 Defense!");

                    if (secondaryRNG < 0.20) {
                        modifyAttack(-1);
                        logger.log(getName() + " loses 1 Attack!");
                    }
                }
                break;

            case "Illusion Trick":
                if (primaryRNG < 0.30) {
                    logger.log("Illusion Trick activated!");

                    DamageCalculator.DamageResult extraDamage =
                            DamageCalculator.calc(
                                    this, target, 0.15, false);

                    target.takeDamage(extraDamage.getDamage());
                    modifySpeed(1);

                    logger.log(getName()
                            + " deals an additional "
                            + extraDamage.getDamage() + " damage to "
                            + target.getName()
                            + " and gains +1 Speed!");

                    if (secondaryRNG < 0.25) {
                        modifyDefense(-1);

                        logger.log(getName()
                                + "'s illusion wavers and it loses "
                                + "1 Defense!");
                    }
                }
                break;

            case "Hydra's Wrath":
                if (primaryRNG < 0.50) {
                    logger.log("Hydra's Wrath activated!");

                    target.takeDamage(2);
                    takeDamage(1);

                    logger.log(getName()
                            + " deals 2 extra damage but loses 1 HP!");
                }
                break;

            default:
                logger.log(getName() + " has no special ability.");
                break;
        }
    }
}