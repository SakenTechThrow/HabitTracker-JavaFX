package habittracker;

public class StreakHabitDecorator extends HabitDecorator {

    private int current, longest;

    public StreakHabitDecorator(Habit habit) {
        super(habit);
    }

    @Override
    public void markComplete() {
        super.markComplete();
        if (habit.isCompletedToday()) {
            current++;
            if (current > longest) longest = current;
        }
    }

    @Override
    public void reset() {
        super.reset();
        current = 0;
    }

    @Override
    public String getDescription() {
        return habit.getDescription() + " [Streak: " + current + " | Best: " + longest + "]";
    }
}
