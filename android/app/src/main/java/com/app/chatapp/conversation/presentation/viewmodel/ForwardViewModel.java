package com.app.chatapp.conversation.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.app.chatapp.conversation.domain.repository.ConversationRepository;
import com.app.chatapp.conversation.domain.repository.MessageRepository;
import com.app.chatapp.relationship.domain.model.Friend;
import com.app.chatapp.relationship.domain.repository.SocialRepository;
import java.util.List;

public class ForwardViewModel extends ViewModel {
    private final SocialRepository socialRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    private final MutableLiveData<List<Conversation>> chats = new MutableLiveData<>();
    private final MutableLiveData<List<Friend>> friends = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Conversation> navigateToChat = new MutableLiveData<>();

    public ForwardViewModel(SocialRepository socialRepository, ConversationRepository conversationRepository, MessageRepository messageRepository) {
        this.socialRepository = socialRepository;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    public LiveData<List<Conversation>> getChats() { return chats; }
    public LiveData<List<Friend>> getFriends() { return friends; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Conversation> getNavigateToChat() { return navigateToChat; }

    public void loadChats() {
        loading.setValue(true);
        conversationRepository.getConversations(0, 50, null, new ConversationRepository.Callback<List<Conversation>>() {
            @Override
            public void onSuccess(List<Conversation> result) {
                chats.postValue(result);
                loading.postValue(false);
            }

            @Override
            public void onError(Throwable error) {
                ForwardViewModel.this.error.postValue(error.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void loadFriends() {
        loading.setValue(true);
        socialRepository.getFriends(0, 100, new SocialRepository.Callback<List<Friend>>() {
            @Override
            public void onSuccess(List<Friend> result, long total) {
                friends.postValue(result);
                loading.postValue(false);
            }

            @Override
            public void onError(Throwable t) {
                error.postValue(t.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void forwardToConversation(Conversation conversation, String content, List<com.app.chatapp.conversation.domain.model.Attachment> attachments, String messageId) {
        loading.setValue(true);
        messageRepository.sendMessage(conversation.getId(), content, null, attachments, "fwd-" + System.currentTimeMillis(), new MessageRepository.Callback<com.app.chatapp.conversation.domain.model.Message>() {
            @Override
            public void onSuccess(com.app.chatapp.conversation.domain.model.Message result) {
                loading.postValue(false);
                navigateToChat.postValue(conversation);
            }

            @Override
            public void onError(Throwable error) {
                ForwardViewModel.this.error.postValue(error.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void forwardToFriend(Friend friend, String content, List<com.app.chatapp.conversation.domain.model.Attachment> attachments, String messageId) {
        loading.setValue(true);
        conversationRepository.checkDirectConversation(friend.getUserId(), new ConversationRepository.Callback<Conversation>() {
            @Override
            public void onSuccess(Conversation result) {
                if (result != null) {
                    forwardToConversation(result, content, attachments, messageId);
                } else {
                    conversationRepository.createDirectConversation(friend.getUserId(), new ConversationRepository.Callback<Conversation>() {
                        @Override
                        public void onSuccess(Conversation newConv) {
                            forwardToConversation(newConv, content, attachments, messageId);
                        }

                        @Override
                        public void onError(Throwable error) {
                            ForwardViewModel.this.error.postValue(error.getMessage());
                            loading.postValue(false);
                        }
                    });
                }
            }

            @Override
            public void onError(Throwable error) {
                ForwardViewModel.this.error.postValue(error.getMessage());
                loading.postValue(false);
            }
        });
    }

    public void resetNavigation() {
        navigateToChat.postValue(null);
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final SocialRepository socialRepository;
        private final ConversationRepository conversationRepository;
        private final MessageRepository messageRepository;

        public Factory(SocialRepository socialRepository, ConversationRepository conversationRepository, MessageRepository messageRepository) {
            this.socialRepository = socialRepository;
            this.conversationRepository = conversationRepository;
            this.messageRepository = messageRepository;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new ForwardViewModel(socialRepository, conversationRepository, messageRepository);
        }
    }
}
