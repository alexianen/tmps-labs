package model;

/**
 * Observer pattern: the "observer" interface.
 * Anything that wants to react to changes in the company implements this
 * and subscribes through Company.addListener(...).
 * It lives in the model package (next to the subjects) so that model never
 * depends on the concrete listeners.
 */
public interface BusinessListener {
    void onBusinessRegistered(Business business);

    void onBusinessRemoved(Business business);

    void onDepartmentAdded(Business business, Department department);

    void onDepartmentRemoved(Business business, Department department);
}
