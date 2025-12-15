package habittracker;

public abstract class HabitDecorator implements Habit {
    protected Habit habit;

    public HabitDecorator(Habit habit) {
        this.habit = habit;
    }

    @Override public String getName() { return habit.getName(); }
    @Override public String getType() { return habit.getType(); }
    @Override public boolean isCompletedToday() { return habit.isCompletedToday(); }
    @Override public void markComplete() { habit.markComplete(); }
    @Override public void reset() { habit.reset(); }
    @Override public String getDescription() { return habit.getDescription(); }
}
