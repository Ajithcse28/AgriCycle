package com.agricycle.repository;

import com.agricycle.entity.AiChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiChatHistoryRepository extends JpaRepository<AiChatHistory, Long> {
    List<AiChatHistory> findByConversationIdOrderByCreatedAtAsc(String conversationId);
    List<AiChatHistory> findByUserIdOrderByCreatedAtDesc(Long userId);
    void deleteByConversationId(String conversationId);
}
