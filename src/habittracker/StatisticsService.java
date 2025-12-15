package habittracker;

public class StatisticsService implements Observer {

    private int total = 0;

    @Override
    public void update(String habitName, String event) {
        if (event.equals("completed")) {
            total++;
        }
    }

    public int getTotal() {
        return total;
    }

    // ✅ ДОБАВИТЬ
    public void reset() {
        total = 0;
    }
}

