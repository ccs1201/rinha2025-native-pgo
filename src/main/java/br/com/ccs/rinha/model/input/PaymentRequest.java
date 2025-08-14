package br.com.ccs.rinha.model.input;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public final class PaymentRequest {
    public BigDecimal amount;
    public long requestedAt;
    public boolean isDefault;
    public byte[] requestData;
    private byte[] postData;
    private boolean parsed;

    public PaymentRequest(byte[] requestData) {
        this.requestData = requestData;
    }

    private static final byte[] AMOUNT_PATTERN = "\"amount\":".getBytes(StandardCharsets.UTF_8);

    private void parse(boolean isDefault) {
        int amountStart = findPattern(postData, AMOUNT_PATTERN) + AMOUNT_PATTERN.length;

        while (postData[amountStart] == ' ' || postData[amountStart] == '\t') amountStart++;

        int amountEnd = amountStart;

        while (amountEnd < postData.length &&
                ((postData[amountEnd] >= '0' && postData[amountEnd] <= '9') ||
                        postData[amountEnd] == '.' || postData[amountEnd] == '-')) {
            amountEnd++;
        }

        String amountStr = new String(postData, amountStart, amountEnd - amountStart, StandardCharsets.UTF_8);
        this.amount = new BigDecimal(amountStr);

        String json = new String(postData, StandardCharsets.UTF_8);
        int timestampStart = 16;
        int timestampEnd = json.lastIndexOf('Z') + 1;
        this.requestedAt = Instant.parse(json.substring(timestampStart, timestampEnd)).toEpochMilli();
        this.isDefault = isDefault;
    }

    private int findPattern(byte[] data, byte[] pattern) {
        outer:
        for (int i = 0; i <= data.length - pattern.length; i++) {
            for (int j = 0; j < pattern.length; j++) {
                if (data[i + j] != pattern[j]) {
                    continue outer;
                }
            }
            return i;
        }
        return -1;
    }

    public PaymentRequest parseToDefault() {
        if (!parsed) {
            parse(true);
            parsed = true;
            return this;
        }

        this.isDefault = true;
        return this;
    }

    public PaymentRequest parseToFallback() {
        if (!parsed) {
            parse(false);
            parsed = true;
            return this;
        }

        this.isDefault = false;
        return this;
    }


    private static final byte[] REQUESTED_AT_PREFIX = "{\"requestedAt\":\"".getBytes(StandardCharsets.UTF_8);
    private static final byte[] REQUESTED_AT_SUFFIX = "\",".getBytes(StandardCharsets.UTF_8);

    private static final ThreadLocal<ByteBuffer> BUFFER = ThreadLocal.withInitial(() -> ByteBuffer.allocate(512));
    private static final ThreadLocal<StringBuilder> STRING_BUILDER = ThreadLocal.withInitial(() -> new StringBuilder(64));
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_DATE_TIME.withZone(ZoneOffset.UTC);

    public byte[] getPostData() {
        if (postData == null) {
            ByteBuffer buffer = BUFFER.get().clear();
            StringBuilder sb = STRING_BUILDER.get();
            sb.setLength(0);

            buffer.put(REQUESTED_AT_PREFIX);

            Instant now = Instant.ofEpochMilli(System.currentTimeMillis());
            FORMATTER.formatTo(now, sb);
            buffer.put(sb.toString().getBytes(StandardCharsets.UTF_8));

            buffer.put(REQUESTED_AT_SUFFIX);
            buffer.put(requestData, 1, requestData.length - 1);

            byte[] result = new byte[buffer.position()];
            buffer.flip();
            buffer.get(result);
            postData = result;
        }

        return postData;
    }
}
