package habittracker;

public interface Habit {
    String getName();
    String getType();
    boolean isCompletedToday();
    void markComplete();
    void reset();
    String getDescription();
}
