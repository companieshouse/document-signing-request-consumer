package uk.gov.companieshouse.documentsigningrequestconsumer;

import consumer.exception.NonRetryableErrorException;
import org.springframework.stereotype.Component;

/**
 * Test implementation of {@link DocumentService} that always throws a {@link NonRetryableErrorException}.
 */
@Component("nonRetryableExceptionService")
class NonRetryableExceptionService implements DocumentService {

    @Override
    public void processMessage(ServiceParameters parameters) {
        throw new NonRetryableErrorException("Unable to handle message");
    }
}