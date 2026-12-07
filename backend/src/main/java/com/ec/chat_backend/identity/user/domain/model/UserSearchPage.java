package com.ec.chat_backend.identity.user.domain.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserSearchPage {
    private List<UserAccount> items;
    private long totalElements;
    private int page;
    private int size;
}
