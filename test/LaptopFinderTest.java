import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class LaptopFinderTest {
    static final String STORE = """
        {"products":[
          {"title":"Apple MacBook Pro 14 Inch Space Grey","price":1999.99},
          {"title":"Asus Zenbook Pro Dual Screen Laptop","price":1799.99},
          {"title":"Huawei Matebook X Pro","price":1399.99},
          {"title":"Lenovo Yoga 920","price":1099.99},
          {"title":"New DELL XPS 13 9300 Laptop","price":1499.99},
          {"title":"Some New Laptop","price":500}
        ]}""";

    static List<String> names(double budget, String usage) throws Exception {
        var all = LaptopFinder.parse(STORE, LaptopFinder.loadSpecs(), 50);
        return LaptopFinder.choose(all, budget, usage).stream().map(Laptop::getTypeName).toList();
    }

    @Test
    void usageChangesTheResults() throws Exception {
        assertEquals(List.of("Asus Zenbook Pro Dual Screen Laptop", "Huawei Matebook X Pro"), names(200000, "Gaming"));
        assertEquals(4, names(200000, "Work").size());
        assertEquals("Lenovo Yoga 920", names(200000, "Student").get(0));
        assertFalse(names(200000, "Student").contains("Asus Zenbook Pro Dual Screen Laptop"));
    }

    @Test
    void budgetAndRateApply() throws Exception {
        assertEquals(List.of("Lenovo Yoga 920"), names(55000, "Student"));
        var dearer = LaptopFinder.parse(STORE, LaptopFinder.loadSpecs(), 60);
        assertTrue(LaptopFinder.choose(dearer, 55000, "Student").isEmpty());
    }

    @Test
    void unknownLaptopIsNotGivenInventedSpecs() throws Exception {
        var all = LaptopFinder.parse(STORE, LaptopFinder.loadSpecs(), 50);
        Laptop unknown = all.get(5);
        assertEquals("Not listed", unknown.getCpu());
        assertEquals("Not listed", unknown.getRam());
    }
}
