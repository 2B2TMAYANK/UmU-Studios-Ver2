package com.umustudios.notification;

import java.util.List;

public record InboxResponse(long unread, List<NotificationDto> notifications) {
}
