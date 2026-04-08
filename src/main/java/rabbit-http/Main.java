package rabbit_http;

import com.rabbitmq.client.*;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.io.OutputStream;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv("RABBITMQ_HOST");
        String port = System.getenv("RABBITMQ_PORT");
        String user = System.getenv("RABBITMQ_USER");
        String pass = System.getenv("RABBITMQ_PASSWORD");

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(host);
        factory.setPort(Integer.parseInt(port));
        factory.setUsername(user);
        factory.setPassword(pass);

        System.out.println("Connecting to RabbitMQ at " + host + ":" + port);
        try (Connection conn = factory.newConnection();
             Channel channel = conn.createChannel()) {
            channel.queueDeclare("test", false, false, false, null);
            channel.basicPublish("", "test", null, "ping".getBytes());
            System.out.println("* RabbitMQ connected");
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", exchange -> {
            String response = "Java + RabbitMQ is ready!";
            exchange.sendResponseHeaders(200, response.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        });
        server.start();
        System.out.println("* HTTP server on port 8080\n* Ready");
        Thread.currentThread().join();
    }
}
