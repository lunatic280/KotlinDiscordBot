package com.DiscordBot.KotlinDiscordBot.notification.entity

import jakarta.persistence.Entity
import jakarta.persistence.Index
import jakarta.persistence.Table

/** 감시할 사이트의 테이블과 인덱스 초안이다. 현재는 엔티티로 등록되지 않아 JPA가 관리하지 않는다. */
//@Entity
@Table(name = "watched_site",
    indexes = [
        Index(name = "idx_watched_site_alert_channel", columnList = "alert_channel_id"),
        Index(name = "idx_watched_site_user_id", columnList = "user_id"),
    Index(name = "idx_watched_site_enabled_next_check", columnList = "user_name"),
    ])
class WatchedSite(

) {

}