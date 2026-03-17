// === 1. ДЕКОРАТОР ПАТТЕРНІ (Сусындар мен Есептер) ===

// Сусындар интерфейсі [cite: 7]
interface Beverage {
    String getDescription();
    double cost();
}

// Негізгі сусындар [cite: 8, 20]
class Espresso implements Beverage {
    public String getDescription() { return "Espresso"; }
    public double cost() { return 1.99; }
}

class Latte implements Beverage {
    public String getDescription() { return "Latte"; }
    public double cost() { return 2.50; }
}

// Сусын декораторы [cite: 9, 10]
abstract class BeverageDecorator implements Beverage {
    protected Beverage beverage;
    public BeverageDecorator(Beverage beverage) { this.beverage = beverage; }
    public String getDescription() { return beverage.getDescription(); }
    public double cost() { return beverage.cost(); }
}

// Нақты қоспалар [cite: 11, 12, 21]
class Milk extends BeverageDecorator {
    public Milk(Beverage beverage) { super(beverage); }
    public String getDescription() { return beverage.getDescription() + ", Milk"; }
    public double cost() { return beverage.cost() + 0.30; }
}

class Syrup extends BeverageDecorator {
    public Syrup(Beverage beverage) { super(beverage); }
    public String getDescription() { return beverage.getDescription() + ", Syrup"; }
    public double cost() { return beverage.cost() + 0.40; }
}

// Есеп беру жүйесі [cite: 57, 58]
interface IReport {
    String generate();
}

class SalesReport implements IReport {
    public String generate() { return "Sales Data: [Order1: $100, Order2: $150]"; }
}

// Есеп декораторы [cite: 74]
abstract class ReportDecorator implements IReport {
    protected IReport report;
    public ReportDecorator(IReport report) { this.report = report; }
    public String generate() { return report.generate(); }
}

// Фильтрлеу және Экспорт [cite: 62, 65, 66]
class DateFilterDecorator extends ReportDecorator {
    public DateFilterDecorator(IReport report) { super(report); }
    public String generate() { return super.generate() + " | Filtered by Date"; }
}

class PdfExportDecorator extends ReportDecorator {
    public PdfExportDecorator(IReport report) { super(report); }
    public String generate() { return "PDF_HEADER\n" + super.generate() + "\nPDF_FOOTER"; }
}

// === 2. АДАПТЕР ПАТТЕРНІ (Төлемдер мен Логистика) ===

// Төлем интерфейсі [cite: 29, 37]
interface IPaymentProcessor {
    void processPayment(double amount);
}

class PayPalPaymentProcessor implements IPaymentProcessor {
    public void processPayment(double amount) { System.out.println("Processing $" + amount + " via PayPal"); }
}

// Сыртқы төлем жүйесі [cite: 32, 39]
class StripePaymentService {
    public void makeTransaction(double totalAmount) { System.out.println("Transaction of $" + totalAmount + " via Stripe"); }
}

// Stripe Адаптері [cite: 35, 40]
class StripePaymentAdapter implements IPaymentProcessor {
    private StripePaymentService service;
    public StripePaymentAdapter(StripePaymentService service) { this.service = service; }
    public void processPayment(double amount) { service.makeTransaction(amount); }
}

// Логистика интерфейсі [cite: 97]
interface IInternalDeliveryService {
    void deliverOrder(String orderId);
    String getDeliveryStatus(String orderId);
    double calculateCost(String orderId);
}

class InternalDeliveryService implements IInternalDeliveryService {
    public void deliverOrder(String orderId) { System.out.println("Delivering order " + orderId + " internally"); }
    public String getDeliveryStatus(String orderId) { return "In Transit"; }
    public double calculateCost(String orderId) { return 15.0; }
}

// Сыртқы логистика А [cite: 100]
class ExternalLogisticsServiceA {
    public void shipItem(int itemId) { System.out.println("Service A shipping item #" + itemId); }
    public String trackShipment(int shipmentId) { return "Service A: Shipped"; }
}

// Логистика Адаптері [cite: 103, 117, 118]
class LogisticsAdapterA implements IInternalDeliveryService {
    private ExternalLogisticsServiceA serviceA;
    public LogisticsAdapterA(ExternalLogisticsServiceA service) { this.serviceA = service; }

    public void deliverOrder(String orderId) {
        try {
            serviceA.shipItem(Integer.parseInt(orderId));
        } catch (NumberFormatException e) {
            System.out.println("Logistics Error: Order ID must be numeric");
        }
    }
    public String getDeliveryStatus(String orderId) { return serviceA.trackShipment(Integer.parseInt(orderId)); }
    public double calculateCost(String orderId) { return 25.0; }
}

// Фабрика [cite: 106]
class DeliveryServiceFactory {
    public static IInternalDeliveryService getService(String type) {
        if (type.equalsIgnoreCase("internal")) return new InternalDeliveryService();
        if (type.equalsIgnoreCase("externalA")) return new LogisticsAdapterA(new ExternalLogisticsServiceA());
        return null;
    }
}


public class Main {
    public static void main(String[] args) {
        System.out.println("--- Decorator Test ---");
        Beverage coffee = new Syrup(new Milk(new Latte()));
        System.out.println("Order: " + coffee.getDescription() + " | Cost: $" + coffee.cost());

        IReport report = new PdfExportDecorator(new DateFilterDecorator(new SalesReport()));
        System.out.println("Report:\n" + report.generate());

        System.out.println("\n--- Adapter Test ---");
        IPaymentProcessor payment = new StripePaymentAdapter(new StripePaymentService());
        payment.processPayment(250.0);

        IInternalDeliveryService delivery = DeliveryServiceFactory.getService("externalA");
        if (delivery != null) {
            delivery.deliverOrder("999");
            System.out.println("Status: " + delivery.getDeliveryStatus("999"));
            System.out.println("Cost: $" + delivery.calculateCost("999"));
        }
    }
}