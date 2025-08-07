package br.com.ccs.rinha.config;

import java.util.Objects;

public class SystemProperties {

    private static final String envPort = System.getProperty("SERVER_PORT", "8080");
    public static final int serverIOThreads = Integer.parseInt(System.getProperty("SERVER_IO_THREADS", "2"));
    public static final int serverWorkerThreads = Integer.parseInt(System.getProperty("SERVER_WORKER_THREADS", "8"));
    public static final int serverPort = Objects.isNull(envPort) ? 8080 : Integer.parseInt(envPort);

//    public static final
}
