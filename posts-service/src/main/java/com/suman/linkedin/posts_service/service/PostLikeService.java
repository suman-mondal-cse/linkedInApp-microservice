package com.suman.linkedin.posts_service.service;

import com.suman.linkedin.posts_service.auth.UserContextHolder;
import com.suman.linkedin.posts_service.auth.UserInterceptor;
import com.suman.linkedin.posts_service.common.Constants;
import com.suman.linkedin.posts_service.entity.Post;
import com.suman.linkedin.posts_service.entity.PostLike;
import com.suman.linkedin.posts_service.event.PostLikeEvent;
import com.suman.linkedin.posts_service.exception.BadRequestException;
import com.suman.linkedin.posts_service.exception.ResourceNotFoundException;
import com.suman.linkedin.posts_service.repository.PostLikeRepository;
import com.suman.linkedin.posts_service.repository.PostsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostLikeService {
    private final PostLikeRepository postLikeRepository;
    private final PostsRepository postsRepository;
    private final KafkaTemplate<Long, PostLikeEvent> kafkaTemplate;

    public void likePost(Long postId){
        Long userId = UserContextHolder.getCurrentUserId();
        log.info("Attempting to like the post with id: {}", postId);
        Post post = postsRepository.findById(postId).orElseThrow(
                ()-> new ResourceNotFoundException("Post not found with id:" +postId)
        );

        boolean alreadyLiked = postLikeRepository.existsByUserIdAndPostId(userId, postId);
        if (alreadyLiked) throw new BadRequestException("Can't like the same post again.");

        PostLike postLike = new PostLike();
        postLike.setPostId(postId);
        postLike.setUserId(userId);

        postLikeRepository.save(postLike);
        log.info("Post with id: {} liked successfully.", postId);
        PostLikeEvent postLikeEvent = PostLikeEvent.builder()
                .postId(postId)
                .likeByUserId(userId)
                .creatorId(post.getUserId())
                .build();
        kafkaTemplate.send(Constants.POST_LIKE_TOPIC,postId, postLikeEvent);
    }


    public void unlikePost(Long postId) {
        Long userId = UserContextHolder.getCurrentUserId();
        log.info("Attempting to unlike the post with id: {}", postId);
        boolean exists = postsRepository.existsById(postId);
        if (!exists) throw new ResourceNotFoundException("Post not found with id: "+postId);

        boolean alreadyLiked = postLikeRepository.existsByUserIdAndPostId(userId, postId);
        if (!alreadyLiked) throw new BadRequestException("Can't unlike the post which is not liked.");

        postLikeRepository.deleteByUserIdAndPostId(userId, postId);

        log.info("Post with id: {} unliked successfully.", postId);
    }
}
