package org.example.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.example.backend.common.result.Result;
import org.example.backend.dto.ReviewCreateRequest;
import org.example.backend.security.LoginUserContext;
import org.example.backend.service.ReviewService;
import org.example.backend.vo.ReviewResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(final ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public Result<ReviewResponse> create(@Valid @RequestBody final ReviewCreateRequest request) {
        return Result.success(reviewService.createReview(LoginUserContext.getUserId(), request));
    }

    @GetMapping("/user/{userId}")
    public Result<List<ReviewResponse>> userReviews(@PathVariable final Integer userId) {
        return Result.success(reviewService.listUserReviews(userId));
    }
}
