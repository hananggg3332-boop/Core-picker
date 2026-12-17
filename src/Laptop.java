public class Laptop {
    static final String UNKNOWN = "Not listed";

    private final String typeName;
    private final Double price;
    private final String cpu;
    private final Integer ramGb;
    private final Double inches;
    private final String gpu;
    private final boolean dedicatedGpu;
    private final String memory;

    public Laptop(String typeName, Double price, String cpu, Integer ramGb, Double inches,
                  String gpu, boolean dedicatedGpu, String memory) {
        this.typeName = typeName;
        this.price = price;
        this.cpu = cpu;
        this.ramGb = ramGb;
        this.inches = inches;
        this.gpu = gpu;
        this.dedicatedGpu = dedicatedGpu;
        this.memory = memory;
    }

    // الـ Getters: الجافا إف إكس بيحتاجها عشان يعرض البيانات في الجدول
    public String getTypeName() { return typeName; }
    public Double getPrice() { return price; }
    public String getCpu() { return cpu == null ? UNKNOWN : cpu; }
    public String getRam() { return ramGb == null ? UNKNOWN : ramGb + " GB"; }
    public String getInches() { return inches == null ? UNKNOWN : inches + "\""; }
    public String getGpu() { return gpu == null ? UNKNOWN : gpu; }
    public String getMemory() { return memory == null ? UNKNOWN : memory; }

    public Integer ramGb() { return ramGb; }
    public Double screen() { return inches; }
    public boolean hasDedicatedGpu() { return dedicatedGpu; }
}
