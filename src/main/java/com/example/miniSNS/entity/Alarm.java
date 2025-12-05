package com.example.miniSNS.entity;

import com.example.miniSNS.enums.AlarmType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Table(name = "alarm")
public class Alarm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    private Users sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id")
    private Users receiver;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private AlarmType type;

    @Column(nullable = false,length = 255)
    private String message;
    @Column(length = 255)
    private String linkPath;

    private Long targetPostId;
    private Long targetCommentId;
    private Long targetMessageId;

    @Column(nullable = false,name = "is_read")
    private boolean read = false;

    @CreatedDate
    @Column(updatable  = false)
    private LocalDateTime createdAt;

    public void markRead() {
        this.read = true;
    }
}
