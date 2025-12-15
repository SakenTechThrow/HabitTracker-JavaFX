package habittracker;

public class WeeklyHabit implements Habit {
    private String name;
    private boolean completedToday;
    private int completedDays;
    private String description;

    public WeeklyHabit(String name, String description) {
        this.name = name;
        this.description = description;
        this.completedDays = 0;
    }

    @Override
    public String getName() { return name; }

    @Override
    public String getType() { return "Weekly"; }

    @Override
    public boolean isCompletedToday() { return completedToday; }

    @Override
    public void markComplete() {
        if (!completedToday) {
            completedToday = true;
            completedDays++;
        }
    }

    @Override
    public void reset() {
        completedToday = false;
    }

    @Override
    public String getDescription() {
        return description + " (Completed " + completedDays + "/7 days)";
    }
}
