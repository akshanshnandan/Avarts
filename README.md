# Avarts

Avarts is a Java desktop application for recording runs and viewing running history and statistics.

## Features

- Log a run with a date, distance in miles, and duration in minutes.
- View each run and its pace in minutes per mile.
- See total runs, total mileage, mileage in the current Monday-to-Sunday week, and average pace.
- Keep runs between sessions in `runs.csv` in the directory where the application is started.

The average pace is total recorded minutes divided by total recorded miles. An empty log shows zero for each statistic. Avarts creates `runs.csv` when the first run is logged.

## Run the desktop application

From the project folder, with Java installed:

```bash
javac src/Run.java src/RunLog.java src/AvartsGUI.java
java -cp src AvartsGUI
```

Enter a date in `yyyy-MM-dd` format, positive miles, and positive whole minutes, then select **Log Run**. The history and statistics update immediately.

The earlier console menu is still available with `java -cp src RunLog`. It uses the same `runs.csv` file.

## Run tests

```bash
javac src/Run.java src/RunLog.java tests/RunTest.java tests/RunLogTest.java
java -cp "src;tests" RunTest
java -cp "src;tests" RunLogTest
```

On macOS or Linux, use `src:tests` in the two test commands.

## Author

Akshansh Nandan
