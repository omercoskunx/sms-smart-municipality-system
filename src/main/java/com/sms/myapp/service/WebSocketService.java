package com.sms.myapp.service;

import com.sms.myapp.domain.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * WebSocket mesaj gönderme servisi.
 * Bildirimler için gerçek zamanlı mesajlaşma sağlar.
 */
@Service
public class WebSocketService {

    private final Logger log = LoggerFactory.getLogger(WebSocketService.class);
    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Tüm kullanıcılara bildirim göndermek için
     * @param notification Gönderilecek bildirim
     */
    public void sendGlobalNotification(Object notification) {
        log.debug("Tüm kullanıcılara bildirim gönderiliyor: {}", notification);
        messagingTemplate.convertAndSend("/topic/notifications", notification);
    }

    /**
     * Belirli bir kullanıcıya bildirim göndermek için
     * @param userId Hedef kullanıcı ID'si
     * @param notification Gönderilecek bildirim
     */
    public void sendPrivateNotification(String userId, Object notification) {
        log.debug("Kullanıcıya bildirim gönderiliyor - Kullanıcı: {}, Bildirim: {}", userId, notification);
        messagingTemplate.convertAndSendToUser(userId, "/topic/private-notifications", notification);
    }

    /**
     * Bildirim oluştuğunda kullanıcıya gerçek zamanlı olarak gönderilmesi için
     * @param notification Oluşturulan bildirim
     */
    public void sendNotificationToUser(Notification notification) {
        if (notification != null && notification.getUser() != null) {
            String userLogin = notification.getUser().getLogin();
            log.debug("Bildirimi kullanıcıya gönderme: {}", userLogin);

            // Aynı bildirimi hem kullanıcıya özel hem de genel bildirimlere gönderin
            sendPrivateNotification(userLogin, notification);
            sendGlobalNotification(notification);
        } else {
            log.warn("Bildirim veya ilişkili kullanıcı bilgisi eksik!");
        }
    }
}
