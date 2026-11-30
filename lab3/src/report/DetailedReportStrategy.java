package report;

import model.Business;
import model.ReportStrategy;
import output.Output;

import java.util.List;

/** Full report: complete summary of every business followed by its workers doing their work. */
public class DetailedReportStrategy implements ReportStrategy {
    @Override
    public void print(List<Business> businesses, Output output) {
        output.println("Company businesses:");
        output.println("");
        if (businesses.isEmpty()) {
            output.println("No businesses registered.");
            return;
        }
        for (int i = 0; i < businesses.size(); i++) {
            Business business = businesses.get(i);
            output.println("---- " + (i + 1) + " ----");
            business.printSummary(output);
            output.println("");
            business.performWork(output);
            output.println("");
        }
    }
}
