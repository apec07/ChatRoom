package com.example.chat.repo;

import com.example.chat.domain.ChatMessage;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {
  Optional<ChatMessage> findTopByRoomIdOrderByCreatedAtDescIdDesc(UUID roomId);

  @Query(
      """
      select m from ChatMessage m
      where m.roomId = :roomId
      order by m.createdAt desc, m.id desc
      """)
  List<ChatMessage> findLatest(@Param("roomId") UUID roomId, Pageable pageable);

  @Query(
      """
      select m from ChatMessage m
      where m.roomId = :roomId
        and (m.createdAt < :beforeCreatedAt or (m.createdAt = :beforeCreatedAt and m.id < :beforeId))
      order by m.createdAt desc, m.id desc
      """)
  List<ChatMessage> findBefore(
      @Param("roomId") UUID roomId,
      @Param("beforeCreatedAt") Instant beforeCreatedAt,
      @Param("beforeId") UUID beforeId,
      Pageable pageable);

  @Query(
      """
      select count(m) from ChatMessage m
      where m.roomId = :roomId
        and (m.createdAt > :afterCreatedAt or (m.createdAt = :afterCreatedAt and m.id > :afterId))
      """)
  long countAfter(
      @Param("roomId") UUID roomId,
      @Param("afterCreatedAt") Instant afterCreatedAt,
      @Param("afterId") UUID afterId);

  long countByRoomId(UUID roomId);
}

