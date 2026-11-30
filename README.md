# Avarts

Avarts is a Java desktop application for recording runs and viewing running history and statistics.

## The Problem

As someone who runs regularly, I find it difficult to keep track of my running progress and see how much I've improved over time. I want to make it easier for runners to organize their workouts, monitor their weekly mileage, and understand their progress without having to calculate everything manually.

## How It Works

Avarts lets users enter runs through a Swing window and view their running history and statistics in one place. Each run has a date, distance in miles, and duration in whole minutes. The application calculates pace in minutes per mile, total mileage, mileage in the current Monday-to-Sunday week, average pace, total runs, longest run, and fastest pace. Average pace is total recorded minutes divided by total recorded miles.

Runs are saved in `runs.csv` in the directory where the application is started and loaded when Avarts opens. The file is created when the first run is logged. An empty history shows zero for each statistic.

![Avarts system architecture](docs/SystemDiagram-Original.png)

## Tech Stack

- Java and Swing for the desktop application
- CSV file storage for runs
- Git and GitHub for version control
- No external application dependencies

## Setup

1. Install Git and a Java Development Kit (JDK 8 or newer). Confirm that `git --version`, `java -version`, and `javac -version` work in a terminal.
2. Clone the repository and enter its folder:

   ```bash
   git clone https://github.com/akshanshnandan/Avarts.git
   cd Avarts
   ```

3. Compile the application:

   ```bash
   javac src/Run.java src/RunLog.java src/AvartsGUI.java
   ```

4. Launch Avarts:

   ```bash
   java -cp src AvartsGUI
   ```

## Usage

Enter a date in `yyyy-MM-dd` format, positive miles, and positive whole minutes, then select **Log Run**. The history and statistics update immediately. For example, entering `2026-11-29`, `3`, and `30` displays a `10.00 min/mile` pace, `3.00 mi` total mileage, `10.00 min/mi` average pace, and `1` total run. If November 29, 2026 is in the current week, weekly mileage also shows `3.00 mi`. Closing and reopening Avarts loads the saved run.

The console menu is also available with `java -cp src RunLog` and uses the same CSV file.

## Run Tests

```bash
javac src/Run.java src/RunLog.java tests/RunTest.java tests/RunLogTest.java
java -cp "src;tests" RunTest
java -cp "src;tests" RunLogTest
```

On macOS or Linux, use `src:tests` in the two test commands.

## Roadmap

- [x] Log runs and save them between sessions
- [x] Display history, pace, weekly mileage, and running statistics
- [x] Show personal records: longest run and fastest pace
- [ ] Add user accounts and authentication
- [ ] Integrate with Strava or another fitness service
- [ ] Add pace predictions

## Demo

**Video link:** https://youtu.be/baC63jkP84k

## Author

Akshansh Nandan

GitHub: https://github.com/akshanshnandan
