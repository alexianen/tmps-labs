package report;

import model.Business;
import model.ReportStrategy;
import output.Output;

import java.util.List;
import java.util.Locale;

/** Short report: one line per business. */
public class CompactReportStrategy implements ReportStrategy {
    @Override
    public void print(List<Business> businesses, Output output) {
        output.println("Company businesses (compact):");
        if (businesses.isEmpty()) {
            output.println("No businesses registered.");
            return;
        }
        for (int i = 0; i < businesses.size(); i++) {
            Business b = businesses.get(i);
            output.println((i + 1) + ". " + b.getName()
                    + " | " + b.getType()
                    + " | " + b.getLocation()
                    + " | " + b.getNumWorkers() + " workers"
                    + " | revenue " + String.format(Locale.ROOT, "%.2f", b.getRevenue())
                    + " | " + b.getDepartments().size() + " departments");
        }
    }
}
