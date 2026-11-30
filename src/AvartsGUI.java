import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class AvartsGUI extends JFrame implements ActionListener {
    private RunLog log;
    private JTextField dateField;
    private JTextField milesField;
    private JTextField minutesField;
    private JTextArea history;
    private JLabel totalRuns;
    private JLabel totalMiles;
    private JLabel weeklyMiles;
    private JLabel averagePace;
    private JLabel longestRun;
    private JLabel fastestPace;
    private JLabel message;

    public AvartsGUI(RunLog log) {
        this.log = log;
        setTitle("Avarts");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(620, 500);
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(0, 15));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(content);

        JLabel title = new JLabel("Avarts");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        content.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        content.add(center, BorderLayout.CENTER);

        JPanel entry = new JPanel(new GridLayout(2, 4, 8, 5));
        entry.add(new JLabel("Date (yyyy-MM-dd)"));
        entry.add(new JLabel("Miles"));
        entry.add(new JLabel("Minutes"));
        entry.add(new JLabel(""));
        dateField = new JTextField(LocalDate.now().toString());
        milesField = new JTextField();
        minutesField = new JTextField();
        JButton addButton = new JButton("Log Run");
        addButton.addActionListener(this);
        entry.add(dateField);
        entry.add(milesField);
        entry.add(minutesField);
        entry.add(addButton);
        center.add(entry, BorderLayout.NORTH);

        history = new JTextArea();
        history.setEditable(false);
        history.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        center.add(new JScrollPane(history), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        JPanel stats = new JPanel(new GridLayout(3, 2, 10, 5));
        totalRuns = new JLabel();
        totalMiles = new JLabel();
        weeklyMiles = new JLabel();
        averagePace = new JLabel();
        longestRun = new JLabel();
        fastestPace = new JLabel();
        stats.add(totalRuns);
        stats.add(totalMiles);
        stats.add(weeklyMiles);
        stats.add(averagePace);
        stats.add(longestRun);
        stats.add(fastestPace);
        message = new JLabel(" ");
        bottom.add(stats, BorderLayout.CENTER);
        bottom.add(message, BorderLayout.SOUTH);
        content.add(bottom, BorderLayout.SOUTH);
        refresh();
    }

    public void actionPerformed(ActionEvent event) {
        try {
            double miles = Double.parseDouble(milesField.getText().trim());
            int minutes = Integer.parseInt(minutesField.getText().trim());
            Run run = new Run(dateField.getText().trim(), miles, minutes);
            log.addRun(run);
            milesField.setText("");
            minutesField.setText("");
            message.setText("Run logged.");
            // Refresh after saving so the display agrees with the stored runs.
            refresh();
        } catch (NumberFormatException e) {
            message.setText("Enter valid numbers for miles and minutes.");
        } catch (IllegalArgumentException e) {
            message.setText("Invalid run: " + e.getMessage());
        } catch (IOException e) {
            message.setText("Could not save run: " + e.getMessage());
        }
    }

    private void refresh() {
        ArrayList<Run> runs = log.getRuns();
        StringBuilder text = new StringBuilder();
        if (runs.isEmpty()) {
            text.append("No runs logged yet.");
        } else {
            text.append("Date          Miles   Minutes   Pace (min/mile)\n");
            for (int i = 0; i < runs.size(); i++) {
                Run run = runs.get(i);
                text.append(String.format("%-12s  %5.2f   %7d   %6.2f%n",
                        run.getDate(), run.getDistanceMiles(),
                        run.getDurationMinutes(), run.getPaceMinutesPerMile()));
            }
        }
        history.setText(text.toString());
        totalRuns.setText("Total runs: " + log.getTotalRuns());
        totalMiles.setText(String.format("Total mileage: %.2f mi", log.getTotalMiles()));
        weeklyMiles.setText(String.format("This week: %.2f mi", log.getWeeklyMiles()));
        averagePace.setText(String.format("Average pace: %.2f min/mi", log.getAveragePace()));
        longestRun.setText(String.format("Longest run: %.2f mi", log.getLongestRun()));
        fastestPace.setText(String.format("Fastest pace: %.2f min/mi", log.getFastestPace()));
    }

    public static void main(String[] args) {
        try {
            final RunLog log = new RunLog("runs.csv");
            // Swing windows should be created on the event dispatch thread.
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    new AvartsGUI(log).setVisible(true);
                }
            });
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not load runs: " + e.getMessage());
        }
    }
}
