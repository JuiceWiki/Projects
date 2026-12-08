import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/** Reads employee pay data from pay.csv and writes weekly pay to output.csv. */
public class PayrollProcessor {
    public static void main(String[] args) {
        Path inputFile = findInputFile(args);
        if (inputFile == null) {
            System.out.println("Error processing payroll: Could not find pay.csv "
                    + "in the workspace or under its subfolders.");
            return;
        }

        Path outputFile = inputFile.resolveSibling("output.csv");
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);

        try (BufferedReader reader = Files.newBufferedReader(inputFile);
             BufferedWriter writer = Files.newBufferedWriter(outputFile)) {

            writer.write("EmpID,PayRate,HoursWorked,WeeklyPay");
            writer.newLine();

            String inputLine = reader.readLine();
            if (inputLine != null
                    && inputLine.toLowerCase(Locale.ROOT).contains("empid")) {
                inputLine = reader.readLine();
            }

            while (inputLine != null) {
                if (!inputLine.trim().isEmpty()) {
                    String[] fields = inputLine.split(",");

                    if (fields.length != 3) {
                        throw new IllegalArgumentException(
                            "Invalid pay record: " + inputLine);
                    }

                    String empID = fields[0].trim();
                    double payRate = Double.parseDouble(fields[1].trim());
                    double hoursWorked = Double.parseDouble(fields[2].trim());

                    double weeklyPay;
                    if (hoursWorked <= 40) {
                        weeklyPay = payRate * hoursWorked;
                    } else {
                        weeklyPay = (payRate * 40)
                                  + (payRate * 1.5 * (hoursWorked - 40));
                    }

                    String outputLine = empID + ","
                                      + payRate + ","
                                      + hoursWorked + ","
                                      + currency.format(weeklyPay);
                    writer.write(outputLine);
                    writer.newLine();
                }

                inputLine = reader.readLine();
            }

            System.out.println("Payroll processing complete. Output written to " + outputFile);
        } catch (IOException | IllegalArgumentException exception) {
            System.out.println("Error processing payroll: " + exception.getMessage());
        }
    }

    private static Path findInputFile(String[] args) {
        if (args.length > 0) {
            Path supplied = Path.of(args[0]);
            if (Files.isRegularFile(supplied)) {
                return supplied.toAbsolutePath().normalize();
            }
            return null;
        }

        Path searchRoot = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        try (Stream<Path> paths = Files.walk(searchRoot)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().equalsIgnoreCase("pay.csv"))
                    .findFirst()
                    .map(path -> path.toAbsolutePath().normalize())
                    .orElse(null);
        } catch (IOException exception) {
            return null;
        }
    }
}
