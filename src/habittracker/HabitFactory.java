package habittracker;

public class HabitFactory {

    public static Habit createHabit(String type, String name, String desc, int value) {
        switch (type.toLowerCase()) {
            case "daily": return new DailyHabit(name, desc);
            case "weekly": return new WeeklyHabit(name, desc);
            case "timed": return new TimedHabit(name, desc, value);
            case "count": return new CountHabit(name, desc, value);
            default: throw new IllegalArgumentException("Unknown habit type: " + type);
        }
    }
}
