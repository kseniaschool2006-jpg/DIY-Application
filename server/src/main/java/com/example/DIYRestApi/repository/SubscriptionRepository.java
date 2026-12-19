package com.example.DIYRestApi.repository;

import com.example.DIYRestApi.entity.Subscription;
import com.example.DIYRestApi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByFollowerAndFollowing(User follower, User following);
    boolean existsByFollowerAndFollowing(User follower, User following);
    List<Subscription> findByFollowing(User following);
    List<Subscription> findByFollower(User follower);

    @Query("select count(s) > 0 from Subscription s where s.follower.id = :followerId and s.following.id = :followingId")
    boolean isSubscribed(@Param("followerId") Long followerId, @Param("followingId") Long followingId);
}
