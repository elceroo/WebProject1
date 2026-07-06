package addnsub;

import io.javalin.Javalin;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;

public class Main {
    public static void main(String[] args) {
        // 1. Setup Database Connection
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("CalculationPU");

        // 2. Start Web Server with broad local CORS permissions for Flutter Web
        Javalin app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(it -> {
                    it.anyHost(); 
                });
            });
        }).start(8080);

        // 3. Setup your Cron Job Scheduler
        try {
            Scheduler scheduler = StdSchedulerFactory.getDefaultScheduler();
            scheduler.start();

            // Define the job and tie it to our Service Class
            JobDetail job = JobBuilder.newJob(DatabaseCleanupService.class)
                    .withIdentity("cleanupJob", "group1")
                    .build();

            // Pass our database connection factory to the service class
            job.getJobDataMap().put("emf", emf);

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("midnightTrigger", "group1")
                    .withSchedule(CronScheduleBuilder.cronSchedule("0 0/5 * * * ?")) 
                    .build();

            // Tell quartz to schedule the job using our trigger
            scheduler.scheduleJob(job, trigger);
            System.out.println("Database cleanup scheduler started. Cron rule: Every 5 minutes.");

        } catch (SchedulerException se) {
            se.printStackTrace();
        }

        // 4. Your Flutter route with calculation math logic
        app.post("/calculate", ctx -> {
            // Read data sent from Flutter
            String num1Str = ctx.queryParam("num1");
            String num2Str = ctx.queryParam("num2");
            String op = ctx.queryParam("operator");
            
            if (num1Str == null || num2Str == null || op == null) {
                ctx.status(400).result("Missing parameters");
                return;
            }

            int num1 = Integer.parseInt(num1Str);
            int num2 = Integer.parseInt(num2Str);
            
            // Validate input ranges
            if (num1 < 1 || num1 > 999999 || num2 < 1 || num2 > 999999) {
                ctx.status(400).result("Error: Numbers must be between 1 and 999999");
                return;
            }

            // Using Double object wrapper to allow storing 'null' for undefined division states
            Double result = null;
            boolean isUndefined = false;
            
            if (op.equals("+")) {
                result = (double) num1 + num2;
            } else if (op.equals("-")) {
                result = (double) num1 - num2;
            } else if (op.equals("*")) {
                result = (double) num1 * num2;
            } else if (op.equals("/")) {
                if (num2 == 0) {
                    isUndefined = true;
                } else {
                    // Explicitly cast to double so 5 / 2 gives 2.5 instead of rounding down to 2.0
                    result = (double) num1 / num2;
                }
            } else {
                ctx.status(400).result("Invalid operator");
                return;
            }
            
            // Validate output range (only if the calculation is actually valid/defined)
            if (!isUndefined && (result < 1 || result > 999999)) {
                ctx.status(400).result("Error: Result out of bounds (1 - 999999)");
                return;
            }

            // Save to pgAdmin
            EntityManager em = emf.createEntityManager();
            em.getTransaction().begin();
            
            // This maps perfectly to our updated Double result constructor!
            Calculation calc = new Calculation(num1, num2, op, result);
            
            em.persist(calc);
            em.getTransaction().commit();
            em.close();

            // Return the correct response back to the Flutter frontend UI
            if (isUndefined) {
                ctx.result("Undefined");
            } else {
                ctx.result(String.valueOf(result));
            }
        });
    }
}