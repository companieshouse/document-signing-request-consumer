package uk.gov.companieshouse.documentsigningrequestconsumer;

import static uk.gov.companieshouse.documentsigningrequestconsumer.Application.APPLICATION_NAME_SPACE;

import java.util.Map;
import org.apache.kafka.clients.producer.ProducerInterceptor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import uk.gov.companieshouse.documentsigning.SignDigitalDocument;
import uk.gov.companieshouse.logging.Logger;
import uk.gov.companieshouse.logging.LoggerFactory;

/**
 * Routes a message to the invalid letter topic if a non-retryable error has been thrown during message processing.
 */
public class InvalidMessageRouter implements ProducerInterceptor<String, SignDigitalDocument> {

    private static final Logger logger = LoggerFactory.getLogger(APPLICATION_NAME_SPACE);

    private MessageFlags messageFlags;
    private String invalidMessageTopic;

    @Override
    public ProducerRecord<String, SignDigitalDocument> onSend(final ProducerRecord<String, SignDigitalDocument> producerRecord) {
        logger.trace("onSend() method called.");

        if (messageFlags.isRetryable()) {
            messageFlags.destroy();
            return producerRecord;
        } else {
            return new ProducerRecord<>(this.invalidMessageTopic, producerRecord.key(), producerRecord.value());
        }
    }

    @Override
    public void onAcknowledgement(final RecordMetadata metadata, final Exception exception) {
        // Method must be implemented, but no intervention is required here.
        logger.trace("onAcknowledgement() method called.");
    }

    @Override
    public void close() {
        // Method must be implemented, but no intervention is required here.
        logger.trace("close() method called.");
    }

    @Override
    public void configure(final Map<String, ?> configs) {
        logger.trace("configure() method called.");

        this.messageFlags = (MessageFlags) configs.get("message.flags");
        this.invalidMessageTopic = (String) configs.get("invalid.message.topic");
    }
}
