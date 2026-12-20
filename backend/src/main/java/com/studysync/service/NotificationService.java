package com.studysync.service;

import com.studysync.dto.NotificationDTO;
import com.studysync.model.Notification;
import com.studysync.model.User;
import com.studysync.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> listFor(User user) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long unreadCount(User user) {
        return notificationRepository.countByUserIdAndReadAtIsNull(user.getId());
    }

    @Transactional
    public NotificationDTO markRead(Long notificationId, User user) {
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, user.getId())
                .orElseThrow(() -> new NoSuchElementException("Notification not found."));
        notification.markRead();
        return toDto(notificationRepository.save(notification));
    }

    @Transactional
    public long markAllRead(User user) {
        return notificationRepository.markAllReadByUserId(user.getId());
    }

    private NotificationDTO toDto(Notification notification) {
        return new NotificationDTO(notification.getId(), notification.getTitle(), notification.getMessage(),
                notification.getTargetPath(), notification.getCreatedAt(), notification.isRead());
    }
}
