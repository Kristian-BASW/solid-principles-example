import java.util.ArrayList;
import java.util.List;

//region DOMAIN
// =========================
// DOMAIN
// =========================
class Order {

    private final int id;
    private final double amount;

    public Order(int id, double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }

        this.id = id;
        this.amount = amount;
    }

    public int getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }
}
// endregion

// region S + I
// =========================
// S + I:
// Small interfaces with one responsibility
// =========================
interface OrderRepository {
    void save(Order order);
}

interface InvoiceGenerator {
    String generate(Order order);
}

interface MessageSender {
    void send(String recipient, String message);
}

interface DiscountPolicy {
    double applyDiscount(double amount);
}

// endregion

// region O + L
// =========================
// O + L:
// New discount rules can be added without
// changing OrderService
// =========================
class NoDiscountPolicy implements DiscountPolicy {

    @Override
    public double applyDiscount(double amount) {
        return amount;
    }
}

class PercentageDiscountPolicy implements DiscountPolicy {

    private final double percentage;

    public PercentageDiscountPolicy(double percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }

        this.percentage = percentage;
    }

    @Override
    public double applyDiscount(double amount) {
        return amount - (amount * (percentage / 100.0));
    }
}

// endregion

// =========================
// Concrete implementations
// =========================
class InMemoryOrderRepository implements OrderRepository {

    private final List<Order> orders = new ArrayList<>();

    @Override
    public void save(Order order) {
        orders.add(order);
        System.out.println("Order saved: Id=" + order.getId() + ", Amount=" + order.getAmount());
    }
}

class SimpleInvoiceGenerator implements InvoiceGenerator {

    @Override
    public String generate(Order order) {
        return "Invoice for order #" + order.getId() + "\nTotal: " + order.getAmount();
    }
}

class EmailSender implements MessageSender {

    @Override
    public void send(String recipient, String message) {
        System.out.println("Sending email to " + recipient);
        System.out.println("Message:");
        System.out.println(message);
    }
}

// region S + D
// =========================
// S + D:
// OrderService handles the business flow
// and depends on abstractions
// =========================
class OrderService {

    private final OrderRepository orderRepository;
    private final InvoiceGenerator invoiceGenerator;
    private final MessageSender messageSender;
    private final DiscountPolicy discountPolicy;

    public OrderService(
            OrderRepository orderRepository,
            InvoiceGenerator invoiceGenerator,
            MessageSender messageSender,
            DiscountPolicy discountPolicy) {

        this.orderRepository = orderRepository;
        this.invoiceGenerator = invoiceGenerator;
        this.messageSender = messageSender;
        this.discountPolicy = discountPolicy;
    }

    public void processOrder(int orderId, double amount, String customerEmail) {

        double discountedAmount = discountPolicy.applyDiscount(amount);

        Order order = new Order(orderId, discountedAmount);

        orderRepository.save(order);

        String invoice = invoiceGenerator.generate(order);

        messageSender.send(customerEmail, invoice);
    }
}
// endregion
