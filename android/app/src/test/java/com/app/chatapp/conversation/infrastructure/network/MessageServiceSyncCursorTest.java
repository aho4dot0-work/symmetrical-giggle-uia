package com.app.chatapp.conversation.infrastructure.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.app.chatapp.conversation.infrastructure.network.dto.MessageResponseDto;
import java.util.List;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.Test;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Verifies the Android REST client preserves the composite message synchronization cursor.
 */
public class MessageServiceSyncCursorTest {

    /** Sends both timestamp and identifier boundaries to the Backend sync endpoint. */
    @Test
    public void sendsCompositeTimestampAndMessageIdCursor() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            server.enqueue(new MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody("[]"));

            MessageService service = createService(server);
            retrofit2.Response<List<MessageResponseDto>> response = service.syncMessages(
                    "conversation-1", "2026-12-13T10:15:30Z", "message-10").execute();

            assertTrue(response.isSuccessful());
            RecordedRequest request = server.takeRequest();
            assertEquals("GET", request.getMethod());
            assertEquals("2026-12-13T10:15:30Z", request.getRequestUrl().queryParameter("after"));
            assertEquals("message-10", request.getRequestUrl().queryParameter("afterId"));
        }
    }

    /** Keeps older timestamp-only callers compatible by omitting the optional identifier. */
    @Test
    public void omitsAfterIdForTimestampOnlyCursor() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            server.enqueue(new MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody("[]"));

            MessageService service = createService(server);
            retrofit2.Response<List<MessageResponseDto>> response = service.syncMessages(
                    "conversation-1", "2026-12-13T10:15:30Z", null).execute();

            assertTrue(response.isSuccessful());
            RecordedRequest request = server.takeRequest();
            assertEquals("2026-12-13T10:15:30Z", request.getRequestUrl().queryParameter("after"));
            assertEquals(null, request.getRequestUrl().queryParameter("afterId"));
        }
    }

    private MessageService createService(MockWebServer server) {
        return new Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(MessageService.class);
    }
}
