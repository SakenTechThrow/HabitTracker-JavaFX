package habittracker;

import java.util.ArrayList;
import java.util.List;

public class HabitTracker {

    private List<Habit> habits = new ArrayList<>();
    private List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void notifyObservers(String habitName, String event) {
        for (Observer o : observers)
            o.update(habitName, event);
    }

    public void addHabit(Habit habit) {
        habits.add(habit);
        notifyObservers(habit.getName(), "added");
    }

    public void completeHabit(Habit habit) {
        habit.markComplete();
        notifyObservers(habit.getName(), "completed");
    }

    public void resetHabit(Habit habit) {
        habit.reset();
        notifyObservers(habit.getName(), "reset");
    }

    public void removeHabit(Habit habit) {
        habits.remove(habit);
        notifyObservers(habit.getName(), "removed");
    }

    public List<Habit> getHabits() {
        return habits;
    }
}
