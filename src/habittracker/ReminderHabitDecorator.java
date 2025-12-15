package habittracker;

public class ReminderHabitDecorator extends HabitDecorator {

    private String time;

    public ReminderHabitDecorator(Habit habit, String time) {
        super(habit);
        this.time = time;
    }

    @Override
    public String getDescription() {
        return habit.getDescription() + " [Reminder: " + time + "]";
    }
}
