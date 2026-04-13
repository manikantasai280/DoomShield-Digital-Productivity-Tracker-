package com.MKSprojects.DoomShield.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "activities")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String appName; // optional, can be null for clicks/scrolls

    private int duration; // minutes or 0 for instant actions

    private String type; // CLICK / SCROLL / BLUR / FOCUS / WORK / BREAK

    private String value; // e.g., "BUTTON", "window.scrollY", "tab inactive"

    private LocalDate date;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user; // link to user

    public Activity() {
        this.date = LocalDate.now(); // default to today
        this.duration = 0;
    }

    // Getters and Setters

    public Long getId() { return id; }

    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}