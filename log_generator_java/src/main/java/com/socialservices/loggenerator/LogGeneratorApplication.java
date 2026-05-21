package com.socialservices.loggenerator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.io.File;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@SpringBootApplication
public class LogGeneratorApplication implements CommandLineRunner {

    private static final int TARGET_LOGS = 10_000_000;
    private static final String OUTPUT_FILE = "social_services_2025.json";
    
    private final Random random = new Random();
    private final ObjectMapper objectMapper;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

    private final String[] badWords = {"idiota", "imbécil", "gilipollas", "pesado", "subnormal", "cabrón", "mierda", "inútil", "estúpido"};
    private final String[] normalNotes = {
        "Seguimiento rutinario realizado sin incidencias.",
        "Se ha contactado con la familia para revisión de ayudas.",
        "El usuario ha entregado la documentación requerida.",
        "Visita domiciliaria completada.",
        "Se inicia trámite para ayuda de emergencia.",
        "Entrevista presencial en el centro.",
        "Revisión de plan de intervención."
    };
    
    private final String[] threads = new String[20];
    private final List<String> workers = new ArrayList<>();
    private final Map<String, List<String>> assignments = new HashMap<>();

    public LogGeneratorApplication() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        
        for (int i = 1; i <= 20; i++) {
            threads[i-1] = "nio-8080-exec-" + i;
        }
        
        List<String> users = new ArrayList<>();
        for (int i = 1; i <= 10000; i++) {
            users.add(String.format("usuario_%05d", i));
        }
        
        for (int i = 1; i <= 100; i++) {
            String worker = String.format("trabajador_%03d", i);
            workers.add(worker);
            List<String> assigned = new ArrayList<>();
            for(int u = (i-1)*100; u < i*100; u++) {
                assigned.add(users.get(u));
            }
            assignments.put(worker, assigned);
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(LogGeneratorApplication.class, args);
    }

    @Override
public void run(String... args) throws Exception {
    File file = new File(OUTPUT_FILE);
    if (file.exists()) {
        System.out.println("Archivo ya existe, omitiendo generación.");
        return;
    }
    
    System.out.println("Iniciando generación de " + TARGET_LOGS + " logs para el año 2025...");
        int generatedCount = 0;
        LocalDateTime currentTime = LocalDateTime.of(2025, 1, 1, 0, 0, 0);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(OUTPUT_FILE))) {
            
            while (generatedCount < TARGET_LOGS) {
                // Skip weekends
                if (currentTime.getDayOfWeek() == DayOfWeek.SATURDAY || currentTime.getDayOfWeek() == DayOfWeek.SUNDAY) {
                    currentTime = currentTime.plusDays(1).withHour(0).withMinute(0);
                    continue;
                }

                // We generate logs minute by minute
                int hour = currentTime.getHour();
                int minute = currentTime.getMinute();
                
                int logsThisMinute = 0;
                
                // Working hours: 08:00 to 15:00
                if (hour >= 8 && hour < 15) {
                    int minutesSince8 = (hour - 8) * 60 + minute;
                    // Gaussian centered at 12:00 (240 minutes since 08:00)
                    double mean = 240.0;
                    double stdDev = 90.0;
                    double prob = Math.exp(-Math.pow(minutesSince8 - mean, 2) / (2 * Math.pow(stdDev, 2)));
                    
                    // Base multiplier to reach ~40,000 logs/day (approx 150 logs/min at peak)
                    double expectedLogs = prob * 180; 
                    
                    // Breakfast break: 10:30 to 11:00 (150 to 180 minutes since 8:00)
                    if (minutesSince8 >= 150 && minutesSince8 < 180) {
                        expectedLogs *= 0.05; // 95% drop in activity
                    }
                    
                    logsThisMinute = (int) (expectedLogs + random.nextGaussian() * 5);
                    if (logsThisMinute < 0) logsThisMinute = 0;
                } else if (hour == 3 && random.nextDouble() < 0.05) {
                    // Out of hours anomaly spike (5% chance of an anomaly at 3 AM)
                    logsThisMinute = random.nextInt(10) + 1;
                }
                
                for (int i = 0; i < logsThisMinute && generatedCount < TARGET_LOGS; i++) {
                    // Randomize seconds and millis within this minute
                    LocalDateTime eventTime = currentTime.withSecond(random.nextInt(60)).withNano(random.nextInt(1000) * 1000000);
                    
                    LogEvent event = generateRandomEvent(eventTime, hour);
                    String json = objectMapper.writeValueAsString(event);
                    writer.write(json);
                    writer.newLine();
                    
                    generatedCount++;
                    if (generatedCount % 500_000 == 0) {
                        System.out.println("Progreso: " + generatedCount + " logs generados...");
                    }
                }
                
                currentTime = currentTime.plusMinutes(1);
            }
        }
        
        System.out.println("Generación completada. Archivo guardado como " + OUTPUT_FILE);
    }
    
    private LogEvent generateRandomEvent(LocalDateTime timestamp, int hour) {
        String thread = threads[random.nextInt(threads.length)];
        String tsStr = formatter.format(timestamp);
        
        double rand = random.nextDouble();
        
        // 1. Anomalies out of hours
        if (hour < 8 || hour >= 15) {
            String worker = workers.get(random.nextInt(workers.size()));
            return new LogEvent(tsStr, "INFO", thread, "c.s.a.s.AuthService", worker, "Login exitoso fuera de horario.");
        }
        
        // 2. Bad words in SIUSS (0.5%)
        if (rand < 0.005) {
            String worker = workers.get(random.nextInt(workers.size()));
            String user = assignments.get(worker).get(random.nextInt(100));
            String badWord = badWords[random.nextInt(badWords.length)];
            String message = "Añadido seguimiento en SIUSS para " + user + ": El usuario es un " + badWord + " y no colabora.";
            return new LogEvent(tsStr, "INFO", thread, "c.s.a.s.SiussService", worker, message);
        }
        
        // 3. Unauthorized access (1.5%)
        if (rand < 0.02) {
            String worker = workers.get(random.nextInt(workers.size()));
            String otherWorker = workers.get(random.nextInt(workers.size()));
            while(otherWorker.equals(worker)) {
                otherWorker = workers.get(random.nextInt(workers.size()));
            }
            String unauthorizedUser = assignments.get(otherWorker).get(random.nextInt(100));
            String message = "ACCESO DENEGADO: El trabajador " + worker + " intentó acceder al expediente de " + unauthorizedUser + " sin permisos.";
            return new LogEvent(tsStr, "WARN", thread, "c.s.a.s.SecurityFilter", worker, message);
        }
        
        // 4. Brute force / Auth Failures (0.1%)
        if (rand < 0.021) {
            String worker = workers.get(random.nextInt(workers.size()));
            return new LogEvent(tsStr, "ERROR", thread, "c.s.a.s.AuthService", worker, "Fallo de autenticación: Credenciales incorrectas.");
        }
        
        // Normal Activity
        String worker = workers.get(random.nextInt(workers.size()));
        double actionRand = random.nextDouble();
        
        if (actionRand < 0.1) {
            return new LogEvent(tsStr, "INFO", thread, "c.s.a.s.AuthService", worker, "Login exitoso.");
        } else if (actionRand < 0.15) {
            return new LogEvent(tsStr, "INFO", thread, "c.s.a.s.AuthService", worker, "Logout exitoso.");
        } else if (actionRand < 0.6) {
            String user = assignments.get(worker).get(random.nextInt(100));
            String note = normalNotes[random.nextInt(normalNotes.length)];
            return new LogEvent(tsStr, "INFO", thread, "c.s.a.s.SiussService", worker, "Añadido seguimiento para " + user + ": " + note);
        } else {
            String user = assignments.get(worker).get(random.nextInt(100));
            return new LogEvent(tsStr, "INFO", thread, "c.s.a.c.UserController", worker, "Consultó el expediente de " + user);
        }
    }
}
