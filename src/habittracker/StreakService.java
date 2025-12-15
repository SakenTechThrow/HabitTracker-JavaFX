package habittracker;

public class StreakService implements Observer {

    @Override
    public void update(String name, String event) {
        System.out.println("[Streak] Event: " + name + " -> " + event);
    }
}
