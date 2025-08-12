package com.activemq.mq.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.ActiveMQPrefetchPolicy;
import org.apache.activemq.RedeliveryPolicy;
import org.apache.activemq.broker.region.policy.RedeliveryPolicyMap;
import org.apache.activemq.command.ActiveMQQueue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.listener.DefaultMessageListenerContainer;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageType;

@Configuration
@Slf4j
public class ActiveMqConfig {

    @Bean
    public RedeliveryPolicy redeliveryPolicy() {
        RedeliveryPolicy p = new RedeliveryPolicy();
        p.setMaximumRedeliveries(5);
        p.setInitialRedeliveryDelay(2000);
        p.setBackOffMultiplier(2);
        p.setUseExponentialBackOff(true);
        return p;
    }

    @Bean
    public ActiveMQConnectionFactory activeMQConnectionFactory(RedeliveryPolicy policy) {
        ActiveMQConnectionFactory f =
                new ActiveMQConnectionFactory("failover:(tcp://localhost:61616)?maxReconnectAttempts=-1&initialReconnectDelay=100&randomize=false");
        f.setNonBlockingRedelivery(true);
        f.setRedeliveryPolicy(policy);
        RedeliveryPolicyMap map = new RedeliveryPolicyMap();
        map.put(new ActiveMQQueue("card.print.queue"), policy);
        f.setRedeliveryPolicyMap(map);
        ActiveMQPrefetchPolicy prefetch = new ActiveMQPrefetchPolicy();
        prefetch.setQueuePrefetch(10);
        f.setPrefetchPolicy(prefetch);
        return f;
    }

    @Bean
    public MappingJackson2MessageConverter jacksonConverter() {
        MappingJackson2MessageConverter c = new MappingJackson2MessageConverter();
        c.setTargetType(MessageType.TEXT);
        c.setTypeIdPropertyName("_type");
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        objectMapper.enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES);
        c.setObjectMapper(objectMapper);
        return c;
    }

    @Bean
    public JmsTemplate jmsTemplate(ActiveMQConnectionFactory cf, MappingJackson2MessageConverter conv) {
        JmsTemplate j = new JmsTemplate(cf);
        j.setMessageConverter(conv);
        j.setDeliveryPersistent(true);
        j.setExplicitQosEnabled(true);
        return j;
    }

    @Bean
    public DefaultJmsListenerContainerFactory jmsListenerContainerFactory(ActiveMQConnectionFactory cf,
                                                                          MappingJackson2MessageConverter conv) {
        DefaultJmsListenerContainerFactory f = new DefaultJmsListenerContainerFactory();
        f.setConnectionFactory(cf);
        f.setMessageConverter(conv);
        f.setSessionTransacted(true);
        f.setCacheLevel(DefaultMessageListenerContainer.CACHE_CONSUMER);
        f.setErrorHandler(t -> log.error("JMS Error", t));
        return f;
    }

}
