import java.util.*;

enum CarType {
    PRIVATE,
    TRUCK,
    BUS
}

/* received from the radar. */
class Observation {

    private final String plateNumber;
    private final String date;
    private final CarType carType;
    private final int speed;
    private final boolean seatbeltFastened;

    public Observation(String plateNumber,
                       String date,
                       CarType carType,
                       int speed,
                       boolean seatbeltFastened) {

        if (speed < 0)
            throw new IllegalArgumentException("Speed cannot be negative.");

        this.plateNumber = plateNumber;
        this.date = date;
        this.carType = carType;
        this.speed = speed;
        this.seatbeltFastened = seatbeltFastened;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public String getDate() {
        return date;
    }

    public CarType getCarType() {
        return carType;
    }

    public int getSpeed() {
        return speed;
    }

    public boolean isSeatbeltFastened() {
        return seatbeltFastened;
    }
}

class Violation {

    private final String description;
    private final int fee;
    private final String ruleName;

    public Violation(String description,
                     int fee,
                     String ruleName) {

        this.description = description;
        this.fee = fee;
        this.ruleName = ruleName;
    }

    public String getDescription() {
        return description;
    }

    public int getFee() {
        return fee;
    }

    public String getRuleName() {
        return ruleName;
    }

    @Override
    public String toString() {
        return "- " + description + " : " + fee + " EGP";
    }
}

class Fine {

    private final String plateNumber;
    private final List<Violation> violations;

    public Fine(String plateNumber,
                List<Violation> violations) {

        this.plateNumber = plateNumber;
        this.violations = violations;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public List<Violation> getViolations() {
        return violations;
    }

    public int getTotalAmount() {

        int total = 0;

        for (Violation violation : violations)
            total += violation.getFee();

        return total;
    }

    public void print() {

        System.out.println("Traffic for car " + plateNumber);
        System.out.println("Total amount: " + getTotalAmount() + " EGP");
        System.out.println("Violations:");

        for (Violation violation : violations)
            System.out.println(violation);

        System.out.println();
    }
}

interface Rule {

    Violation check(Observation observation);

    String getRuleName();
}
/*speed limit ya ryasa. */
class SpeedRule implements Rule {

    private final CarType carType;
    private final int maxSpeed;
    private final int fineAmount;

    public SpeedRule(CarType carType, int maxSpeed, int fineAmount) {
        this.carType = carType;
        this.maxSpeed = maxSpeed;
        this.fineAmount = fineAmount;
    }

    @Override
    public Violation check(Observation observation) {

        if (observation.getCarType() != carType)
            return null;

        if (observation.getSpeed() <= maxSpeed)
            return null;

        return new Violation(
                "speed of " + observation.getSpeed()
                        + " exceeded max allowed " + maxSpeed,
                fineAmount,
                getRuleName());
    }

    @Override
    public String getRuleName() {
        return "Speed Rule (" + carType + ")";
    }
}

/* Checks wearing the seatbelt. */
class SeatbeltRule implements Rule {

    private static final int FINE = 100;

    @Override
    public Violation check(Observation observation) {

        if (observation.isSeatbeltFastened())
            return null;

        return new Violation(
                "Seatbelt not fastened",
                FINE,
                getRuleName());
    }

    @Override
    public String getRuleName() {
        return "Seatbelt Rule";
    }
}

class QuRadar {

    private final List<Rule> rules;
    private final List<Fine> fines;

    public QuRadar() {

        rules = new ArrayList<>();
        fines = new ArrayList<>();

        rules.add(new SpeedRule(CarType.PRIVATE, 80, 300));
        rules.add(new SpeedRule(CarType.TRUCK, 60, 300));
        rules.add(new SeatbeltRule());
    }

    public void addRule(Rule rule) {
        rules.add(rule);
    }

    public void observe(Observation observation) {

        List<Violation> violations = new ArrayList<>();

        for (Rule rule : rules) {

            Violation violation = rule.check(observation);

            if (violation != null)
                violations.add(violation);
        }

        if (!violations.isEmpty()) {

            Fine fine = new Fine(
                    observation.getPlateNumber(),
                    violations);

            fines.add(fine);

            fine.print();
        }
    }

    public void getAllPossibleFines() {

        System.out.println("\nIssued Fines");
        System.out.println("--------------------------");

        for (Fine fine : fines) {
            System.out.println(
                    fine.getPlateNumber()
                            + " -> "
                            + fine.getTotalAmount()
                            + " EGP");
        }

        System.out.println();
    }

    public void getAllViolatedRules() {

        Map<String, Integer> statistics = new HashMap<>();

        for (Fine fine : fines) {

            for (Violation violation : fine.getViolations()) {

                statistics.put(
                        violation.getRuleName(),
                        statistics.getOrDefault(
                                violation.getRuleName(), 0) + 1);
            }
        }

        System.out.println("Violated Rules Statistics");
        System.out.println("--------------------------");

        for (Map.Entry<String, Integer> entry : statistics.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }

        System.out.println();
    }
}

public class Main {

    public static void main(String[] args) {

        QuRadar radar = new QuRadar();

        radar.observe(new Observation(
                "ABC1234",
                "24/07/2026",
                CarType.PRIVATE,
                94,
                false));

        radar.observe(new Observation(
                "TRK555",
                "24/07/2026",
                CarType.TRUCK,
                70,
                true));

        radar.observe(new Observation(
                "BUS777",
                "24/07/2026",
                CarType.BUS,
                55,
                false));

        radar.observe(new Observation(
                "CAR999",
                "24/07/2026",
                CarType.PRIVATE,
                75,
                true));

        System.out.println();

        radar.getAllPossibleFines();

        radar.getAllViolatedRules();
    }
}
