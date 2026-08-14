package org.example.backend.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.backend.entity.Review;

@Mapper
public interface ReviewMapper {

    int insert(Review review);

    Review findByOrderIdAndReviewerId(
            @Param("orderId") Integer orderId,
            @Param("reviewerId") Integer reviewerId);

    List<Review> findByTargetUserId(@Param("targetUserId") Integer targetUserId);
}
