package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.domain.model.AuthenticationProvider;
import com.ec.chat_backend.identity.user.domain.model.Credential;
import com.ec.chat_backend.identity.user.domain.model.ProviderType;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import com.ec.chat_backend.identity.user.infrastructure.persistence.AuthenticationProviderEntity;
import com.ec.chat_backend.identity.user.infrastructure.persistence.CredentialEntity;
import com.ec.chat_backend.identity.user.infrastructure.persistence.UserAccountEntity;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adapts the user-account domain repository to account, provider, and credential JPA repositories.
 *
 * <p>The adapter synchronizes provider links and their credential rows when an account is saved.
 */
@Component
public class UserAccountRepositoryAdapter implements UserAccountRepository {

    /** Spring Data repository for user-account rows. */
    private final UserAccountJpaRepository userAccountJpaRepository;
    /** Spring Data repository for linked authentication-provider rows. */
    private final AuthenticationProviderJpaRepository authenticationProviderJpaRepository;
    /** Spring Data repository for derived credential rows. */
    private final CredentialJpaRepository credentialJpaRepository;

    /**
     * Creates the adapter with repositories for accounts, provider links, and credentials.
     * @param userAccountJpaRepository account-row repository
     * @param authenticationProviderJpaRepository provider-link repository
     * @param credentialJpaRepository credential-row repository
     */
    public UserAccountRepositoryAdapter(
            UserAccountJpaRepository userAccountJpaRepository,
            AuthenticationProviderJpaRepository authenticationProviderJpaRepository,
            CredentialJpaRepository credentialJpaRepository) {
        this.userAccountJpaRepository = userAccountJpaRepository;
        this.authenticationProviderJpaRepository = authenticationProviderJpaRepository;
        this.credentialJpaRepository = credentialJpaRepository;
    }

    /**
     * Retrieves an account by its case-insensitive primary email and hydrates provider links.
     * @param primaryEmail canonical email address
     * @return mapped account when present
     */
    @Override
    public Optional<UserAccount> findByPrimaryEmail(String primaryEmail) {
        return userAccountJpaRepository.findByPrimaryEmailIgnoreCase(primaryEmail)
                .map(this::mapToDomainWithProviders);
    }

    /**
     * Retrieves an account by its VDSpace email and hydrates provider links.
     * @param vdspaceEmail VDSpace email address
     * @return mapped account when present
     */
    @Override
    public Optional<UserAccount> findByVdspaceEmail(String vdspaceEmail) {
        return userAccountJpaRepository.findByVdspaceEmailIgnoreCase(vdspaceEmail)
                .map(this::mapToDomainWithProviders);
    }

    /**
     * Retrieves an account by its Google email and hydrates provider links.
     * @param googleEmail Google identity email address
     * @return mapped account when present
     */
    @Override
    public Optional<UserAccount> findByGoogleEmail(String googleEmail) {
        return userAccountJpaRepository.findByGoogleEmailIgnoreCase(googleEmail)
                .map(this::mapToDomainWithProviders);
    }

    /**
     * Retrieves an account by username and hydrates provider links.
     * @param username public account username
     * @return mapped account when present
     */
    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return userAccountJpaRepository.findByUsernameIgnoreCase(username)
                .map(this::mapToDomainWithProviders);
    }

    /**
     * Resolves an account through a linked authentication-provider type and key.
     * @param providerType authentication provider category
     * @param providerKey provider-specific identity key
     * @return mapped account when the provider link exists
     */
    @Override
    public Optional<UserAccount> findByProvider(ProviderType providerType, String providerKey) {
        return authenticationProviderJpaRepository.findByProviderTypeAndProviderKeyIgnoreCase(providerType.name(), providerKey)
                .flatMap(providerEntity -> userAccountJpaRepository.findById(providerEntity.getUserAccountId()))
                .map(this::mapToDomainWithProviders);
    }

    /**
     * Retrieves an account by identifier and hydrates provider and credential data.
     * @param id account identifier
     * @return mapped account when present
     */
    @Override
    public Optional<UserAccount> findById(String id) {
        return userAccountJpaRepository.findById(id).map(this::mapToDomainWithProviders);
    }

    /**
     * Persists account fields and synchronizes linked providers and credential records.
     *
     * <p>Provider links removed from the aggregate are deleted together with their credentials.
     * @param userAccount account aggregate to persist
     * @return saved account aggregate with linked provider data hydrated
     */
    @Override
    @Transactional
    public UserAccount save(UserAccount userAccount) {
        UserAccountEntity userAccountEntity = mapToEntity(userAccount);
        UserAccountEntity savedAccount = userAccountJpaRepository.save(userAccountEntity);

        // Synchronize providers: find existing ones to identify which to delete
        List<AuthenticationProviderEntity> existingProviders = authenticationProviderJpaRepository.findByUserAccountId(savedAccount.getId());
        Set<String> incomingProviderIds = userAccount.getAuthenticationProviders().stream()
                .map(AuthenticationProvider::getId)
                .collect(Collectors.toSet());

        // Delete providers that are no longer present in the domain model
        existingProviders.stream()
                .filter(p -> !incomingProviderIds.contains(p.getId()))
                .forEach(p -> {
                    credentialJpaRepository.deleteByAuthenticationProviderId(p.getId());
                    authenticationProviderJpaRepository.deleteById(p.getId());
                });

        // Save or update incoming providers
        userAccount.getAuthenticationProviders().forEach(provider -> {
            AuthenticationProviderEntity providerEntity = mapProviderToEntity(provider, savedAccount.getId());
            authenticationProviderJpaRepository.save(providerEntity);
            if (provider.getCredential() != null) {
                // Try to find existing credential to keep the same ID if possible
                List<CredentialEntity> existing = credentialJpaRepository.findByAuthenticationProviderId(providerEntity.getId());
                CredentialEntity credentialEntity = mapCredentialToEntity(provider.getCredential(), providerEntity.getId());
                if (!existing.isEmpty()) {
                    credentialEntity.setId(existing.get(0).getId());
                }
                credentialJpaRepository.save(credentialEntity);
            }
        });

        return mapToDomainWithProviders(savedAccount);
    }

    /**
     * Deletes an account after removing its provider links and credential rows.
     * @param id account identifier
     */
    @Override
    @Transactional
    public void deleteById(String id) {
        // Find providers and delete their credentials first
        java.util.List<AuthenticationProviderEntity> providers = authenticationProviderJpaRepository.findByUserAccountId(id);
        for (AuthenticationProviderEntity provider : providers) {
            credentialJpaRepository.deleteByAuthenticationProviderId(provider.getId());
        }
        authenticationProviderJpaRepository.deleteByUserAccountId(id);
        userAccountJpaRepository.deleteById(id);
    }

    /**
     * Retrieves accounts matching a lifecycle status and scheduled-deletion cutoff.
     * @param status account lifecycle status
     * @param dateTime scheduled-deletion upper bound
     * @return mapped account aggregates
     */
    @Override
    public java.util.List<UserAccount> findByStatusAndScheduledDeletionAtBefore(com.ec.chat_backend.identity.user.domain.model.UserStatus status, java.time.Instant dateTime) {
        return userAccountJpaRepository.findByStatusAndScheduledDeletionAtBefore(status, dateTime)
                .stream()
                .map(this::mapToDomainWithProviders)
                .collect(Collectors.toList());
    }

    /**
     * Maps an account entity and hydrates all linked authentication providers.
     * @param entity account persistence entity
     * @return domain account with provider links loaded
     */
    private UserAccount mapToDomainWithProviders(UserAccountEntity entity) {
        UserAccount account = mapToDomain(entity);
        List<AuthenticationProvider> providers = authenticationProviderJpaRepository.findByUserAccountId(entity.getId())
                .stream()
                .map(this::mapProviderEntityToDomain)
                .collect(Collectors.toList());
        account.setAuthenticationProviders(providers);
        return account;
    }

    /**
     * Maps the persisted account columns to the account domain model.
     * @param entity account persistence entity
     * @return account domain object
     */
    private UserAccount mapToDomain(UserAccountEntity entity) {
        UserAccount account = new UserAccount();
        account.setId(entity.getId());
        account.setPrimaryEmail(entity.getPrimaryEmail());
        account.setVdspaceEmail(entity.getVdspaceEmail());
        account.setGoogleEmail(entity.getGoogleEmail());
        account.setDisplayName(entity.getDisplayName());
        account.setUsername(entity.getUsername());
        account.setProfessionalStatus(entity.getProfessionalStatus());
        account.setPhoneNumber(entity.getPhoneNumber());
        account.setLocation(entity.getLocation());
        account.setAvatarUrl(entity.getAvatarUrl());
        account.setBio(entity.getBio());
        account.setEmailVerified(Boolean.TRUE.equals(entity.getEmailVerified()));
        account.setPublicProfile(Boolean.TRUE.equals(entity.getPublicProfile()));
        account.setProjectsCount(entity.getProjectsCount() != null ? entity.getProjectsCount() : 0);
        account.setConnectionsCount(entity.getConnectionsCount() != null ? entity.getConnectionsCount() : 0);
        account.setStatus(entity.getStatus());
        account.setScheduledDeletionAt(entity.getScheduledDeletionAt());
        account.setPrivacySettings(entity.getPrivacySettings());
        account.setCreatedAt(entity.getCreatedAt());
        return account;
    }

    /**
     * Maps a provider entity and its optional credential row to the domain model.
     * @param entity authentication-provider persistence entity
     * @return provider domain object
     */
    private AuthenticationProvider mapProviderEntityToDomain(AuthenticationProviderEntity entity) {
        java.util.List<CredentialEntity> creds = credentialJpaRepository.findByAuthenticationProviderId(entity.getId());
        Credential credential = creds.stream().findFirst().map(this::mapCredentialEntityToDomain).orElse(null);

        return AuthenticationProvider.builder()
                .id(entity.getId())
                .providerType(ProviderType.valueOf(entity.getProviderType()))
                .providerKey(entity.getProviderKey())
                .providerData(entity.getProviderData())
                .primary(Boolean.TRUE.equals(entity.getIsPrimary()))
                .linkedAt(entity.getLinkedAt())
                .credential(credential)
                .build();
    }

    /**
     * Maps a credential entity to the credential domain value.
     * @param entity credential persistence entity
     * @return credential domain value
     */
    private Credential mapCredentialEntityToDomain(CredentialEntity entity) {
        return Credential.builder()
                .passwordHash(entity.getPasswordHash())
                .salt(entity.getSalt())
                .algorithm(entity.getAlgorithm())
                .build();
    }

    /**
     * Maps account domain fields to the account persistence entity.
     * @param account account aggregate to map
     * @return user-account JPA entity
     */
    private UserAccountEntity mapToEntity(UserAccount account) {
        UserAccountEntity entity = new UserAccountEntity();
        entity.setId(account.getId());
        entity.setPrimaryEmail(account.getPrimaryEmail());
        entity.setVdspaceEmail(account.getVdspaceEmail());
        entity.setGoogleEmail(account.getGoogleEmail());
        entity.setDisplayName(account.getDisplayName());
        entity.setUsername(account.getUsername());
        entity.setProfessionalStatus(account.getProfessionalStatus());
        entity.setPhoneNumber(account.getPhoneNumber());
        entity.setLocation(account.getLocation());
        entity.setAvatarUrl(account.getAvatarUrl());
        entity.setBio(account.getBio());
        entity.setEmailVerified(account.isEmailVerified());
        entity.setPublicProfile(account.isPublicProfile());
        entity.setProjectsCount(account.getProjectsCount());
        entity.setConnectionsCount(account.getConnectionsCount());
        entity.setStatus(account.getStatus());
        entity.setScheduledDeletionAt(account.getScheduledDeletionAt());
        entity.setPrivacySettings(account.getPrivacySettings());
        entity.setCreatedAt(account.getCreatedAt());
        return entity;
    }

    /**
     * Maps a linked provider to its persistence entity.
     * @param provider provider domain object
     * @param userAccountId owning account identifier
     * @return provider JPA entity
     */
    private AuthenticationProviderEntity mapProviderToEntity(AuthenticationProvider provider, String userAccountId) {
        AuthenticationProviderEntity entity = new AuthenticationProviderEntity();
        entity.setId(provider.getId());
        entity.setUserAccountId(userAccountId);
        entity.setProviderType(provider.getProviderType().name());
        entity.setProviderKey(provider.getProviderKey());
        entity.setProviderData(provider.getProviderData());
        entity.setIsPrimary(provider.isPrimary());
        entity.setLinkedAt(provider.getLinkedAt());
        return entity;
    }

    /**
     * Maps derived credential material to its persistence entity.
     * @param credential credential domain value
     * @param providerId owning provider identifier
     * @return credential JPA entity with a generated identifier
     */
    private CredentialEntity mapCredentialToEntity(Credential credential, String providerId) {
        CredentialEntity entity = new CredentialEntity();
        entity.setId(java.util.UUID.randomUUID().toString().replace("-", ""));
        entity.setAuthenticationProviderId(providerId);
        entity.setPasswordHash(credential.getPasswordHash());
        entity.setSalt(credential.getSalt());
        entity.setAlgorithm(credential.getAlgorithm());
        return entity;
    }

    /**
     * Executes a paginated search by display name or username and maps the result to domain accounts.
     * @param query search text
     * @param page zero-based page index
     * @param size maximum number of results
     * @return page of mapped account results and total-result metadata
     */
    @Override
    public com.ec.chat_backend.identity.user.domain.model.UserSearchPage searchByDisplayNameOrUsername(String query, int page, int size) {
        org.springframework.data.domain.PageRequest pageRequest = org.springframework.data.domain.PageRequest.of(Math.max(0, page), Math.max(1, size));
        org.springframework.data.domain.Page<UserAccountEntity> result = userAccountJpaRepository.searchByDisplayNameOrUsername(query, pageRequest);
        java.util.List<UserAccount> items = result.stream()
                .map(this::mapToDomainWithProviders)
                .toList();
        return new com.ec.chat_backend.identity.user.domain.model.UserSearchPage(items, result.getTotalElements(), page, size);
    }
}
