package command;

import facade.BusinessType;
import facade.CompanyFacade;
import model.Business;

/** Concrete command: open a business. Undoing it removes the business again. */
public class OpenBusinessCommand implements Command {
    private final CompanyFacade facade;
    private final BusinessType type;
    private final String name;
    private final String location;
    private final int numWorkers;
    private final float revenue;
    private Business created;

    public OpenBusinessCommand(CompanyFacade facade, BusinessType type, String name,
                               String location, int numWorkers, float revenue) {
        this.facade = facade;
        this.type = type;
        this.name = name;
        this.location = location;
        this.numWorkers = numWorkers;
        this.revenue = revenue;
    }

    @Override
    public void execute() {
        created = facade.openBusiness(type, name, location, numWorkers, revenue);
    }

    @Override
    public void undo() {
        if (created == null) {
            throw new IllegalStateException("Command was not executed.");
        }
        facade.removeBusiness(created);
        created = null;
    }

    @Override
    public String describe() {
        return "Open business '" + name + "'";
    }
}
