package dev.anurag.TripTogether.DSA;


import java.sql.Time;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;


public class LoginAttemptLimitterDSA {

    private int MAX_ATTEMPTS;
    private int WINDOW_SECONDS;
    private int BLOCK_COUNT_TTL_SECONDS;

    private final ScheduledExecutorService cleaner = Executors.newSingleThreadScheduledExecutor();


    private ConcurrentHashMap<String, AttemptEntry> attemptMap = new ConcurrentHashMap<String, AttemptEntry>();
    private ConcurrentHashMap<String, Long> blockMap = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String , BlockCountEntry> blockCountMap = new ConcurrentHashMap<String, BlockCountEntry>();


    public LoginAttemptLimitterDSA(int MAX_ATTEMPTS, int WINDOW_SECONDS, int BLOCK_COUNT_TTL_SECONDS){
        this.MAX_ATTEMPTS = MAX_ATTEMPTS;
        this.WINDOW_SECONDS = WINDOW_SECONDS;
        this.BLOCK_COUNT_TTL_SECONDS = BLOCK_COUNT_TTL_SECONDS;
        cleaner.scheduleAtFixedRate(this::cleanupExpiredEntries, WINDOW_SECONDS, WINDOW_SECONDS, TimeUnit.SECONDS);
    }

    private String getKey(String email, String ip){
        return "login:attempt"+email+ ":" + ip;
    }

    private String getBlockKey(String email, String ip){
        return "login:block"+email+ ":" + ip;
    }

    private String getBlockCountKey(String email, String ip){
        return "login:blockCount" + email + ":" + ip;
    }

    public void recordAttempt(String email, String ip){
        String key = getKey(email, ip);
        long now = System.currentTimeMillis();
        long windowExpiry = now + TimeUnit.SECONDS.toMillis(WINDOW_SECONDS);

        attemptMap.compute(key, (k, existing) -> {
            if(existing==null || existing.isExpired(now)){
                return new AttemptEntry(new AtomicInteger(1), windowExpiry);
            }else{
                existing.count.incrementAndGet();
                return existing;
            }
        });

        AttemptEntry current = attemptMap.get(key);
        if(current!=null && current.count.get() >= MAX_ATTEMPTS){
           blockUser(email, ip);
           attemptMap.remove(key);
        }
    }

    public boolean isBlocked(String email, String ip){
        String blockKey = getBlockKey(email, ip);
        Long expiry = blockMap.get(blockKey);
        //This is a wrapper class for the primitive type long, found in the java.lang package. As a object, it can be null also.
        long now = System.currentTimeMillis();
        if(expiry==null){
            return false;
        }
        if(expiry<=now){
            blockMap.remove(blockKey,expiry);
            return false;
        }
        return true;
    }

    public void resetAttempts(String mail, String ip){
        attemptMap.remove(getKey(mail, ip));
        blockMap.remove(getBlockKey(mail, ip));
        blockCountMap.remove(getBlockCountKey(mail, ip));
    }

    public void blockUser(String mail, String ip){
        String blockKey = getBlockKey(mail, ip);
        String blockCountKey = getBlockCountKey(mail, ip);
        long now = System.currentTimeMillis();

        blockCountMap.compute(blockCountKey, (k, entry) -> {
            if (entry == null || entry.isExpired(now)) {
                // first block occurrence -> count=1, expiry blockCount TTL
                return new BlockCountEntry(new AtomicInteger(1), now + TimeUnit.SECONDS.toMillis(BLOCK_COUNT_TTL_SECONDS));
            } else {
                entry.count.incrementAndGet();
                // refresh expiry for blockCount TTL (sliding)
                entry.expiryMillis = now + TimeUnit.SECONDS.toMillis(BLOCK_COUNT_TTL_SECONDS);
                return entry;
            }
        });
        BlockCountEntry blockCountEntry = blockCountMap.get(blockCountKey);
        int prevBlocks = blockCountEntry == null ? 1 : blockCountEntry.count.get();

        // choose block duration based on prevBlocks (progressive)
        int blockDurationSeconds;
        if (prevBlocks <= 1) blockDurationSeconds = 60;
        else if (prevBlocks == 2) blockDurationSeconds = 300;
        else if (prevBlocks == 3) blockDurationSeconds = 900;
        else blockDurationSeconds = 3600;

        long blockExpiry = now + TimeUnit.SECONDS.toMillis(blockDurationSeconds);
        blockMap.put(blockKey, blockExpiry);
    }

    private void cleanupExpiredEntries(){
        long now = System.currentTimeMillis();


        for (Map.Entry<String, AttemptEntry> e : attemptMap.entrySet()) {
            AttemptEntry val = e.getValue();
            if (val == null || val.isExpired(now)) {
                attemptMap.remove(e.getKey(), val);
            }
        }


        for (Map.Entry<String, Long> e : blockMap.entrySet()) {
            Long expiry = e.getValue();
            if (expiry == null || expiry <= now) {
                blockMap.remove(e.getKey(), expiry);
            }
        }


        for (Map.Entry<String, BlockCountEntry> e : blockCountMap.entrySet()) {
            BlockCountEntry val = e.getValue();
            if (val == null || val.isExpired(now)) {
                blockCountMap.remove(e.getKey(), val);
            }
        }
    }




    public void shutdown() {
        cleaner.shutdown();
    }




    private static class AttemptEntry{
        final AtomicInteger count;
        volatile Long expiryMillis;

        public AttemptEntry(AtomicInteger count, Long expiryMillis){
            this.count = count;
            this.expiryMillis = expiryMillis;
        }

        boolean isExpired(Long nowMillis){
            return expiryMillis <= nowMillis;
        }
    }

    private static class BlockCountEntry{
        final AtomicInteger count;
        volatile  Long expiryMillis;

        public BlockCountEntry(AtomicInteger count, Long expiryMillis){
            this.count = count;
            this.expiryMillis = expiryMillis;
        }
        boolean isExpired(Long nowMillis){
            return expiryMillis <= nowMillis;
        }
    }


}
