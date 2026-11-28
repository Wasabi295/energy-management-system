package ro.tuc.ds2026.monitoring.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // coada in care simulatorul trimite masuratorile
    @Bean
    public Queue measurementsQueue(@Value("${measurements.queue}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public TopicExchange syncExchange(@Value("${sync.exchange}") String name) {
        return new TopicExchange(name);
    }

    // coada de sincronizare a monitoring-service: primeste doar evenimentele despre device-uri
    @Bean
    public Queue syncQueue(@Value("${sync.queue}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public Binding deviceEventsBinding(Queue syncQueue, TopicExchange syncExchange) {
        return BindingBuilder.bind(syncQueue).to(syncExchange).with("device.*");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
