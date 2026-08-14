package org.example.backend.util;

import java.util.List;
import org.example.backend.entity.Notification;
import org.example.backend.entity.Order;
import org.example.backend.entity.Review;
import org.example.backend.entity.Task;
import org.example.backend.entity.User;
import org.example.backend.vo.NotificationResponse;
import org.example.backend.vo.OrderResponse;
import org.example.backend.vo.ReviewResponse;
import org.example.backend.vo.TaskResponse;
import org.example.backend.vo.UserResponse;

public final class ResponseConverter {

    private ResponseConverter() {
    }

    public static UserResponse toUserResponse(final User user) {
        if (user == null) {
            return null;
        }
        String role = user.getRole() == null ? null : user.getRole().name();
        return new UserResponse(
                user.getUserId(),
                user.getStudentId(),
                maskPhone(user.getPhone()),
                user.getNickname(),
                user.getAvatarUrl(),
                user.getCreditScore(),
                creditLevel(user.getCreditScore()),
                role);
    }

    public static TaskResponse toTaskResponse(final Task task) {
        if (task == null) {
            return null;
        }
        return new TaskResponse(
                task.getTaskId(),
                task.getTitle(),
                task.getDescription(),
                task.getCategory(),
                task.getTags() == null ? List.of() : task.getTags(),
                task.getLocation(),
                task.getExpectedTime(),
                task.getReward(),
                task.getStatus(),
                task.getCreateTime(),
                toUserResponse(task.getPublisher()));
    }

    public static OrderResponse toOrderResponse(final Order order) {
        if (order == null) {
            return null;
        }
        return new OrderResponse(
                order.getOrderId(),
                order.getStatus(),
                order.getAcceptedAt(),
                order.getCompletedAt(),
                order.getConfirmDeadline(),
                toTaskResponse(order.getTask()),
                toUserResponse(order.getDemander()),
                toUserResponse(order.getProvider()));
    }

    public static ReviewResponse toReviewResponse(final Review review) {
        String taskTitle = null;
        if (review.getOrder() != null && review.getOrder().getTask() != null) {
            taskTitle = review.getOrder().getTask().getTitle();
        }
        Integer orderId = review.getOrder() == null ? null : review.getOrder().getOrderId();
        return new ReviewResponse(
                review.getReviewId(),
                orderId,
                taskTitle,
                review.getRating(),
                review.getComment(),
                toUserResponse(review.getSender()),
                toUserResponse(review.getReceiver()),
                review.getCreateTime());
    }

    public static NotificationResponse toNotificationResponse(final Notification notification) {
        return new NotificationResponse(
                notification.getNotificationId(),
                notification.getType(),
                notification.getTitle(),
                notification.getContent(),
                notification.getRelatedId(),
                notification.getIsRead(),
                notification.getCreateTime());
    }

    public static String creditLevel(final Integer score) {
        int value = score == null ? 0 : score;
        if (value >= 120) {
            return "S";
        }
        if (value >= 100) {
            return "A";
        }
        if (value >= 80) {
            return "B";
        }
        if (value >= 60) {
            return "C";
        }
        return "D";
    }

    public static int creditDeltaForRating(final int rating) {
        if (rating >= 4) {
            return 1;
        }
        if (rating == 3) {
            return 0;
        }
        return -5;
    }

    // TODO: MVP only masks phone in responses. Production should encrypt phone at rest.
    private static String maskPhone(final String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
