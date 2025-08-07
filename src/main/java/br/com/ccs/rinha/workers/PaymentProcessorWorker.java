package br.com.ccs.rinha.workers;

import br.com.ccs.rinha.service.PaymentProcessorClient;

import java.util.logging.Logger;


public class PaymentProcessorWorker {

    private static final Logger log = Logger.getLogger(PaymentProcessorWorker.class.getSimpleName());
    private static final PaymentProcessorClient client = PaymentProcessorClient.getInstance();

    private PaymentProcessorWorker() {
    }

    public static void start() {
        var workers = Integer.parseInt(System.getProperty("PAYMENT_PROCESSOR_WORKERS", "10"));

        for (int i = 0; i < workers; i++) {
            startWorker(i);
        }

        log.info("Payment processor workers: " + workers);
    }

    private static void startWorker(int wokerIndex) {
        Thread.ofVirtual().name("payment-processor-" + wokerIndex).start(() -> {
            log.info("Payment processor worker started: " + wokerIndex);
            while (true) {
                try {
                    client.processPayment(PaymentsQueue.peek());
                } catch (InterruptedException e) {
                    log.info("Payment Worker error: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }
}
