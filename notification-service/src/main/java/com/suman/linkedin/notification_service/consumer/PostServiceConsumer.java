package com.suman.linkedin.notification_service.consumer;

import com.suman.linkedin.notification_service.clients.ConnectionsClient;
import com.suman.linkedin.notification_service.common.Constants;
import com.suman.linkedin.notification_service.dto.PersonDto;
import com.suman.linkedin.notification_service.entity.Notification;
import com.suman.linkedin.notification_service.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import post_service.event.PostCreatedEvent;
import post_service.event.PostLikeEvent;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostServiceConsumer {
    private final ConnectionsClient connectionsClient;
    private final NotificationRepository notificationRepository;

    @KafkaListener(topics = Constants.POST_CREATED_TOPIC)
    public void handlePostCreated(PostCreatedEvent postCreatedEvent){
        log.info("Sending Notification: handlePostCreated: {}", postCreatedEvent);
        List<PersonDto> connections = connectionsClient.getFirstConnections(postCreatedEvent.getCreatorId());

        for(PersonDto connection : connections){
            sendNotification(connection.getUserId(), "Your connection "+postCreatedEvent.getCreatorId()+" has created a post, Check it out");
        }

    }

    @KafkaListener(topics = Constants.POST_LIKE_TOPIC)
    public void handlePostLike(PostLikeEvent postLikeEvent){
        log.info("Sending Notification: handlePostLike: {}", postLikeEvent);
        String message = String.format("Your post, %d has been liked by %d", postLikeEvent.getPostId(), postLikeEvent.getLikeByUserId());
        sendNotification(postLikeEvent.getCreatorId(), message);
    }

    public void sendNotification(Long userId, String message){
        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setUserId(userId);
        notificationRepository.save(notification);
    }
}
