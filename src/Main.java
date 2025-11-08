import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;



    public static List<TemperaturaApp.TemperatureRecord> loadData(String filePath) throws IOException {
        List<TemperaturaApp.TemperatureRecord> records = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); // Saltar encabezado
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String city = parts[0].trim();
                    String dateStr = parts[1].trim();
                    double temp = Double.parseDouble(parts[2].trim());
                    records.add(new TemperaturaApp.TemperatureRecord(city, dateStr, temp));
                }
            }
        }
        return records;
    }

    public static void main(String[] args) {
        try {
            List<TemperaturaApp.TemperatureRecord> records = loadData("Temperaturas.csv");
            Scanner scanner = new Scanner(System.in);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            while (true) {
                System.out.println("\nOpciones:");
                System.out.println("1. Mostrar gráfica de barras con promedio de temperatura por ciudad en un rango de fechas");
                System.out.println("2. Indicar la ciudad más calurosa y la menos calurosa para una fecha específica");
                System.out.println("3. Salir");
                System.out.print("Seleccione una opción: ");
                int opcion = scanner.nextInt();
                scanner.nextLine(); // Consumir newline

                if (opcion == 3) {
                    break;
                } else if (opcion == 1) {
                    System.out.print("Ingrese fecha de inicio (dd/MM/yyyy): ");
                    String startStr = scanner.nextLine();
                    LocalDate start = LocalDate.parse(startStr, formatter);

                    System.out.print("Ingrese fecha de fin (dd/MM/yyyy): ");
                    String endStr = scanner.nextLine();
                    LocalDate end = LocalDate.parse(endStr, formatter);

                    Map<String, Double> averages = records.stream()
                            .filter(r -> !r.date.isBefore(start) && !r.date.isAfter(end))
                            .collect(Collectors.groupingBy(r -> r.city, Collectors.averagingDouble(r -> r.temp)));

                    if (averages.isEmpty()) {
                        System.out.println("No hay datos en el rango especificado.");
                        continue;
                    }

                    // Gráfica de barras basada en texto (escalada a 50 caracteres máximos)
                    double maxAvg = averages.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
                    System.out.println("\nGráfica de barras (promedio de temperatura por ciudad):");
                    averages.entrySet().stream()
                            .sorted(Map.Entry.comparingByValue())
                            .forEach(entry -> {
                                int barLength = (int) (entry.getValue() / maxAvg * 50);
                                String bar = "*".repeat(barLength);
                                System.out.printf("%-15s: %5.1f °C %s%n", entry.getKey(), entry.getValue(), bar);
                            });
                } else if (opcion == 2) {
                    System.out.print("Ingrese la fecha (dd/MM/yyyy): ");
                    String dateStr = scanner.nextLine();
                    LocalDate date = LocalDate.parse(dateStr, formatter);

                    List<TemperaturaApp.TemperatureRecord> dayRecords = records.stream()
                            .filter(r -> r.date.equals(date))
                            .toList();

                    if (dayRecords.isEmpty()) {
                        System.out.println("No hay datos para la fecha especificada.");
                        continue;
                    }

                    double maxTemp = dayRecords.stream().mapToDouble(r -> r.temp).max().getAsDouble();
                    double minTemp = dayRecords.stream().mapToDouble(r -> r.temp).min().getAsDouble();

                    List<String> hottestCities = dayRecords.stream()
                            .filter(r -> r.temp == maxTemp)
                            .map(r -> r.city)
                            .collect(Collectors.toList());

                    List<String> coldestCities = dayRecords.stream()
                            .filter(r -> r.temp == minTemp)
                            .map(r -> r.city)
                            .collect(Collectors.toList());

                    System.out.println("\nCiudad(es) más calurosa(s): " + String.join(", ", hottestCities) + " con " + maxTemp + " °C");
                    System.out.println("Ciudad(es) menos calurosa(s): " + String.join(", ", coldestCities) + " con " + minTemp + " °C");
                } else {
                    System.out.println("Opción inválida.");
                }
            }
        } catch (Exception e) {
            System.out.println(STR."Error: \{e.getMessage()}");
        }
    }
