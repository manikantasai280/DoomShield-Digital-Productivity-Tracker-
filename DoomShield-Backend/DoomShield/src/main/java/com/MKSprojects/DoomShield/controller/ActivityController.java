package com.MKSprojects.DoomShield.controller;

import com.MKSprojects.DoomShield.entity.Activity;
import com.MKSprojects.DoomShield.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    /** POST new activity */
    @PostMapping
    public Activity saveActivity(@RequestBody Map<String, Object> payload) {
        Long userId = Long.parseLong(payload.get("userId").toString());
        String type = payload.get("type") != null ? payload.get("type").toString() : null;
        String value = payload.get("value") != null ? payload.get("value").toString() : null;
        int duration = payload.get("duration") != null ? Integer.parseInt(payload.get("duration").toString()) : 0;

        Activity activity = new Activity();
        activity.setType(type);
        activity.setValue(value);
        activity.setDuration(duration);

        if (payload.get("date") != null) {
            activity.setDate(LocalDate.parse(payload.get("date").toString()));
        } else {
            activity.setDate(LocalDate.now());
        }

        return activityService.saveActivity(activity, userId);
    }

    /** GET all activities for a user */
    @GetMapping
    public List<Activity> getAll(@RequestParam Long userId) {
        return activityService.getAllByUser(userId);
    }
}