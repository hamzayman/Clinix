package hospital.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
//keep a list of listeners and notify all of them when an event is published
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