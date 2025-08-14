package br.com.ccs.rinha.handler;

import br.com.ccs.rinha.repository.JdbcPaymentRepository;
import io.undertow.server.HttpHandler;
import io.undertow.server.HttpServerExchange;
import io.undertow.util.HttpString;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

public class PaymentsSummaryHandler implements HttpHandler {

    private static final String CONTENT_TYPE = "application/json";
    private static final HttpString CONTENT_TYPE_HEADER = new HttpString("Content-Type");

    private final JdbcPaymentRepository repository = JdbcPaymentRepository.getInstance();


    @Override
    public void handleRequest(HttpServerExchange exchange) {
        exchange.dispatch(httpServerExchange -> {
            OffsetDateTime from = null;
            OffsetDateTime to = null;

            if (httpServerExchange.getQueryParameters().isEmpty()) {
                from = OffsetDateTime.now().minusMinutes(5);
                to = OffsetDateTime.now();
            } else {
                from = OffsetDateTime.parse(httpServerExchange.getQueryParameters().get("from").getFirst());
                to = OffsetDateTime.parse(httpServerExchange.getQueryParameters().get("to").getFirst());
            }
            httpServerExchange.setStatusCode(200);
            httpServerExchange.getResponseHeaders().put(CONTENT_TYPE_HEADER, CONTENT_TYPE);

            httpServerExchange.getResponseSender()
                    .send(ByteBuffer
                            .wrap(repository.getSummary(from, to).toJson().getBytes(StandardCharsets.UTF_8)));
        });
    }
}