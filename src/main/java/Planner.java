import java.util.*;

class Planner {
    static final int[] SPEED = {1000, 1500, 2000, 3000};

    // Her dizi elemanı ilgili görevin çalışacağı VM'nin indeksidir.
    static int[] roundRobin(int n) {
        int[] plan = new int[n];
        for (int i = 0; i < n; i++) plan[i] = i % SPEED.length;
        return plan;
    }

    static int[] fcfs(int[] jobs) {
        int[] plan = new int[jobs.length];
        double[] free = new double[SPEED.length];
        for (int i = 0; i < jobs.length; i++) {
            int v = 0;
            for (int k = 1; k < free.length; k++)
                if (free[k] < free[v]) v = k;
            plan[i] = v;
            free[v] += (double) jobs[i] / SPEED[v];
        }
        return plan;
    }

    record Candidate(int[] plan, double time) {}

    static Candidate evaluate(int[] jobs, int[] plan) {
        double[] load = new double[SPEED.length];
        double max = 0;
        for (int i = 0; i < jobs.length; i++) {
            int v = plan[i];
            load[v] += (double) jobs[i] / SPEED[v];
            max = Math.max(max, load[v]);
        }
        return new Candidate(plan, max);
    }

    private static Candidate pick(Candidate[] pool, Random rng) {
        Candidate best = pool[rng.nextInt(pool.length)];
        for (int i = 1; i < 3; i++) {
            Candidate c = pool[rng.nextInt(pool.length)];
            if (c.time < best.time) best = c;
        }
        return best;
    }

    static int[] genetic(int[] jobs, long seed) {
        Random rng = new Random(seed);
        Candidate[] pool = new Candidate[60];
        // Başlangıçta iki temel çözümü de koru.
        pool[0] = evaluate(jobs, fcfs(jobs));
        pool[1] = evaluate(jobs, roundRobin(jobs.length));
        for (int i = 2; i < pool.length; i++) {
            int[] genes = rng.ints(jobs.length, 0, SPEED.length).toArray();
            pool[i] = evaluate(jobs, genes);
        }
        Comparator<Candidate> order = Comparator.comparingDouble(Candidate::time);
        for (int g = 0; g < 100; g++) {
            Arrays.sort(pool, order);
            Candidate[] next = new Candidate[pool.length];
            System.arraycopy(pool, 0, next, 0, 2);
            for (int i = 2; i < next.length; i++) {
                int[] a = pick(pool, rng).plan, b = pick(pool, rng).plan;
                int[] child = new int[jobs.length];
                int cut = rng.nextInt(jobs.length);
                for (int j = 0; j < jobs.length; j++) {
                    child[j] = j < cut ? a[j] : b[j];
                    if (rng.nextInt(jobs.length) == 0) child[j] = rng.nextInt(SPEED.length);
                }
                next[i] = evaluate(jobs, child);
            }
            pool = next;
        }
        return Collections.min(Arrays.asList(pool), order).plan;
    }
}
