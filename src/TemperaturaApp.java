import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TemperaturaApp {

    static class TemperatureRecord {
        String city;
        LocalDate date;
        double temp;

        public TemperatureRecord(String city, String dateStr, double temp) {
            this.city = city;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            this.date = LocalDate.parse(dateStr, formatter);
            this.temp = temp;
        }
    }
}