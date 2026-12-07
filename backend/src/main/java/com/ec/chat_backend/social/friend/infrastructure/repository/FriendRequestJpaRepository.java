package com.ec.chat_backend.social.friend.infrastructure.repository;

import com.ec.chat_backend.social.friend.infrastructure.persistence.FriendRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface FriendRequestJpaRepository extends JpaRepository<FriendRequestEntity, String> {
	org.springframework.data.domain.Page<FriendRequestEntity> findBySenderId(String senderId, org.springframework.data.domain.Pageable pageable);
	org.springframework.data.domain.Page<FriendRequestEntity> findByReceiverId(String receiverId, org.springframework.data.domain.Pageable pageable);
	org.springframework.data.domain.Page<FriendRequestEntity> findByReceiverIdAndStatus(String receiverId, String status, org.springframework.data.domain.Pageable pageable);
	org.springframework.data.domain.Page<FriendRequestEntity> findBySenderIdAndStatus(String senderId, String status, org.springframework.data.domain.Pageable pageable);

	@Query("SELECT r FROM FriendRequestEntity r WHERE ((r.senderId = :a AND r.receiverId = :b) OR (r.senderId = :b AND r.receiverId = :a)) AND r.status = 'PENDING'")
	Optional<FriendRequestEntity> findPendingBetween(@Param("a") String a, @Param("b") String b);
}
