package habittracker;

public class StatisticHabitDecorator extends HabitDecorator {
    private int total;

    public StatisticHabitDecorator(Habit habit) {
        super(habit);
    }

    @Override
    public void markComplete() {
        super.markComplete();
        total++;
    }

    @Override
    public String getDescription() {
        return habit.getDescription() + " [Total: " + total + "]";
    }
}
