package uk.gov.companieshouse.documentsigningrequestconsumer;

import consumer.exception.NonRetryableErrorException;
import consumer.exception.RetryableErrorException;
import org.jspecify.annotations.NonNull;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import uk.gov.companieshouse.documentsigning.SignDigitalDocument;
import uk.gov.companieshouse.logging.Logger;

/**
 * Consumes messages from the configured main Kafka topic.
 */
@Component
public class Consumer {

    private final DocumentService service;
    private final MessageFlags messageFlags;
    private final Logger logger;

    public Consumer(DocumentService service, MessageFlags messageFlags, Logger logger) {
        this.service = service;
        this.messageFlags = messageFlags;
        this.logger = logger;
    }

    /**
     * Consume a message from the main Kafka topic.
     *
     * @param message A message containing a payload.
     */
    @KafkaListener(
            id = "${consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory",
            topics = "${consumer.topic}",
            groupId = "${consumer.group-id}",
            autoStartup = "true"
    )
    @RetryableTopic(
            attempts = "${consumer.max-attempts}",
            autoCreateTopics = "false",
            backOff = @BackOff(delayString = "${consumer.backoff-delay}"),
            dltTopicSuffix = "-error",
            dltStrategy = DltStrategy.FAIL_ON_ERROR,
            include = RetryableErrorException.class
    )
    public void consume(final Message<@NonNull SignDigitalDocument> message) {
        logger.info("consume() method called.");
        try {
            SignDigitalDocument document = message.getPayload();
            ServiceParameters parameters = new ServiceParameters(document);

            service.processMessage(parameters);

        } catch (RetryableErrorException e) {
            messageFlags.setRetryable(true);
            throw e;

        } catch(NonRetryableErrorException e) {
            messageFlags.setRetryable(false);
            throw e;
        }
    }

}
