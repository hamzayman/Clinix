package hospital.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventPublisher {

    private final List<HospitalListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(HospitalListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void unsubscribe(HospitalListener listener) {
        listeners.remove(listener);
    }

    public void publish(HospitalEvent e) {
        if (e == null) return;
        for (HospitalListener l : listeners) {
            l.onEvent(e);
        }
    }
}