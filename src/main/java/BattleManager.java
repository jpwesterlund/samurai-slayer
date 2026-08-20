import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class BattleManager {

    private final List<Unit> samuraiTeam;
    private final List<Unit> beastTeam;
    private final BattleLogger logger;

    /**
     * Creates a battle between supplied Samurai/Beast teams:
     *
     * Defensive copies are created so that defeated units can be removed
     * during battle without modifying original team lists
     *
     * @param samurais Samurai participating in battle
     * @param beasts   Beasts participating in battle
     * @param logger   logger used to record battle events
     */
    public BattleManager(
            List<Samurai> samurais,
            List<Beast> beasts,
            BattleLogger logger) {

        if (samurais == null || beasts == null) {
            throw new IllegalArgumentException(
                    "Battle teams cannot be null.");
        }

        if (samurais.isEmpty() || beasts.isEmpty()) {
            throw new IllegalArgumentException(
                    "Each team must contain at least one unit.");
        }

        if (logger == null) {
            throw new IllegalArgumentException(
                    "Battle logger cannot be null.");
        }

        this.samuraiTeam = new ArrayList<>(samurais);
        this.beastTeam = new ArrayList<>(beasts);
        this.logger = logger;
    }

    /**
     * Runs automated battle until one or both teams are defeated:
     *
     * At beginning of each round all surviving units are inserted
     * into Min Heap. Faster units receive earlier turns according to
     * Speed based heap priority
     */
    public void startBattle() {
        Instant start = Instant.now();

        logger.log("****** GAME START!!! ******");

        while (!samuraiTeam.isEmpty() && !beastTeam.isEmpty()) {
            MinHeap turnOrder = buildTurnOrder();

            while (!turnOrder.isEmpty()
                    && !samuraiTeam.isEmpty()
                    && !beastTeam.isEmpty()) {

                Unit attacker = turnOrder.extractMin();

                // Unit may have been defeated earlier in round
                if (!attacker.isAlive()) {
                    continue;
                }

                List<Unit> ownTeam = getTeam(attacker);
                List<Unit> opposingTeam = getOpposingTeam(attacker);

                Unit target = selectLowestHP(opposingTeam);

                attacker.attack(target, logger);

                // Check both units: some abilities inflict recoil
                removeIfDefeated(target, opposingTeam);
                removeIfDefeated(attacker, ownTeam);
            }
        }

        logger.logBlankLine();
        announceWinner();

        Instant end = Instant.now();
        long elapsedTime = PerformanceTimer.elapsedMillis(start, end);

        logger.log("Battle completed in " + elapsedTime + " ms.");
        logger.log("****** GAME END!!! ******");
    }

    /**
     * Builds fresh turn order heap containing every surviving unit
     */
    private MinHeap buildTurnOrder() {
        MinHeap turnOrder = new MinHeap();

        for (Unit samurai : samuraiTeam) {
            if (samurai.isAlive()) {
                turnOrder.add(samurai);
            }
        }

        for (Unit beast : beastTeam) {
            if (beast.isAlive()) {
                turnOrder.add(beast);
            }
        }

        return turnOrder;
    }

    /**
     * Selects iving enemy with lowest current HP
     *
     * @param team opposing team
     * @return living unit with lowest HP
     */
    private Unit selectLowestHP(List<Unit> team) {
        return team.stream()
                .filter(Unit::isAlive)
                .min((first, second) ->
                        Integer.compare(
                                first.getHP(),
                                second.getHP()))
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No living units are available to target."));
    }

    /**
     * Returns team containing specified unit
     */
    private List<Unit> getTeam(Unit unit) {
        if (samuraiTeam.contains(unit)) {
            return samuraiTeam;
        }

        if (beastTeam.contains(unit)) {
            return beastTeam;
        }

        throw new IllegalArgumentException(
                "Unit does not belong to either battle team.");
    }

    /**
     * Returns opposing team for specified unit
     */
    private List<Unit> getOpposingTeam(Unit unit) {
        if (samuraiTeam.contains(unit)) {
            return beastTeam;
        }

        if (beastTeam.contains(unit)) {
            return samuraiTeam;
        }

        throw new IllegalArgumentException(
                "Unit does not belong to either battle team.");
    }

    /**
     * Removes defeated unit from its team + records defeat
     */
    private void removeIfDefeated(Unit unit, List<Unit> team) {
        if (!unit.isAlive() && team.remove(unit)) {
            logger.log(unit.getName() + " has been defeated!");
        }
    }

    /**
     * Records battle's final result
     */
    private void announceWinner() {
        if (samuraiTeam.isEmpty() && beastTeam.isEmpty()) {
            logger.log("The battle ends in a draw!");
        } else if (samuraiTeam.isEmpty()) {
            logger.log("Beasts win the battle!");
        } else {
            logger.log("Samurai win the battle!");
        }
    }
}