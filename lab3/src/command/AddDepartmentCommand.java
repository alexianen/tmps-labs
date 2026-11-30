package command;

import facade.CompanyFacade;
import model.Business;
import model.Department;

/** Concrete command: add a department to a business. Undoing it removes that department. */
public class AddDepartmentCommand implements Command {
    private final CompanyFacade facade;
    private final Business business;
    private final String departmentName;
    private final int numWorkers;
    private final String manager;
    private final double budget;
    private final String socialMedia;
    private Department created;

    public AddDepartmentCommand(CompanyFacade facade, Business business, String departmentName,
                                int numWorkers, String manager, double budget, String socialMedia) {
        this.facade = facade;
        this.business = business;
        this.departmentName = departmentName;
        this.numWorkers = numWorkers;
        this.manager = manager;
        this.budget = budget;
        this.socialMedia = socialMedia;
    }

    @Override
    public void execute() {
        created = facade.addDepartment(business, departmentName, numWorkers, manager, budget, socialMedia);
    }

    @Override
    public void undo() {
        if (created == null) {
            throw new IllegalStateException("Command was not executed.");
        }
        facade.removeDepartment(business, created);
        created = null;
    }

    @Override
    public String describe() {
        return "Add department '" + departmentName + "' to '" + business.getName() + "'";
    }
}
