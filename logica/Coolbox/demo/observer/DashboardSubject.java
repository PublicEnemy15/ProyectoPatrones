package Coolbox.demo.observer;

public interface DashboardSubject {
    void addObserver(DashboardObserver observer);
    void removeObserver(DashboardObserver observer);
    void notifyObservers();
}