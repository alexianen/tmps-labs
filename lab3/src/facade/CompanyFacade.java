package facade;

import factory.BusinessFactory;
import factory.GameShopFactory;
import factory.GeneralBusinessFactory;
import factory.ITCompanyFactory;
import factory.RestaurantFactory;
import model.Business;
import model.BusinessListener;
import model.Company;
import model.Department;
import model.ReportStrategy;
import output.Output;

import java.util.List;

/**
 * Facade pattern: one simple entry point to the whole subsystem.
 * The commands and Main talk only to this class, never to factories,
 * the Department builder or the Company singleton directly.
 */
public class CompanyFacade {
    private final Company company = Company.getInstance();

    /** Picks the right factory, creates the business and registers it with the company. */
    public Business openBusiness(BusinessType type, String name, String location,
                                 int numWorkers, float revenue) {
        if (type == null) {
            throw new IllegalArgumentException("Business type is required.");
        }

        BusinessFactory businessFactory = switch (type) {
            case RESTAURANT -> new RestaurantFactory();
            case GAME_SHOP -> new GameShopFactory();
            case IT_COMPANY -> new ITCompanyFactory();
            case OTHER -> new GeneralBusinessFactory();
        };

        Business business = businessFactory.createBusiness(name, location, numWorkers, revenue);
        company.registerBusiness(business);
        return business;
    }

    public void removeBusiness(Business business) {
        company.removeBusiness(business);
    }

    /** Builds a department with the Builder, adds it to the business and returns it. */
    public Department addDepartment(Business business, String departmentName, int numWorkers,
                                    String manager, double budget, String socialMedia) {
        Department department = new Department.Builder()
                .depName(departmentName)
                .numWorkers(numWorkers)
                .manager(manager)
                .budget(budget)
                .socialMedia(socialMedia)
                .build();

        business.addDepartment(department);
        return department;
    }

    public void removeDepartment(Business business, Department department) {
        business.removeDepartment(department);
    }

    public List<Business> getBusinesses() {
        return company.getBusinesses();
    }

    /** Observer: subscribe to events from the company and all of its businesses. */
    public void addListener(BusinessListener listener) {
        company.addListener(listener);
    }

    /** Strategy: the caller decides the report format by passing a strategy. */
    public void printReport(ReportStrategy strategy, Output output) {
        if (strategy == null) {
            throw new IllegalArgumentException("Report strategy is required.");
        }
        strategy.print(company.getBusinesses(), output);
    }
}
