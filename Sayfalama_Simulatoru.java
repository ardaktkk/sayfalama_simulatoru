package simulasyon;

import java.util.*;

public class Sayfalama_Simulatoru {

    static class SimResult {
        String algorithm;
        int pageFaults;
        int hits;
        List<String> stepLogs = new ArrayList<>();

        SimResult(String algorithm) {
            this.algorithm = algorithm;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== SAYFA DEGISTIRME (PAGE REPLACEMENT) SIMULATORU ===");
        System.out.print("Sayfa referans dizisini boslukla ayirarak girin (ornegin: 7 0 1 2 0 3 0 4 2 3 0 3 2): ");
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            line = "7 0 1 2 0 3 0 4 2 3 0 3 2";
        }

        String[] tokens = line.split("\\s+");
        int[] pages = new int[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            pages[i] = Integer.parseInt(tokens[i]);
        }

        System.out.print("Bellek cerceve (frame) sayisini girin (ornegin: 3): ");
        int frameCount = Integer.parseInt(scanner.nextLine().trim());

        SimResult fifoResult = simulateFIFO(pages, frameCount);
        SimResult lruResult = simulateLRU(pages, frameCount);
        SimResult optimalResult = simulateOptimal(pages, frameCount);

        printDetailedLog(fifoResult);
        printDetailedLog(lruResult);
        printDetailedLog(optimalResult);

        printComparisonSummary(pages.length, frameCount, fifoResult, lruResult, optimalResult);
        scanner.close();
    }

    public static SimResult simulateFIFO(int[] pages, int frameCount) {
        SimResult result = new SimResult("FIFO");
        List<Integer> frames = new ArrayList<>();
        Queue<Integer> queue = new LinkedList<>();

        for (int i = 0; i < pages.length; i++) {
            int page = pages[i];
            boolean hit = frames.contains(page);

            if (hit) {
                result.hits++;
            } else {
                result.pageFaults++;
                if (frames.size() < frameCount) {
                    frames.add(page);
                    queue.add(page);
                } else {
                    int victim = queue.poll();
                    int idx = frames.indexOf(victim);
                    frames.set(idx, page);
                    queue.add(page);
                }
            }
            result.stepLogs.add(formatStep(i + 1, page, frames, frameCount, hit));
        }
        return result;
    }

    public static SimResult simulateLRU(int[] pages, int frameCount) {
        SimResult result = new SimResult("LRU");
        List<Integer> frames = new ArrayList<>();
        Map<Integer, Integer> lastUsedIndex = new HashMap<>();

        for (int i = 0; i < pages.length; i++) {
            int page = pages[i];
            boolean hit = frames.contains(page);

            if (hit) {
                result.hits++;
            } else {
                result.pageFaults++;
                if (frames.size() < frameCount) {
                    frames.add(page);
                } else {
                    int lruPage = frames.get(0);
                    int minLastUsed = Integer.MAX_VALUE;
                    for (int f : frames) {
                        int usedAt = lastUsedIndex.getOrDefault(f, -1);
                        if (usedAt < minLastUsed) {
                            minLastUsed = usedAt;
                            lruPage = f;
                        }
                    }
                    int idx = frames.indexOf(lruPage);
                    frames.set(idx, page);
                }
            }
            lastUsedIndex.put(page, i);
            result.stepLogs.add(formatStep(i + 1, page, frames, frameCount, hit));
        }
        return result;
    }

    public static SimResult simulateOptimal(int[] pages, int frameCount) {
        SimResult result = new SimResult("Optimal");
        List<Integer> frames = new ArrayList<>();

        for (int i = 0; i < pages.length; i++) {
            int page = pages[i];
            boolean hit = frames.contains(page);

            if (hit) {
                result.hits++;
            } else {
                result.pageFaults++;
                if (frames.size() < frameCount) {
                    frames.add(page);
                } else {
                    int victimPage = frames.get(0);
                    int farthestNextUse = -1;

                    for (int f : frames) {
                        int nextUse = Integer.MAX_VALUE;
                        for (int j = i + 1; j < pages.length; j++) {
                            if (pages[j] == f) {
                                nextUse = j;
                                break;
                            }
                        }
                        if (nextUse > farthestNextUse) {
                            farthestNextUse = nextUse;
                            victimPage = f;
                        }
                    }
                    int idx = frames.indexOf(victimPage);
                    frames.set(idx, page);
                }
            }
            result.stepLogs.add(formatStep(i + 1, page, frames, frameCount, hit));
        }
        return result;
    }

    private static String formatStep(int step, int page, List<Integer> frames, int frameCount, boolean hit) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Adim %2d | Sayfa: %2d | Cerceveler: [", step, page));
        for (int i = 0; i < frameCount; i++) {
            if (i < frames.size()) {
                sb.append(frames.get(i));
            } else {
                sb.append("-");
            }
            if (i < frameCount - 1) {
                sb.append(", ");
            }
        }
        sb.append("] | Durum: ").append(hit ? "HIT" : "PAGE FAULT");
        return sb.toString();
    }

    private static void printDetailedLog(SimResult result) {
        System.out.println("\n--- " + result.algorithm + " Detayli Bellek Durumu ---");
        for (String log : result.stepLogs) {
            System.out.println(log);
        }
    }

    private static void printComparisonSummary(int totalRequests, int frameCount,
                                               SimResult fifo, SimResult lru, SimResult optimal) {
        System.out.println("\n================ KARSILASTIRMA OZETI ================");
        System.out.println("Toplam Sayfa Istegi : " + totalRequests);
        System.out.println("Cerceve (Frame) Sayisi: " + frameCount);
        System.out.println("---------------------------------------------------");
        System.out.printf("%-10s | %-12s | %-8s | %-12s%n",
                "Algoritma", "Page Fault", "Hit", "Fault Orani");
        System.out.println("---------------------------------------------------");
        SimResult[] all = {fifo, lru, optimal};
        for (SimResult r : all) {
            double rate = (r.pageFaults * 100.0) / totalRequests;
            System.out.printf("%-10s | %-12d | %-8d | %6.2f%%%n",
                    r.algorithm, r.pageFaults, r.hits, rate);
        }
        System.out.println("===================================================");
    }
}