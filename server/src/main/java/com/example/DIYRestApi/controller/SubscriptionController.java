package com.example.DIYRestApi.controller;

import com.example.DIYRestApi.entity.Subscription;
import com.example.DIYRestApi.entity.User;
import com.example.DIYRestApi.repository.SubscriptionRepository;
import com.example.DIYRestApi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    @Autowired
    private SubscriptionRepository subscriptionRepository;
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/{followerId}/follow/{followingId}")
    public ResponseEntity<?> follow(@PathVariable Long followerId, @PathVariable Long followingId) {
        if (followerId.equals(followingId)) {
            return ResponseEntity.badRequest().body("Нельзя подписаться на себя");
        }
        User follower = userRepository.findById(followerId).orElse(null);
        User following = userRepository.findById(followingId).orElse(null);
        if (follower == null || following == null) {
            return ResponseEntity.badRequest().body("Пользователь не найден");
        }
        if (subscriptionRepository.existsByFollowerAndFollowing(follower, following)) {
            return ResponseEntity.ok("Уже подписан");
        }

        subscriptionRepository.save(new Subscription(follower, following));

        follower.setFollowingCount(follower.getFollowingCount() + 1);
        following.setFollowersCount(following.getFollowersCount() + 1);
        userRepository.save(follower);
        userRepository.save(following);

        return ResponseEntity.ok("Подписка оформлена");
    }

    @DeleteMapping("/{followerId}/follow/{followingId}")
    public ResponseEntity<?> unfollow(@PathVariable Long followerId, @PathVariable Long followingId) {
        User follower = userRepository.findById(followerId).orElse(null);
        User following = userRepository.findById(followingId).orElse(null);
        if (follower == null || following == null) {
            return ResponseEntity.badRequest().body("Пользователь не найден");
        }

        subscriptionRepository.findByFollowerAndFollowing(follower, following)
                .ifPresent(sub -> {
                    subscriptionRepository.delete(sub);
                    follower.setFollowingCount(Math.max(0, follower.getFollowingCount() - 1));
                    following.setFollowersCount(Math.max(0, following.getFollowersCount() - 1));
                    userRepository.save(follower);
                    userRepository.save(following);
                });

        return ResponseEntity.ok("Подписка отменена");
    }

    @GetMapping("/{followerId}/is-subscribed/{followingId}")
    public ResponseEntity<?> isSubscribed(@PathVariable Long followerId, @PathVariable Long followingId) {
        return ResponseEntity.ok(subscriptionRepository.isSubscribed(followerId, followingId));
    }
}
