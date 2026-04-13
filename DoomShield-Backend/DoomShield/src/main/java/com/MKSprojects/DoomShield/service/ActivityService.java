package com.MKSprojects.DoomShield.service;

import com.MKSprojects.DoomShield.entity.Activity;
import com.MKSprojects.DoomShield.entity.User;
import com.MKSprojects.DoomShield.repository.ActivityRepo;
import com.MKSprojects.DoomShield.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ActivityService {

    @Autowired
    private ActivityRepo activityRepository;

    @Autowired
    private UserRepo userRepository;

    // Save activity and update user metrics
    public Activity saveActivity(Activity activity, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        activity.setUser(user);
        Activity saved = activityRepository.save(activity);

        int duration = activity.getDuration(); // duration in minutes

        // Update cumulative screenTime
        if (duration > 0) {
            user.setScreenTime(user.getScreenTime() + duration);
        }

        // Update productive score
        int points = calculatePoints(activity);
        if ("WORK".equalsIgnoreCase(activity.getType())
                || "CLICK".equalsIgnoreCase(activity.getType())
                || "FOCUS".equalsIgnoreCase(activity.getType())) {
            user.setProductiveScore(user.getProductiveScore() + points);
        }

        userRepository.save(user);
        return saved;
    }

    // Get all activities for a user
    public List<Activity> getAllByUser(Long userId) {
        return activityRepository.findByUser_Id(userId);
    }

    private int calculatePoints(Activity activity) {
        if (activity.getType() == null) return 0;

        switch (activity.getType()) {
            case "CLICK":
                if ("BUTTON".equalsIgnoreCase(activity.getValue())) return 5;
                if ("LINK".equalsIgnoreCase(activity.getValue())) return 3;
                return 1;
            case "SCROLL":
                return Math.max(1, activity.getDuration() / 10);
            case "WORK":
            case "FOCUS":
                return Math.max(1, activity.getDuration() / 5);
            default:
                return 0;
        }
    }
}