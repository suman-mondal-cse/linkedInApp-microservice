package com.suman.linkedin.notification_service.consumer;

import com.suman.linkedin.notification_service.clients.ConnectionsClient;
import com.suman.linkedin.notification_service.common.Constants;
import com.suman.linkedin.notification_service.dto.PersonDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import post_service.event.event.PostCreatedEvent;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostServiceConsumer {
    private final ConnectionsClient connectionsClient;

    @KafkaListener(topics = Constants.POST_CREATED_TOPIC)
    public void handlePostCreated(PostCreatedEvent postCreatedEvent){
        List<PersonDto> connections = connectionsClient.getFirstConnections();
    }
}
