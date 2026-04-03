import java.util.concurrent.ThreadFactory;

/**
 * This class is used to create a ThreadFractory where the threads are daemon threads. 
 * This is to be used in the assignment of the ScheduledExecutorService variable in the ScrambleScene class.
 */
public class DaemonThreadFactory implements ThreadFactory {

    @Override
    public Thread newThread(Runnable r) {
        Thread thread = new Thread(r);
        thread.setDaemon(true);
        return thread;
    }

}