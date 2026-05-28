package com.carbro.admin.infrastructure.adapter.in;

import com.carbro.chat.application.port.out.ChatRepository;
import com.carbro.chat.domain.model.Chat;
import com.carbro.chat.domain.model.ChatType;
import com.carbro.shared.infrastructure.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/chats")
@RequiredArgsConstructor
public class AdminChatController {

    private final ChatRepository chatRepository;

    @GetMapping("/support")
    public ResponseEntity<ApiResponse<List<Chat>>> getSupportChats() {
        return ResponseEntity.ok(ApiResponse.ok(chatRepository.findByType(ChatType.SUPPORT_CLIENT)));
    }

    @GetMapping("/workers")
    public ResponseEntity<ApiResponse<List<Chat>>> getWorkerChats() {
        return ResponseEntity.ok(ApiResponse.ok(chatRepository.findByType(ChatType.ADMIN_WORKER)));
    }
}
