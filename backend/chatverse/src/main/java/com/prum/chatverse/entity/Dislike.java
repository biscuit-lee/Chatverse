package com.prum.chatverse.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "dislike",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"disliker_id", "post_id"})
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Dislike {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    @ManyToOne
    @JoinColumn(name = "disliker_id")
    private User disliker;

    private LocalDateTime createdAt;

    @PrePersist
    private void onCreated(){
        this.createdAt = LocalDateTime.now();
    }
}
