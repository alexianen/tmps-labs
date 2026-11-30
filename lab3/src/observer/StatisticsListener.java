package observer;

import model.Business;
import model.BusinessListener;
import model.Department;
import output.Output;

import java.util.Locale;

/** Concrete observer: keeps running totals that stay correct when things are added or removed. */
public class StatisticsListener implements BusinessListener {
    private int businesses;
    private int departments;
    private int workers;
    private double revenue;

    @Override
    public synchronized void onBusinessRegistered(Business business) {
        businesses++;
        workers += business.getNumWorkers();
        revenue += business.getRevenue();
        departments += business.getDepartments().size();
    }

    @Override
    public synchronized void onBusinessRemoved(Business business) {
        businesses--;
        workers -= business.getNumWorkers();
        revenue -= business.getRevenue();
        departments -= business.getDepartments().size();
    }

    @Override
    public synchronized void onDepartmentAdded(Business business, Department department) {
        departments++;
    }

    @Override
    public synchronized void onDepartmentRemoved(Business business, Department department) {
        departments--;
    }

    public synchronized void printSummary(Output output) {
        output.println("Company statistics:");
        output.println("Businesses: " + businesses);
        output.println("Departments: " + departments);
        output.println("Workers: " + workers);
        output.println("Total revenue: " + String.format(Locale.ROOT, "%.2f", revenue));
    }
}
