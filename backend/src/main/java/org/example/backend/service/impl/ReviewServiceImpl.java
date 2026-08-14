package org.example.backend.service.impl;

import java.util.List;
import org.example.backend.common.result.CodeEnum;
import org.example.backend.dto.ReviewCreateRequest;
import org.example.backend.entity.NotificationType;
import org.example.backend.entity.Order;
import org.example.backend.entity.OrderStatus;
import org.example.backend.entity.Review;
import org.example.backend.entity.User;
import org.example.backend.exception.BusinessException;
import org.example.backend.mapper.OrderMapper;
import org.example.backend.mapper.ReviewMapper;
import org.example.backend.mapper.UserMapper;
import org.example.backend.service.CreditService;
import org.example.backend.service.NotificationService;
import org.example.backend.service.ReviewService;
import org.example.backend.util.ResponseConverter;
import org.example.backend.vo.ReviewResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final CreditService creditService;
    private final NotificationService notificationService;

    public ReviewServiceImpl(
            final ReviewMapper reviewMapper,
            final OrderMapper orderMapper,
            final UserMapper userMapper,
            final CreditService creditService,
            final NotificationService notificationService) {
        this.reviewMapper = reviewMapper;
        this.orderMapper = orderMapper;
        this.userMapper = userMapper;
        this.creditService = creditService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public ReviewResponse createReview(final Integer userId, final ReviewCreateRequest request) {
        if (request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new BusinessException(CodeEnum.REVIEW_FAIL);
        }
        Order order = orderMapper.findById(request.getOrderId());
        if (order == null) {
            throw new BusinessException(CodeEnum.ORDER_NOT_EXIST);
        }
        if (order.getStatus() != OrderStatus.FINISHED) {
            throw new BusinessException(CodeEnum.ORDER_STATUS_INVALID);
        }
        Integer targetUserId = resolveTargetUserId(userId, request, order);
        if (targetUserId.equals(userId)) {
            throw new BusinessException(CodeEnum.REVIEW_FAIL);
        }
        if (reviewMapper.findByOrderIdAndReviewerId(request.getOrderId(), userId) != null) {
            throw new BusinessException(CodeEnum.REVIEW_EXIST);
        }
        User reviewer = requireUser(userId);
        User target = requireUser(targetUserId);
        Review review = new Review();
        review.setOrder(order);
        review.setSender(reviewer);
        review.setReceiver(target);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        reviewMapper.insert(review);
        int delta = creditService.deltaForRating(request.getRating());
        if (delta != 0) {
            userMapper.updateCreditScore(targetUserId, delta);
        }
        notificationService.create(
                targetUserId,
                NotificationType.REVIEW_RECEIVED,
                "收到新评价",
                reviewer.getNickname() + " 给你提交了 " + request.getRating() + " 星评价。",
                review.getReviewId());
        return ResponseConverter.toReviewResponse(
                reviewMapper.findByOrderIdAndReviewerId(request.getOrderId(), userId));
    }

    @Override
    public List<ReviewResponse> listUserReviews(final Integer userId) {
        return reviewMapper.findByTargetUserId(userId).stream()
                .map(ResponseConverter::toReviewResponse)
                .toList();
    }

    private Integer resolveTargetUserId(
            final Integer userId,
            final ReviewCreateRequest request,
            final Order order) {
        Integer requesterId = order.getDemander().getUserId();
        Integer providerId = order.getProvider().getUserId();
        if (!userId.equals(requesterId) && !userId.equals(providerId)) {
            throw new BusinessException(CodeEnum.ORDER_NO_PERMISSION);
        }
        Integer targetUserId = request.getTargetUserId();
        if (targetUserId == null) {
            return userId.equals(requesterId) ? providerId : requesterId;
        }
        boolean validTarget = targetUserId.equals(requesterId) || targetUserId.equals(providerId);
        if (!validTarget) {
            throw new BusinessException(CodeEnum.REVIEW_FAIL);
        }
        return targetUserId;
    }

    private User requireUser(final Integer userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(CodeEnum.NOT_FOUND.getCode(), "用户不存在");
        }
        return user;
    }
}
