package com.ec.chat_backend.identity.user.domain.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Page of user-account search results with total-result metadata.
 */
@Getter
@Setter
@AllArgsConstructor
public class UserSearchPage {
    /** User accounts returned in the current page. */
    private List<UserAccount> items;
    /** Total number of accounts matching the search query. */
    private long totalElements;
    /** Zero-based page index. */
    private int page;
    /** Requested maximum number of accounts per page. */
    private int size;
}
