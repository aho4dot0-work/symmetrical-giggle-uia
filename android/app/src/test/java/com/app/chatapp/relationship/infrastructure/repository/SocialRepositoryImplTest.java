package com.app.chatapp.relationship.infrastructure.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.app.chatapp.relationship.domain.model.RelationshipStatusUpdate;
import com.app.chatapp.relationship.domain.repository.SocialRepository;
import com.app.chatapp.relationship.infrastructure.network.SocialService;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Verifies social moderation request paths, payloads, and relationship-state mapping. */
public class SocialRepositoryImplTest {
    private MockWebServer server;
    private SocialRepositoryImpl repository;

    @Before
    public void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        SocialService service = new Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(SocialService.class);
        repository = new SocialRepositoryImpl(service);
    }

    @After
    public void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    public void getRelationshipStatusMapsDirectionalBlockAndMuteState() throws Exception {
        server.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("{\"isFriend\":false,\"requestStatus\":null,\"requestId\":null,"
                        + "\"blockedByCurrentUser\":true,\"blockedByOtherUser\":false,"
                        + "\"mutedByCurrentUser\":true,\"mutedUntil\":\"2026-12-11T07:20:00Z\"}"));

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<RelationshipStatusUpdate> result = new AtomicReference<>();
        AtomicReference<Throwable> error = new AtomicReference<>();
        repository.getRelationshipStatus("user-2", new SocialRepository.Callback<RelationshipStatusUpdate>() {
            @Override
            public void onSuccess(RelationshipStatusUpdate value, long total) {
                result.set(value);
                latch.countDown();
            }

            @Override
            public void onError(Throwable throwable) {
                error.set(throwable);
                latch.countDown();
            }
        });

        assertTrue("Relationship status request did not complete", latch.await(5, TimeUnit.SECONDS));
        assertNull(error.get());
        assertNotNull(result.get());
        assertFalse(result.get().isFriend());
        assertTrue(Boolean.TRUE.equals(result.get().getBlockedByCurrentUser()));
        assertFalse(Boolean.TRUE.equals(result.get().getBlockedByOtherUser()));
        assertTrue(Boolean.TRUE.equals(result.get().getMutedByCurrentUser()));
        assertEquals("2026-12-11T07:20:00Z", result.get().getMutedUntil());

        RecordedRequest request = server.takeRequest(5, TimeUnit.SECONDS);
        assertNotNull(request);
        assertEquals("GET", request.getMethod());
        assertEquals("/api/v1/social/friend-requests/status/user-2", request.getPath());
    }

    @Test
    public void moderationCommandsUseTheSocialApiContract() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{}"));
        server.enqueue(new MockResponse().setResponseCode(204));
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{}"));
        server.enqueue(new MockResponse().setResponseCode(204));

        awaitCommand(callback -> repository.blockUser("user-2", null, callback));
        awaitCommand(callback -> repository.unblockUser("user-2", callback));
        awaitCommand(callback -> repository.muteUser("user-2", "2026-12-11T07:20:00Z", callback));
        awaitCommand(callback -> repository.unmuteUser("user-2", callback));

        RecordedRequest block = server.takeRequest(5, TimeUnit.SECONDS);
        assertNotNull(block);
        assertEquals("POST", block.getMethod());
        assertEquals("/api/v1/social/blocks", block.getPath());
        assertEquals("{\"blockedId\":\"user-2\"}", block.getBody().readUtf8());

        RecordedRequest unblock = server.takeRequest(5, TimeUnit.SECONDS);
        assertNotNull(unblock);
        assertEquals("DELETE", unblock.getMethod());
        assertEquals("/api/v1/social/blocks/user-2", unblock.getPath());

        RecordedRequest mute = server.takeRequest(5, TimeUnit.SECONDS);
        assertNotNull(mute);
        assertEquals("POST", mute.getMethod());
        assertEquals("/api/v1/social/mutes", mute.getPath());
        assertEquals("{\"mutedId\":\"user-2\",\"mutedUntil\":\"2026-12-11T07:20:00Z\"}",
                mute.getBody().readUtf8());

        RecordedRequest unmute = server.takeRequest(5, TimeUnit.SECONDS);
        assertNotNull(unmute);
        assertEquals("DELETE", unmute.getMethod());
        assertEquals("/api/v1/social/mutes/user-2", unmute.getPath());
    }

    private void awaitCommand(Command command) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();
        command.execute(new SocialRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result, long total) {
                latch.countDown();
            }

            @Override
            public void onError(Throwable throwable) {
                error.set(throwable);
                latch.countDown();
            }
        });
        assertTrue("Moderation command did not complete", latch.await(5, TimeUnit.SECONDS));
        assertNull(error.get());
    }

    private interface Command {
        void execute(SocialRepository.Callback<Void> callback);
    }
}
