package com.suman.linkedin.posts_service.config;

import com.suman.linkedin.posts_service.common.Constants;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaTopicConfig {
    @Bean
    public NewTopic postCreatedTopic(){
        return new NewTopic(Constants.POST_CREATED_TOPIC,3, (short) 1);
    }

    @Bean
    public NewTopic postLikeTopic(){
        return new NewTopic(Constants.POST_LIKE_TOPIC, 3 , (short) 1);
    }
}
