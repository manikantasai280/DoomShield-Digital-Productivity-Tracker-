package com.MKSprojects.DoomShield.controller;

import com.MKSprojects.DoomShield.entity.Activity;
import com.MKSprojects.DoomShield.repository.ActivityRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private ActivityRepo activityRepo;

    // =========================
    // Today's stats
    // =========================
    @GetMapping("/stats")
    public Map<String,Object> getDashboardStats(@RequestParam Long userId){

        // Correct query
        List<Activity> activities = activityRepo.findByUser_IdAndDate(userId, LocalDate.now());

        int screenTime = 0;
        int focusTime = 0;
        int breaks = 0;
        int productivityScore = 0;

        for(Activity act : activities){
            String type = act.getType();
            int duration = act.getDuration();

            if("WORK".equalsIgnoreCase(type)){
                screenTime += duration;
                focusTime += duration;
                productivityScore += calculatePoints(act);
            } else if("BREAK".equalsIgnoreCase(type)){
                breaks += 1;
            } else if("CLICK".equalsIgnoreCase(type) || "SCROLL".equalsIgnoreCase(type)){
                focusTime += duration;
                productivityScore += calculatePoints(act);
            }
        }

        return Map.of(
                "screenTime", screenTime,
                "focusTime", focusTime,
                "breaks", breaks,
                "productivityScore", productivityScore
        );
    }

    // =========================
    // Weekly stats
    // =========================
    @GetMapping("/weekly")
    public Map<String,Object> getWeeklyStats(@RequestParam Long userId){

        List<String> days = new ArrayList<>();
        List<Integer> focusTimes = new ArrayList<>();

        for(int i=6; i>=0; i--){
            LocalDate date = LocalDate.now().minusDays(i);
            days.add(date.getDayOfWeek().toString().substring(0,3)); // Mon, Tue...

            List<Activity> activities = activityRepo.findByUser_IdAndDate(userId, date);

            int totalFocus = 0;
            for(Activity act : activities){
                if("WORK".equalsIgnoreCase(act.getType()) ||
                        "CLICK".equalsIgnoreCase(act.getType()) ||
                        "SCROLL".equalsIgnoreCase(act.getType())){
                    totalFocus += act.getDuration();
                }
            }
            focusTimes.add(totalFocus);
        }

        return Map.of(
                "days", days,
                "focusTimes", focusTimes
        );
    }

    // =========================
    // Points calculation
    // =========================
    private int calculatePoints(Activity activity){
        if(activity.getType() == null) return 0;

        switch(activity.getType()){
            case "CLICK":
                if("BUTTON".equalsIgnoreCase(activity.getValue())) return 5;
                if("LINK".equalsIgnoreCase(activity.getValue())) return 3;
                return 1;
            case "SCROLL":
                return activity.getDuration() / 10;
            case "WORK":
                return activity.getDuration() / 5;
            case "BREAK":
                return 0;
            default:
                return 0;
        }
    }
}