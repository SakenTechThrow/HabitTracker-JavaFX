package habittracker;

public class NotificationService implements Observer {

    @Override
    public void update(String name, String event) {
        System.out.println("[Notification] " + name + " -> " + event);
    }
}
