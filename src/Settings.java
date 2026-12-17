import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** The dollar rate lives in config.properties next to the app and is updated from the window. */
public class Settings {
    static final double DEFAULT_RATE = 50.0;
    static final Path FILE = Path.of("config.properties");

    static double usdToEgp() {
        Properties p = new Properties();
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
                p.load(r);
                double rate = Double.parseDouble(p.getProperty("usd_to_egp", "").trim());
                if (rate > 0 && rate < 100000) return rate;
            } catch (IOException | NumberFormatException e) {
                System.err.println("config.properties could not be read, using " + DEFAULT_RATE);
            }
        }
        return DEFAULT_RATE;
    }

    static void saveUsdToEgp(double rate) {
        Properties p = new Properties();
        p.setProperty("usd_to_egp", String.valueOf(rate));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Dollar price in Egyptian pounds");
        } catch (IOException e) {
            System.err.println("The dollar rate was not saved: " + e.getMessage());
        }
    }
}
