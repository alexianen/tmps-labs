package report;

import model.Business;
import model.ReportStrategy;
import output.Output;

import java.util.List;
import java.util.Locale;

/** Machine-readable report: one CSV row per business. */
public class CsvReportStrategy implements ReportStrategy {
    @Override
    public void print(List<Business> businesses, Output output) {
        output.println("type,name,location,workers,revenue,departments");
        for (Business b : businesses) {
            output.println(String.join(",",
                    escape(b.getType()),
                    escape(b.getName()),
                    escape(b.getLocation()),
                    String.valueOf(b.getNumWorkers()),
                    String.format(Locale.ROOT, "%.2f", b.getRevenue()),
                    String.valueOf(b.getDepartments().size())));
        }
    }

    /** Wraps a value in quotes when it contains a comma, a quote or a line break. */
    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
