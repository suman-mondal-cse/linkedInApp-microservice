package post_service.event.event;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PostLikeEvent {
    Long postId;
    Long creatorId;
    Long likeByUserId;
}
