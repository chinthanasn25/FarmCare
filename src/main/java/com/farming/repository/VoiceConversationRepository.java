package com.farming.repository;

import com.farming.entity.VoiceConversationMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VoiceConversationRepository extends JpaRepository<VoiceConversationMessage, Long> {
    List<VoiceConversationMessage> findTop40ByUserEmailIgnoreCaseOrderByCreatedAtAsc(String userEmail);
    void deleteByUserEmailIgnoreCase(String userEmail);
}
