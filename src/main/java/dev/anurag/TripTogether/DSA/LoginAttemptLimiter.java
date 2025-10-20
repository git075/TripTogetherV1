package dev.anurag.TripTogether.DSA;

import java.time.LocalDateTime;
import java.util.LinkedList;

public class LoginAttemptLimiter {

    private LinkedList<LocalDateTime> attempts = new LinkedList<>();

    private int MAX_ATTEMPTS = 5;
    private int WINDOW_SECONDS = 60;

    public void recordAttempt(){
        attempts.add(LocalDateTime.now());
        cleanOldAttempts();
    }

    public boolean isBlocked(){
        cleanOldAttempts();
        return attempts.size() > MAX_ATTEMPTS;
    }

    private void cleanOldAttempts(){
        LocalDateTime cutoff = LocalDateTime.now().minusSeconds(WINDOW_SECONDS);
        while(!attempts.isEmpty() && attempts.getFirst().isBefore(cutoff)){
            attempts.removeFirst();
        }
    }

}
