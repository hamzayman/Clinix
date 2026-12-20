package hospital.observer;
//interface:contract that every class wanting notification implemnt it
public interface HospitalListener {
    void onEvent(HospitalEvent event);
}