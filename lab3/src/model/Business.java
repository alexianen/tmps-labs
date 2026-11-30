package model;

import output.Output;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


public abstract class Business {
    private String name;
    private String location;
    private int numWorkers;
    private float revenue;
    private String type;
    private final List<Worker> workers = new ArrayList<>();
    private final List<Department> departments = new ArrayList<>();
    // Observer pattern: this business is a "subject" and notifies its listeners.
    private final CopyOnWriteArrayList<BusinessListener> listeners = new CopyOnWriteArrayList<>();

    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Business name is required.");
        }
        this.name = name;
    }

    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Business location is required.");
        }
        this.location = location;
    }

    public int getNumWorkers() {
        return numWorkers;
    }
    public void setNumWorkers(int numWorkers) {
        if (numWorkers < 0) {
            throw new IllegalArgumentException("Number of workers cannot be negative.");
        }
        if (numWorkers < getDepartmentWorkersTotal()) {
            throw new IllegalArgumentException(
                    "Worker count cannot be lower than the workers already assigned to departments ("
                            + getDepartmentWorkersTotal() + ")."
            );
        }
        this.numWorkers = numWorkers;
    }

    public float getRevenue() {
        return revenue;
    }
    public void setRevenue(float revenue) {
        if (revenue < 0) {
            throw new IllegalArgumentException("Revenue cannot be negative.");
        }
        this.revenue = revenue;
    }

    public void addWorker(Worker worker) {
        if (worker == null) {
            throw new IllegalArgumentException("Worker cannot be null.");
        }
        workers.add(worker);
    }

    public int getDepartmentWorkersTotal() {
        int total = 0;
        for (Department department : departments) {
            total += department.getNumWorkers();
        }
        return total;
    }

    public void addDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department cannot be null.");
        }

        int currentTotal = getDepartmentWorkersTotal();

        if (currentTotal + department.getNumWorkers() > numWorkers) {
            throw new IllegalArgumentException(
                    "The total workers in departments cannot exceed the business worker count (" + numWorkers + ")."
            );
        }

        departments.add(department);

        for (BusinessListener listener : listeners) {
            listener.onDepartmentAdded(this, department);
        }
    }

    public void removeDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department cannot be null.");
        }
        if (!departments.remove(department)) {
            throw new IllegalArgumentException("Department is not part of this business.");
        }

        for (BusinessListener listener : listeners) {
            listener.onDepartmentRemoved(this, department);
        }
    }

    public List<Department> getDepartments() {
        return Collections.unmodifiableList(departments);
    }

    public void addListener(BusinessListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null.");
        }
        listeners.addIfAbsent(listener);
    }

    public void removeListener(BusinessListener listener) {
        listeners.remove(listener);
    }

    public void open(Output output) {
        output.println(name + " is now open.");
    }

    public void performWork(Output output) {
        for (Worker worker : workers) {
            worker.doWork(output);
        }
    }

    public void printSummary(Output output) {
        output.println("Business type: " + type);
        output.println("Business: " + name);
        output.println("Location: " + location);
        output.println("Workers: " + numWorkers);
        output.println("Revenue: " + revenue);
        output.println("Departments: " + departments.size());

        for (Department d : departments) {
            output.println("- " + d.getName() + " (" + d.getNumWorkers() + " workers)");
            if (!d.getManager().isBlank()) output.println("    Manager: " + d.getManager());
            output.println("    Budget: " + d.getBudget());
            if (!d.getSocialMedia().isBlank()) output.println("    Social media: " + d.getSocialMedia());
        }
    }
}