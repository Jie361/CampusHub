package org.example.backend.service;

import java.util.List;
import org.example.backend.dto.ReviewCreateRequest;
import org.example.backend.vo.ReviewResponse;

public interface ReviewService {

    ReviewResponse createReview(Integer userId, ReviewCreateRequest request);

    List<ReviewResponse> listUserReviews(Integer userId);
}
