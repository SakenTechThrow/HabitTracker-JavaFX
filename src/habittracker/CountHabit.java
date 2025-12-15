package habittracker;

public class CountHabit implements Habit {
    private String name;
    private int targetCount;
    private int currentCount;
    private boolean completedToday;
    private String description;

    public CountHabit(String name, String desc, int target) {
        this.name = name;
        this.description = desc;
        this.targetCount = target;
    }

    @Override
    public String getName() { return name; }

    @Override
    public String getType() { return "Count"; }

    @Override
    public boolean isCompletedToday() { return completedToday; }

    @Override
    public void markComplete() {
        currentCount++;
        if (currentCount >= targetCount) completedToday = true;
    }

    @Override
    public void reset() {
        currentCount = 0;
        completedToday = false;
    }

    @Override
    public String getDescription() {
        return description + " (" + currentCount + "/" + targetCount + ")";
    }
}
