package habittracker;

public class DailyHabit implements Habit {
    private String name;
    private boolean completedToday;
    private String description;

    public DailyHabit(String name, String description) {
        this.name = name;
        this.description = description;
        this.completedToday = false;
    }

    @Override
    public String getName() { return name; }

    @Override
    public String getType() { return "Daily"; }

    @Override
    public boolean isCompletedToday() { return completedToday; }

    @Override
    public void markComplete() { completedToday = true; }

    @Override
    public void reset() { completedToday = false; }

    @Override
    public String getDescription() { return description; }
}
