package com.example.asyncdemo.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

/**
 * Listener for WebSocket disconnect events.
 *
 * For real-time communication, WebSocket is more suitable than HTTP.
 * WebSocket protocols include built-in support for detecting disconnects
 * through heartbeats or timeouts.
 *
 * Key Concepts from Course:
 * - WebSocket allows bidirectional communication
 * - Unlike HTTP, both client and server can initiate communication
 * - WebSocket frameworks can automatically send periodic pings
 * - Disconnect listener enables cleanup when client disconnects
 *
 * Use Cases:
 * - Cleanup resources associated with disconnected session
 * - Update user presence status
 * - Notify other users of disconnection
 * - Log disconnect events for debugging
 */
@Component
public class WebSocketDisconnectListener implements ApplicationListener<SessionDisconnectEvent> {

    private static final Logger log = LoggerFactory.getLogger(WebSocketDisconnectListener.class);

    /**
     * Handle WebSocket session disconnect event.
     *
     * Called when a WebSocket client disconnects.
     * Use this to clean up resources and handle disconnection appropriately.
     *
     * @param event The disconnect event containing session information
     */
    @Override
    public void onApplicationEvent(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());

        String sessionId = headerAccessor.getSessionId();
        String user = headerAccessor.getUser() != null
                ? headerAccessor.getUser().getName()
                : "anonymous";

        log.info("Client disconnected - Session ID: {}, User: {}", sessionId, user);

        // Cleanup logic would go here
        // Examples:
        // - Remove session from active sessions map
        // - Update user status to offline
        // - Notify other connected users
        // - Release resources associated with this session

        cleanupSession(sessionId);
    }

    /**
     * Cleanup resources associated with disconnected session.
     *
     * @param sessionId The session ID of the disconnected client
     */
    private void cleanupSession(String sessionId) {
        log.debug("Cleaning up session: {}", sessionId);

        // Implement cleanup logic:
        // 1. Remove from active sessions tracking
        // 2. Cancel any pending operations
        // 3. Release held resources
        // 4. Update persistence layer if needed

        log.debug("Session cleanup completed: {}", sessionId);
    }
}
