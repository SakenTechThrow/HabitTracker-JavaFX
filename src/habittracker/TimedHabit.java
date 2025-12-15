package habittracker;

public class TimedHabit implements Habit {
    private String name;
    private boolean completedToday;
    private int targetMinutes;
    private int completedMinutes;
    private String description;

    public TimedHabit(String name, String desc, int target) {
        this.name = name;
        this.description = desc;
        this.targetMinutes = target;
        this.completedMinutes = 0;
    }

    @Override
    public String getName() { return name; }

    @Override
    public String getType() { return "Timed"; }

    @Override
    public boolean isCompletedToday() { return completedToday; }

    @Override
    public void markComplete() {
        completedMinutes += 30;
        if (completedMinutes >= targetMinutes) completedToday = true;
    }

    @Override
    public void reset() {
        completedToday = false;
        completedMinutes = 0;
    }

    @Override
    public String getDescription() {
        return description + " (" + completedMinutes + "/" + targetMinutes + " minutes)";
    }
}
