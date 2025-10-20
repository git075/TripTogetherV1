package dev.anurag.TripTogether.DSA;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SessionManager {


    class Session{

        private String email;
        private long expiryTime;

        public Session(String email, long expiryTime){
            this.email=email;
            this.expiryTime = expiryTime;
        }
    }

    private static Map<String, Session> activeSessions = new ConcurrentHashMap<>();

    private long sessionduration = 30 * 60 * 1000;

    public SessionManager(){
        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(this :: cleanupExpiredSessions, 5, 5, TimeUnit.MINUTES);
    }

    public String createSession(String email){
        String token = UUID.randomUUID().toString();
        long expirationTime = System.currentTimeMillis() + sessionduration;
        activeSessions.put(token, new Session(email, expirationTime));
        return token;
    }

    public boolean isValidSession(String token){
        Session session = activeSessions.get(token);
        if(session==null){
            return false;
        }
        if(System.currentTimeMillis() > session.expiryTime){
            activeSessions.remove(token);
            return false;
        }
        return true;
    }

    public String getEmail(String token){
        if(!isValidSession(token)){
            return null;
        }
        return activeSessions.get(token).email;
    }

    public void removeSession(String token){
        activeSessions.remove(token);
    }

    private void cleanupExpiredSessions(){
        long now = System.currentTimeMillis();
        activeSessions.entrySet().removeIf(entry -> entry.getValue().expiryTime < now);
    }


}
