package addnsub;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

public class DatabaseCleanupService implements Job {

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        // Retrieve the EntityManagerFactory passed from Main
        EntityManagerFactory emf = (EntityManagerFactory) context.getJobDetail()
                .getJobDataMap().get("emf");

        System.out.println("Cron Job Triggered: Starting database cleanup...");
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            // Deletes all history from the calculations table
            int deletedCount = em.createQuery("DELETE FROM Calculation").executeUpdate(); 
            em.getTransaction().commit();
            System.out.println("Database cleared successfully! Rows deleted: " + deletedCount);
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}