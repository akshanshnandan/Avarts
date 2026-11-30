import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class RunLog {
    private ArrayList<Run> runs;
    private String fileName;

    public RunLog(String fileName) throws IOException {
        runs = new ArrayList<Run>();
        this.fileName = fileName;
        loadRuns();
    }

    private void loadRuns() throws IOException {
        File file = new File(fileName);
        // A new user has no CSV history to load yet.
        if (!file.exists()) {
            return;
        }

        BufferedReader reader = new BufferedReader(new FileReader(file));
        try {
            String line = reader.readLine();
            while (line != null) {
                String[] parts = line.split(",", -1);
                if (parts.length != 3) {
                    throw new IOException("Invalid run in " + fileName + ": " + line);
                }
                try {
                    runs.add(new Run(parts[0], Double.parseDouble(parts[1]),
                            Integer.parseInt(parts[2])));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid run in " + fileName + ": " + line, e);
                }
                line = reader.readLine();
            }
        } finally {
            reader.close();
        }
    }

    public void addRun(Run run) throws IOException {
        // Append one run without erasing earlier workouts.
        BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true));
        try {
            writer.write(run.getDate() + "," + run.getDistanceMiles() + ","
                    + run.getDurationMinutes());
            writer.newLine();
        } finally {
            writer.close();
        }
        // Show the run in memory only after the file write succeeds.
        runs.add(run);
    }

    public ArrayList<Run> getRuns() {
        // Callers can inspect history without changing the log's own list.
        return new ArrayList<Run>(runs);
    }

    public int getTotalRuns() {
        return runs.size();
    }

    public double getTotalMiles() {
        double total = 0;
        for (int i = 0; i < runs.size(); i++) {
            total += runs.get(i).getDistanceMiles();
        }
        return total;
    }

    public double getWeeklyMiles() {
        LocalDate today = LocalDate.now();
        // Start at this week's Monday so runs from last week are excluded.
        LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate sunday = monday.plusDays(6);
        double total = 0;
        for (int i = 0; i < runs.size(); i++) {
            Run run = runs.get(i);
            LocalDate date = LocalDate.parse(run.getDate());
            if (!date.isBefore(monday) && !date.isAfter(sunday)) {
                total += run.getDistanceMiles();
            }
        }
        return total;
    }

    public double getAveragePace() {
        double miles = 0;
        int minutes = 0;
        for (int i = 0; i < runs.size(); i++) {
            miles += runs.get(i).getDistanceMiles();
            minutes += runs.get(i).getDurationMinutes();
        }
        if (miles == 0) {
            return 0;
        }
        // Total time divided by total miles weights each run by its distance.
        return minutes / miles;
    }

    public double getLongestRun() {
        double longest = 0;
        for (int i = 0; i < runs.size(); i++) {
            double miles = runs.get(i).getDistanceMiles();
            if (miles > longest) {
                longest = miles;
            }
        }
        return longest;
    }

    public double getFastestPace() {
        if (runs.isEmpty()) {
            return 0;
        }
        // Fewer minutes per mile means a faster run.
        double fastest = runs.get(0).getPaceMinutesPerMile();
        for (int i = 1; i < runs.size(); i++) {
            double pace = runs.get(i).getPaceMinutesPerMile();
            if (pace < fastest) {
                fastest = pace;
            }
        }
        return fastest;
    }

    public static void main(String[] args) {
        RunLog log;
        try {
            log = new RunLog("runs.csv");
        } catch (IOException e) {
            System.out.println("Could not load runs: " + e.getMessage());
            return;
        }
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n1. Log a run");
            System.out.println("2. View running history");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                System.out.print("Date (yyyy-MM-dd): ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String date = scanner.nextLine().trim();

                System.out.print("Distance (miles): ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String milesText = scanner.nextLine().trim();

                System.out.print("Duration (minutes): ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String minutesText = scanner.nextLine().trim();

                try {
                    double miles = Double.parseDouble(milesText);
                    int minutes = Integer.parseInt(minutesText);
                    Run run = new Run(date, miles, minutes);
                    log.addRun(run);
                    System.out.println("Run logged.");
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid run: " + e.getMessage());
                } catch (IOException e) {
                    System.out.println("Could not save run: " + e.getMessage());
                }
            } else if (choice.equals("2")) {
                ArrayList<Run> runs = log.getRuns();
                if (runs.isEmpty()) {
                    System.out.println("No runs logged yet.");
                } else {
                    for (int i = 0; i < runs.size(); i++) {
                        Run run = runs.get(i);
                        System.out.printf("%d. %s - %.2f miles, %d minutes, %.2f min/mile%n",
                                i + 1, run.getDate(), run.getDistanceMiles(),
                                run.getDurationMinutes(), run.getPaceMinutesPerMile());
                    }
                }
            } else if (choice.equals("3")) {
                break;
            } else {
                System.out.println("Invalid option. Choose 1, 2, or 3.");
            }
        }

        scanner.close();
        System.out.println("Goodbye!");
    }
}
