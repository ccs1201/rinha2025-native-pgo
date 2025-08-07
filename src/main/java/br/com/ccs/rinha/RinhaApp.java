package br.com.ccs.rinha;

import br.com.ccs.rinha.handler.PathHandler;
import br.com.ccs.rinha.workers.PaymentProcessorWorker;
import io.undertow.Undertow;

import java.util.Objects;
import java.util.logging.Logger;

public class RinhaApp {

    private static final Logger log = Logger.getLogger(RinhaApp.class.getSimpleName());

    public static void main(String[] args) {
        System.setProperty("org.xnio.Options.JMX", "false");
        var envPort = System.getProperty("SERVER_PORT", "9999");
        var serverIOThreads = Integer.parseInt(System.getProperty("SERVER_IO_THREADS", "2"));
        var serverWorkerThreads = Integer.parseInt(System.getProperty("SERVER_WORKER_THREADS", "8"));
        int serverPort = Objects.isNull(envPort) ? 8080 : Integer.parseInt(envPort);

        log.info("Starting server on port " + serverPort);
        printMsg(5);

        Undertow server = Undertow.builder()
                .addHttpListener(serverPort, "0.0.0.0")
                .setHandler(new PathHandler().getHandlers())
                .setIoThreads(serverIOThreads)
                .setWorkerThreads(serverWorkerThreads)
                .setDirectBuffers(true)
                .setBufferSize(256)
                .build();
        server.start();
        PaymentProcessorWorker.start();
        printMsg(1);
        log.info("Server started! Let's play @RinhaDeBackend");

    }

    private static void printMsg(int sleep) {
        var msg = """
                
                 ##########     (Si vis pacem, para bellum)     ##########
                >>> ccs1201 follow on linkedisney -> https://www.linkedin.com/in/ccs1201/
                >>> follow on github -> https://github.com/ccs1201
                """;
        System.out.println(msg);
        try {
            Thread.sleep(sleep * 1000L);
        } catch (Exception e) {
            log.info("Isto realmente não deveria acontece :( " + e.getMessage());
        }
    }

}
