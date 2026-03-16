
// =========================
// Composition root / Main
// =========================
public class Main {

    public static void main(String[] args) {

        OrderRepository repository = new InMemoryOrderRepository();
        InvoiceGenerator invoiceGenerator = new SimpleInvoiceGenerator();
        MessageSender messageSender = new EmailSender();
        DiscountPolicy discountPolicy = new PercentageDiscountPolicy(10);

        OrderService orderService = new OrderService(
                repository,
                invoiceGenerator,
                messageSender,
                discountPolicy);

        orderService.processOrder(1, 1000.0, "customer@example.com");
    }
}