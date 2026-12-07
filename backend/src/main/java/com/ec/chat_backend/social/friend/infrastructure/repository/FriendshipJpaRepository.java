package com.ec.chat_backend.social.friend.infrastructure.repository;

import com.ec.chat_backend.social.friend.infrastructure.persistence.FriendshipEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface FriendshipJpaRepository extends JpaRepository<FriendshipEntity, String> {
    @Query("SELECT case when count(f)>0 then true else false end FROM FriendshipEntity f WHERE (f.userAId = :a AND f.userBId = :b) OR (f.userAId = :b AND f.userBId = :a)")
    boolean existsByUserPair(@Param("a") String a, @Param("b") String b);
    java.util.List<FriendshipEntity> findByUserAIdOrUserBId(String a, String b);
    org.springframework.data.domain.Page<FriendshipEntity> findByUserAIdOrUserBId(String a, String b, org.springframework.data.domain.Pageable pageable);

    @Modifying
    @Transactional
    @Query("DELETE FROM FriendshipEntity f WHERE (f.userAId = :a AND f.userBId = :b) OR (f.userAId = :b AND f.userBId = :a)")
    void deleteByUserPair(@Param("a") String a, @Param("b") String b);
}
