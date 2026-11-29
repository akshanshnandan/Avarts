import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

public class RunLogTest {
    private static int checks = 0;

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) throws IOException {
        File file = File.createTempFile("avarts-runs-", ".csv");
        try {
            file.delete();
            RunLog log = new RunLog(file.getAbsolutePath());
            check(log.getRuns().isEmpty(), "New log should be empty.");
            check(log.getTotalRuns() == 0, "Empty log should have zero runs.");
            check(log.getTotalMiles() == 0, "Empty log should have zero miles.");
            check(log.getWeeklyMiles() == 0, "Empty log should have zero weekly miles.");
            check(log.getAveragePace() == 0, "Empty log should have zero average pace.");
            check(log.getLongestRun() == 0, "Empty log should have no longest run.");
            check(log.getFastestPace() == 0, "Empty log should have no fastest pace.");
            log.addRun(new Run("2026-11-26", 3.0, 30));
            log.addRun(new Run("2026-11-27", 2.0, 25));
            check(log.getRuns().size() == 2, "Runs should appear immediately.");

            RunLog reopened = new RunLog(file.getAbsolutePath());
            ArrayList<Run> runs = reopened.getRuns();
            check(runs.size() == 2, "Reopening should load two runs without duplicates.");
            check(runs.get(0).getDate().equals("2026-11-26"), "First date was not saved.");
            check(runs.get(0).getDistanceMiles() == 3.0, "First distance was not saved.");
            check(runs.get(1).getDurationMinutes() == 25, "Second duration was not saved.");
            check(reopened.getTotalRuns() == 2, "Reopened run count is wrong.");
            check(reopened.getTotalMiles() == 5.0, "Reopened mileage is wrong.");
            check(reopened.getAveragePace() == 11.0, "Reopened average pace is wrong.");
            check(reopened.getLongestRun() == 3.0, "Reopened longest run is wrong.");
            check(reopened.getFastestPace() == 10.0, "Reopened fastest pace is wrong.");
            check(new RunLog(file.getAbsolutePath()).getRuns().size() == 2,
                    "Repeated reopening should not duplicate runs.");

            file.delete();
            RunLog stats = new RunLog(file.getAbsolutePath());
            LocalDate today = LocalDate.now();
            LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1);
            stats.addRun(new Run(monday.toString(), 3.0, 30));
            stats.addRun(new Run(monday.plusDays(6).toString(), 2.0, 24));
            stats.addRun(new Run(monday.minusDays(1).toString(), 4.0, 32));
            stats.addRun(new Run(monday.plusDays(7).toString(), 5.0, 50));
            check(stats.getTotalRuns() == 4, "Total run count is wrong.");
            check(stats.getTotalMiles() == 14.0, "Total mileage is wrong.");
            check(stats.getWeeklyMiles() == 5.0, "Weekly mileage is wrong.");
            check(Math.abs(stats.getAveragePace() - 136.0 / 14.0) < 0.000001,
                    "Average pace must use total time divided by total miles.");
            check(stats.getLongestRun() == 5.0, "Longest run is wrong.");
            check(stats.getFastestPace() == 8.0, "Fastest pace is wrong.");
        } finally {
            file.delete();
        }
        System.out.println("Passed " + checks + " RunLog checks.");
    }
}
