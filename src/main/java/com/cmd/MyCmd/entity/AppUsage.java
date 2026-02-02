package com.cmd.MyCmd.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "app_usage")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String appName;

    private long durationMinutes;

    private LocalDateTime timestamp;

    // Custom constructor for creating new usage entries (id is auto-generated)
    public AppUsage(String appName, long durationMinutes, LocalDateTime timestamp) {
        this.appName = appName;
        this.durationMinutes = durationMinutes;
        this.timestamp = timestamp;
    }
}
