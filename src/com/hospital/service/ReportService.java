package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.model.Stats;
import com.hospital.model.Status;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class ReportService {

    private final DoctorService doctorService;

    public ReportService(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // ---------- analytics (all values calculated dynamically) ----------
    public Stats computeStats(List<Appointment> list) {
        long total = list.size();
        long booked = list.stream().filter(a -> a.status() == Status.BOOKED).count();
        long cancelled = total - booked;
        var busiest = groupByDoctor(list).entrySet().stream()
                .max(Map.Entry.comparingByValue(java.util.Comparator.comparingInt(List::size)))
                .map(Map.Entry::getKey)
                .orElse("N/A");
        return new Stats(total, booked, cancelled, busiest);
    }

    public int computeRevenue(List<Appointment> list) {
        return list.stream()
                .filter(a -> a.status() == Status.BOOKED)
                .mapToInt(Appointment::fee)
                .sum();
    }

    public Map<String, List<Appointment>> groupByDoctor(List<Appointment> list) {
        return list.stream().collect(Collectors.groupingBy(Appointment::doctorName));
    }

    private String doctorWiseSection(List<Appointment> list) {
        var byDoctor = groupByDoctor(list);
        var sb = new StringBuilder();
        doctorService.findAll().stream()
                .filter(d -> byDoctor.containsKey(d.name()))
                .forEach(d -> sb.append(d.name()).append(" : ")
                        .append(byDoctor.get(d.name()).size()).append(System.lineSeparator()));
        return sb.length() == 0 ? "(none)" + System.lineSeparator() : sb.toString();
    }

    // ---------- synchronous report ----------
    public String buildHospitalReport(List<Appointment> list) {
        return formatReport("HOSPITAL REPORT", computeStats(list), computeRevenue(list), list)
                + "\nReport Generated Successfully!";
    }

    // ---------- asynchronous report ----------
    /**
     * Runs the statistics and revenue calculations as two Callables on an ExecutorService,
     * then combines them in a CompletableFuture pipeline.
     */
    public CompletableFuture<String> generateAsyncReport(List<Appointment> snapshot) {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<Stats> statsTask = () -> {
                System.out.println("[" + Thread.currentThread().getName() + "] calculating statistics...");
                return computeStats(snapshot);
            };
            Callable<Integer> revenueTask = () -> {
                System.out.println("[" + Thread.currentThread().getName() + "] calculating revenue...");
                return computeRevenue(snapshot);
            };
            Future<Stats> statsFuture = executor.submit(statsTask);
            Future<Integer> revenueFuture = executor.submit(revenueTask);

            return CompletableFuture
                    .supplyAsync(() -> formatReport("ASYNC HOSPITAL REPORT",
                            await(statsFuture), await(revenueFuture), snapshot))
                    .thenApply(report -> report + "\nAsync Report Generated Successfully!");
        } finally {
            executor.shutdown(); // already-submitted tasks still run to completion
        }
    }

    private String formatReport(String title, Stats s, int revenue, List<Appointment> list) {
        return """

                ========== %s ==========
                Total Appointments  : %d
                Booked Appointments : %d
                Cancelled           : %d
                Total Revenue       : Rs.%d
                Busiest Doctor      : %s

                Doctor Wise Appointments:
                %s""".formatted(title, s.total(), s.booked(), s.cancelled(), revenue,
                s.busiestDoctor(), doctorWiseSection(list));
    }

    private static <T> T await(Future<T> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for task", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Task failed", e.getCause());
        }
    }
}
