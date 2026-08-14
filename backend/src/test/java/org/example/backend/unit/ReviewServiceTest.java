package org.example.backend.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.example.backend.dto.ReviewCreateRequest;
import org.example.backend.entity.Order;
import org.example.backend.entity.OrderStatus;
import org.example.backend.entity.Review;
import org.example.backend.entity.Task;
import org.example.backend.entity.User;
import org.example.backend.exception.BusinessException;
import org.example.backend.mapper.OrderMapper;
import org.example.backend.mapper.ReviewMapper;
import org.example.backend.mapper.UserMapper;
import org.example.backend.service.CreditService;
import org.example.backend.service.NotificationService;
import org.example.backend.service.impl.ReviewServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewMapper reviewMapper;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private CreditService creditService;
    @Mock
    private NotificationService notificationService;

    @Test
    void invalidRatingIsRejected() {
        ReviewServiceImpl service = service();
        ReviewCreateRequest request = request();
        request.setRating(6);

        assertThrows(BusinessException.class, () -> service.createReview(10, request));
    }

    @Test
    void unfinishedOrderCannotBeReviewed() {
        ReviewServiceImpl service = service();
        when(orderMapper.findById(1)).thenReturn(sampleOrder(OrderStatus.ACCEPTED));

        assertThrows(BusinessException.class, () -> service.createReview(10, request()));
    }

    @Test
    void nonParticipantCannotReviewOrder() {
        ReviewServiceImpl service = service();
        when(orderMapper.findById(1)).thenReturn(sampleOrder(OrderStatus.FINISHED));

        assertThrows(BusinessException.class, () -> service.createReview(30, request()));
    }

    @Test
    void duplicateReviewIsBlocked() {
        ReviewServiceImpl service = service();
        when(orderMapper.findById(1)).thenReturn(sampleOrder(OrderStatus.FINISHED));
        when(reviewMapper.findByOrderIdAndReviewerId(1, 10)).thenReturn(new Review());

        assertThrows(BusinessException.class, () -> service.createReview(10, request()));
    }

    @Test
    void finishedOrderCanBeReviewedAndUpdatesCredit() {
        ReviewServiceImpl service = service();
        Order order = sampleOrder(OrderStatus.FINISHED);
        when(orderMapper.findById(1)).thenReturn(order);
        when(reviewMapper.findByOrderIdAndReviewerId(1, 10)).thenReturn(null, sampleReview(order));
        when(userMapper.findById(10)).thenReturn(sampleUser(10));
        when(userMapper.findById(20)).thenReturn(sampleUser(20));
        when(creditService.deltaForRating(5)).thenReturn(1);
        doAnswer(invocation -> {
            Review review = invocation.getArgument(0);
            review.setReviewId(9);
            return 1;
        }).when(reviewMapper).insert(any(Review.class));

        var response = service.createReview(10, request());

        assertEquals(9, response.getReviewId());
        assertEquals(5, response.getRating());
        verify(userMapper).updateCreditScore(20, 1);
        verify(notificationService).create(any(), any(), any(), any(), any());
    }

    private ReviewServiceImpl service() {
        return new ReviewServiceImpl(reviewMapper, orderMapper, userMapper, creditService, notificationService);
    }

    private ReviewCreateRequest request() {
        ReviewCreateRequest request = new ReviewCreateRequest();
        request.setOrderId(1);
        request.setTargetUserId(20);
        request.setRating(5);
        request.setComment("Good service");
        return request;
    }

    private Order sampleOrder(final OrderStatus status) {
        User requester = sampleUser(10);
        User provider = sampleUser(20);
        Task task = new Task();
        task.setTaskId(100);
        task.setTitle("Pickup package");
        Order order = new Order();
        order.setOrderId(1);
        order.setDemander(requester);
        order.setProvider(provider);
        order.setTask(task);
        order.setStatus(status);
        return order;
    }

    private Review sampleReview(final Order order) {
        Review review = new Review();
        review.setReviewId(9);
        review.setOrder(order);
        review.setSender(order.getDemander());
        review.setReceiver(order.getProvider());
        review.setRating(5);
        review.setComment("Good service");
        return review;
    }

    private User sampleUser(final Integer userId) {
        User user = new User();
        user.setUserId(userId);
        user.setNickname("User" + userId);
        user.setCreditScore(100);
        return user;
    }
}
