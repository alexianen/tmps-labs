import command.AddDepartmentCommand;
import command.Command;
import command.CommandHistory;
import command.OpenBusinessCommand;
import facade.BusinessType;
import facade.CompanyFacade;
import model.Business;
import model.ReportStrategy;
import observer.LogListener;
import observer.StatisticsListener;
import output.ConsoleOutput;
import output.Output;
import output.PrefixOutput;
import output.TimestampOutput;
import report.CompactReportStrategy;
import report.CsvReportStrategy;
import report.DetailedReportStrategy;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Output console = new ConsoleOutput();
        CompanyFacade company = new CompanyFacade();

        // Command: every undoable user action is executed through this history (the invoker).
        CommandHistory history = new CommandHistory();

        // Observer: two listeners subscribe once, and are then notified about every change.
        StatisticsListener statistics = new StatisticsListener();
        company.addListener(new LogListener(new PrefixOutput(console, "[event] ")));
        company.addListener(statistics);

        console.println("Welcome to the company manager.");

        boolean running = true;
        while (running) {
            console.println("");
            console.println("Menu:");
            console.println("1. Open a business");
            console.println("2. Add a department to a business");
            console.println("3. Undo last action");
            console.println("4. Print report");
            console.println("5. Quit");

            switch (scanner.nextLine().trim()) {
                case "1" -> openBusiness(scanner, console, company, history);
                case "2" -> addDepartment(scanner, console, company, history);
                case "3" -> undo(console, history);
                case "4" -> printReport(scanner, console, company);
                case "5" -> running = false;
                default -> console.println("Unknown option.");
            }
        }

        console.println("");
        statistics.printSummary(console);
    }

    private static void openBusiness(Scanner scanner, Output console,
                                     CompanyFacade company, CommandHistory history) {
        console.println("Choose business type:");
        console.println("1. Restaurant");
        console.println("2. Game Shop");
        console.println("3. IT Company");
        console.println("4. Other");

        BusinessType type = switch (scanner.nextLine().trim()) {
            case "1" -> BusinessType.RESTAURANT;
            case "2" -> BusinessType.GAME_SHOP;
            case "3" -> BusinessType.IT_COMPANY;
            default -> BusinessType.OTHER;
        };

        console.println("Enter business name:");
        String name = scanner.nextLine();

        console.println("Enter location:");
        String location = scanner.nextLine();

        int workers = readInt(scanner, console, "Enter number of workers:");
        float revenue = (float) readDouble(scanner, console, "Enter revenue:");

        try {
            history.execute(new OpenBusinessCommand(company, type, name, location, workers, revenue));
        } catch (IllegalArgumentException e) {
            console.println(e.getMessage());
        }
    }

    private static void addDepartment(Scanner scanner, Output console,
                                      CompanyFacade company, CommandHistory history) {
        List<Business> businesses = company.getBusinesses();
        if (businesses.isEmpty()) {
            console.println("Open a business first.");
            return;
        }

        console.println("Choose a business:");
        for (int i = 0; i < businesses.size(); i++) {
            console.println((i + 1) + ". " + businesses.get(i).getName());
        }
        int index = readInt(scanner, console, "Business number:") - 1;
        if (index < 0 || index >= businesses.size()) {
            console.println("Invalid business number.");
            return;
        }
        Business business = businesses.get(index);

        console.println("Choose a department:");
        console.println("1. IT Department");
        console.println("2. Corporate Relations");
        console.println("3. Human Resources");
        console.println("4. Sales");
        console.println("5. Logistics");

        String departmentName = switch (scanner.nextLine().trim()) {
            case "1" -> "IT Department";
            case "2" -> "Corporate Relations";
            case "3" -> "Human Resources";
            case "4" -> "Sales";
            case "5" -> "Logistics";
            default -> "General Department";
        };

        int departmentWorkers = readInt(scanner, console, "How many workers can work in this department?");

        console.println("Enter department manager (press Enter to skip):");
        String manager = scanner.nextLine();

        console.println("Enter department budget (press Enter to skip):");
        String budgetInput = scanner.nextLine().trim();
        double budget = budgetInput.isEmpty() ? 0 : parseOrZero(budgetInput, console);

        console.println("Enter department social media (press Enter to skip):");
        String socialMedia = scanner.nextLine();

        try {
            history.execute(new AddDepartmentCommand(company, business, departmentName,
                    departmentWorkers, manager, budget, socialMedia));
        } catch (IllegalArgumentException e) {
            console.println(e.getMessage());
        }
    }

    private static void undo(Output console, CommandHistory history) {
        Optional<Command> undone = history.undoLast();
        if (undone.isPresent()) {
            console.println("Undid: " + undone.get().describe());
        } else {
            console.println("Nothing to undo.");
        }
    }

    private static void printReport(Scanner scanner, Output console, CompanyFacade company) {
        console.println("Choose report format:");
        console.println("1. Detailed");
        console.println("2. Compact");
        console.println("3. CSV");

        // Strategy: the report format is chosen at run time by picking an interchangeable object.
        ReportStrategy strategy;
        // Decorator: timestamps for human-readable reports.
        Output reportOutput = new TimestampOutput(console);

        switch (scanner.nextLine().trim()) {
            case "2" -> strategy = new CompactReportStrategy();
            case "3" -> {
                strategy = new CsvReportStrategy();
                reportOutput = console;   // CSV must stay clean, so no timestamps
            }
            default -> strategy = new DetailedReportStrategy();
        }

        company.printReport(strategy, reportOutput);
    }

    private static int readInt(Scanner scanner, Output console, String prompt) {
        while (true) {
            console.println(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                console.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(Scanner scanner, Output console, String prompt) {
        while (true) {
            console.println(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                console.println("Please enter a number.");
            }
        }
    }

    private static double parseOrZero(String text, Output console) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            console.println("Invalid budget, using 0.");
            return 0;
        }
    }
}
