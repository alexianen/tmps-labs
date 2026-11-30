package observer;

import model.Business;
import model.BusinessListener;
import model.Department;
import output.Output;

/** Concrete observer: writes one line to an Output for every event. */
public class LogListener implements BusinessListener {
    private final Output output;

    public LogListener(Output output) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null.");
        }
        this.output = output;
    }

    @Override
    public void onBusinessRegistered(Business business) {
        output.println("Business registered: " + business.getName() + " (" + business.getType() + ")");
    }

    @Override
    public void onBusinessRemoved(Business business) {
        output.println("Business removed: " + business.getName());
    }

    @Override
    public void onDepartmentAdded(Business business, Department department) {
        output.println("Department added to " + business.getName() + ": "
                + department.getName() + " (" + department.getNumWorkers() + " workers)");
    }

    @Override
    public void onDepartmentRemoved(Business business, Department department) {
        output.println("Department removed from " + business.getName() + ": " + department.getName());
    }
}
