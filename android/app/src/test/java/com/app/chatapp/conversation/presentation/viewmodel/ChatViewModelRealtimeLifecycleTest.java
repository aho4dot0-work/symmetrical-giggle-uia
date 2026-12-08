package com.app.chatapp.conversation.presentation.viewmodel;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import com.app.chatapp.conversation.domain.repository.MessageRepository;
import com.app.chatapp.conversation.infrastructure.realtime.ConversationRealtimeClient;
import org.junit.Rule;
import org.junit.Test;

/**
 * Verifies WebSocket subscription identity independently from REST screen loading.
 */
public class ChatViewModelRealtimeLifecycleTest {

    /** Executes LiveData tasks synchronously without requiring an Android main looper. */
    @Rule
    public final InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    /**
     * Ensures loading another conversation cannot make the view model reuse the old socket.
     */
    @Test
    public void startRealtimeReconnectsWhenRestLoadChangesDisplayedConversation() {
        MessageRepository messageRepository = mock(MessageRepository.class);
        ConversationRepository conversationRepository = mock(ConversationRepository.class);
        AuthRepository authRepository = mock(AuthRepository.class);
        ConversationRealtimeClient realtimeClient = mock(ConversationRealtimeClient.class);
        when(authRepository.getCurrentUserId()).thenReturn("user-1");

        ChatViewModel viewModel = new ChatViewModel(
                messageRepository,
                conversationRepository,
                authRepository,
                realtimeClient);

        viewModel.startRealtime("conversation-1");
        viewModel.loadMessages("conversation-2");
        viewModel.startRealtime("conversation-2");

        verify(realtimeClient).connect(eq("conversation-1"), any(ConversationRealtimeClient.Listener.class));
        verify(realtimeClient).connect(eq("conversation-2"), any(ConversationRealtimeClient.Listener.class));
    }
}
