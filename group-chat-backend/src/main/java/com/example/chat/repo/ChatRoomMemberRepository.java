package com.example.chat.repo;

import com.example.chat.domain.ChatRoomMember;
import com.example.chat.domain.ChatRoomMemberId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRoomMemberRepository extends JpaRepository<ChatRoomMember, ChatRoomMemberId> {
  boolean existsByIdRoomIdAndIdUserId(UUID roomId, UUID userId);

  Optional<ChatRoomMember> findByIdRoomIdAndIdUserId(UUID roomId, UUID userId);

  List<ChatRoomMember> findAllByIdUserId(UUID userId);

  List<ChatRoomMember> findAllByIdRoomId(UUID roomId);
}

