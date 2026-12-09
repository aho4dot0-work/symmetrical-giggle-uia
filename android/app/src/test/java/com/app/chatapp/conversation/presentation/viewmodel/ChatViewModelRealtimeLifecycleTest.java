package com.app.chatapp.conversation.presentation.viewmodel;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import com.app.chatapp.conversation.domain.repository.MessageRepository;
import com.app.chatapp.conversation.infrastructure.realtime.ConversationRealtimeClient;
import org.mockito.ArgumentCaptor;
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
     * Replaces a stale subscription and ignores callbacks from the previous conversation.
     */
    @Test
    public void startRealtimeReplacesSubscriptionAndIgnoresStaleCallbacks() {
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

        ArgumentCaptor<ConversationRealtimeClient.Listener> listenerCaptor =
                ArgumentCaptor.forClass(ConversationRealtimeClient.Listener.class);
        verify(realtimeClient, times(2)).connect(any(String.class), listenerCaptor.capture());
        verify(realtimeClient, times(2)).disconnect();

        ConversationRealtimeClient.Listener oldListener = listenerCaptor.getAllValues().get(0);
        ConversationRealtimeClient.Listener currentListener = listenerCaptor.getAllValues().get(1);

        oldListener.onConnected();
        oldListener.onEvent("{\"eventType\":\"MESSAGE_CREATED\"}");
        verify(conversationRepository, never()).getConversation(
                eq("conversation-1"), any());
        verify(messageRepository, never()).handleRealtimeEvent(
                eq("conversation-1"), any(String.class), any());

        currentListener.onConnected();
        verify(conversationRepository).getConversation(eq("conversation-2"), any());
        verify(messageRepository, times(2)).getMessages(
                eq("conversation-2"), eq(0), eq(50), any());
    }

    /**
     * Prevents a stopped chat screen from processing late connection or event callbacks.
     */
    @Test
    public void stopRealtimeIgnoresCallbacksFromClosedConversation() {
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

        ArgumentCaptor<ConversationRealtimeClient.Listener> listenerCaptor =
                ArgumentCaptor.forClass(ConversationRealtimeClient.Listener.class);
        verify(realtimeClient).connect(eq("conversation-1"), listenerCaptor.capture());

        viewModel.stopRealtime();
        listenerCaptor.getValue().onConnected();
        listenerCaptor.getValue().onEvent("{\"eventType\":\"MESSAGE_CREATED\"}");

        verify(conversationRepository, never()).getConversation(any(String.class), any());
        verify(messageRepository, never()).handleRealtimeEvent(any(String.class), any(String.class), any());
    }
}
