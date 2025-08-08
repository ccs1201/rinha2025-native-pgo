package br.com.ccs.rinha.handler;

import br.com.ccs.rinha.workers.PaymentsQueue;
import io.undertow.server.HttpHandler;
import io.undertow.server.HttpServerExchange;

public class PaymentsHandler implements HttpHandler {

    @Override
    public void handleRequest(HttpServerExchange exchange) {
        exchange.getRequestReceiver().receiveFullBytes((ex, data) -> {
            exchange.setStatusCode(202);
            exchange.endExchange();
            PaymentsQueue.offer(data);
        });
    }
}