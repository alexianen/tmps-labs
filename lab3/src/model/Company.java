package model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Company {
    private static volatile Company INSTANCE;
    private final List<Business> businesses = new ArrayList<>();
    // Observer pattern: the company is a "subject" and keeps its subscribers here.
    private final List<BusinessListener> listeners = new CopyOnWriteArrayList<>();

    private Company() {
    }

    public static Company getInstance() {
        if (INSTANCE == null) {
            synchronized (Company.class) {
                if (INSTANCE == null) {
                    INSTANCE = new Company();
                }
            }
        }
        return INSTANCE;
    }

    /** Subscribes a listener to every business, existing and future. */
    public synchronized void addListener(BusinessListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null.");
        }
        if (listeners.contains(listener)) {
            return;
        }
        listeners.add(listener);
        for (Business business : businesses) {
            business.addListener(listener);
        }
    }

    public synchronized void removeListener(BusinessListener listener) {
        listeners.remove(listener);
        for (Business business : businesses) {
            business.removeListener(listener);
        }
    }

    public synchronized void registerBusiness(Business business) {
        if (business == null) {
            throw new IllegalArgumentException("Business cannot be null.");
        }
        businesses.add(business);

        for (BusinessListener listener : listeners) {
            business.addListener(listener);
            listener.onBusinessRegistered(business);
        }
    }

    public synchronized void removeBusiness(Business business) {
        if (business == null) {
            throw new IllegalArgumentException("Business cannot be null.");
        }
        if (!businesses.remove(business)) {
            throw new IllegalArgumentException("Business is not registered.");
        }

        for (BusinessListener listener : listeners) {
            listener.onBusinessRemoved(business);
            business.removeListener(listener);
        }
    }

    /** A copy, so callers (such as report strategies) cannot change the company's list. */
    public synchronized List<Business> getBusinesses() {
        return List.copyOf(businesses);
    }
}
