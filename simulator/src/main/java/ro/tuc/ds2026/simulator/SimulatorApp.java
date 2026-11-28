package ro.tuc.ds2026.simulator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;


public class SimulatorApp {

    private static final int STEP_MINUTES = 10;

    public static void main(String[] args) throws Exception {
        Properties config = loadConfig();
        
        String deviceId = args.length > 0 ? args[0] : config.getProperty("device.id");
        if (deviceId == null || deviceId.isBlank()) {
            System.out.println("Missing device id. Usage: java -jar device-simulator.jar <device-id>");
            return;
        }

        String queue = config.getProperty("rabbitmq.queue", "device-measurements");
        long sendIntervalMs = Long.parseLong(config.getProperty("send.interval.ms", "2000"));
        LocalDateTime time = startTime(config.getProperty("start.time", "today"));

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(config.getProperty("rabbitmq.host", "localhost"));
        factory.setPort(Integer.parseInt(config.getProperty("rabbitmq.port", "5672")));
        factory.setUsername(config.getProperty("rabbitmq.username", "ems"));
        factory.setPassword(config.getProperty("rabbitmq.password", "ems"));

        ObjectMapper mapper = new ObjectMapper();
        ConsumptionGenerator generator = new ConsumptionGenerator();
        AMQP.BasicProperties messageProperties = new AMQP.BasicProperties.Builder()
                .contentType("application/json")
                .deliveryMode(2)
                .build();

        try (Connection connection = factory.newConnection(); Channel channel = connection.createChannel()) {
            channel.queueDeclare(queue, true, false, false, null);
            System.out.printf("Simulator started for device %s (base load %.3f kWh), sending to queue '%s'%n",
                    deviceId, generator.getBaseLoad(), queue);

            while (true) {
                Map<String, Object> measurement = new LinkedHashMap<>();
                measurement.put("timestamp", time.toInstant(ZoneOffset.UTC).toEpochMilli());
                measurement.put("device_id", deviceId);
                measurement.put("measurement_value", generator.next(time.getHour()));

                String json = mapper.writeValueAsString(measurement);
                channel.basicPublish("", queue, messageProperties, json.getBytes(StandardCharsets.UTF_8));
                System.out.println(time + " -> " + json);

                time = time.plusMinutes(STEP_MINUTES);
                Thread.sleep(sendIntervalMs);
            }
        }
    }

    
    private static LocalDateTime startTime(String value) {
        if ("today".equalsIgnoreCase(value)) {
            return LocalDate.now(ZoneOffset.UTC).atStartOfDay();
        }
        if ("now".equalsIgnoreCase(value)) {
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MINUTES);
            return now.minusMinutes(now.getMinute() % STEP_MINUTES);
        }
        return LocalDateTime.parse(value);
    }

    
    private static Properties loadConfig() throws IOException {
        Properties properties = new Properties();
        Path external = Path.of("config.properties");
        try (InputStream in = Files.exists(external)
                ? new FileInputStream(external.toFile())
                : SimulatorApp.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                properties.load(in);
            }
        }
        return properties;
    }
}
