package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.MeetingNotification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationDao extends JpaRepository<MeetingNotification, Long> {
}
