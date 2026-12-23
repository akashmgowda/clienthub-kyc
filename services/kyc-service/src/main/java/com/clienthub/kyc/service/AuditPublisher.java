package com.clienthub.kyc.service;

import com.clienthub.kyc.repository.AuditOutboxRepository;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class AuditPublisher {
    private static final Logger log=LoggerFactory.getLogger(AuditPublisher.class);
    private final AuditOutboxRepository outbox;
    private final RestClient client;
    public AuditPublisher(AuditOutboxRepository outbox,@Value("${audit.url}") String url,@Value("${audit.key}") String key) {
        this.outbox=outbox;
        var factory=new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.client=RestClient.builder().baseUrl(url).defaultHeader("X-Audit-Key",key).requestFactory(factory).build();
    }
    @Scheduled(fixedDelayString="${audit.poll-ms:3000}")
    public void publish() {
        for(var item:outbox.pending()) {
            var event=item.event();
            try {
                client.post().uri("/internal/audit").body(event).retrieve().toBodilessEntity();
                outbox.delivered(event.id());
            } catch(RestClientException e) {
                long delay=Math.min(300,1L << Math.min(item.attempts()+1,8));
                outbox.retry(event.id(),delay);
                log.warn("Audit delivery failed for event {}; will retry",event.id());
            }
        }
    }
}
