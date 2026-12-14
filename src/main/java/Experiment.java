import java.util.*;
import java.io.*;
import java.nio.file.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.brokers.DatacenterBrokerSimple;
import org.cloudbus.cloudsim.datacenters.DatacenterSimple;
import org.cloudbus.cloudsim.hosts.HostSimple;
import org.cloudbus.cloudsim.resources.*;
import org.cloudbus.cloudsim.vms.*;
import org.cloudbus.cloudsim.cloudlets.*;
import org.cloudbus.cloudsim.schedulers.cloudlet.CloudletSchedulerSpaceShared;
import org.cloudbus.cloudsim.utilizationmodels.UtilizationModelFull;
import org.cloudsimplus.util.Log;
import ch.qos.logback.classic.Level;

public class Experiment {
    static final double[] HOURLY = {0.05, 0.08, 0.11, 0.19};
    record Metrics(double seconds, double cost, double usage) {}

    static Metrics simulate(int[] jobs, int[] plan) {
        CloudSim sim = new CloudSim(0.0001);
        List<Pe> cores = new ArrayList<>();
        for (int i = 0; i < 4; i++) cores.add(new PeSimple(3000));
        var host = new HostSimple(16384, 10000, 1000000, cores);
        new DatacenterSimple(sim, List.of(host));
        var broker = new DatacenterBrokerSimple(sim);
        List<Vm> machines = new ArrayList<>();
        for (int speed : Planner.SPEED) {
            Vm vm = new VmSimple(speed, 1);
            vm.setCloudletScheduler(new CloudletSchedulerSpaceShared());
            machines.add(vm);
        }
        broker.submitVmList(machines);
        List<Cloudlet> tasks = new ArrayList<>();
        for (int i = 0; i < jobs.length; i++) {
            Cloudlet task = new CloudletSimple(jobs[i], 1, new UtilizationModelFull());
            task.setVm(machines.get(plan[i]));
            tasks.add(task);
        }
        broker.submitCloudletList(tasks);
        sim.start();
        double first = Double.POSITIVE_INFINITY, last = 0, busy = 0;
        for (int i = 0; i < jobs.length; i++) {
            Cloudlet t = tasks.get(i);
            if (t.getStatus() != Cloudlet.Status.SUCCESS || t.getVm() != machines.get(plan[i]))
                throw new IllegalStateException("Görev veya VM hatası: " + i);
            first = Math.min(first, t.getExecStartTime());
            last = Math.max(last, t.getFinishTime());
            busy += t.getFinishTime() - t.getExecStartTime();
        }
        double span = last - first;
        double usage = 100 * busy / (machines.size() * span);
        if (usage > 100.0001 || usage <= 0 || Math.abs(span - Planner.evaluate(jobs, plan).time()) > 0.005 * span)
            throw new IllegalStateException("Süre veya kullanım tutarsız: " + span + " " + usage + " expected " + Planner.evaluate(jobs, plan).time());
        return new Metrics(span, span * Arrays.stream(HOURLY).sum() / 3600, usage);
    }

    public static void main(String[] args) throws IOException {
        Log.setLevel(Level.ERROR);
        Locale.setDefault(Locale.US);
        Path dir = Files.createDirectories(Path.of(args.length == 0 ? "results" : args[0]));
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(dir.resolve("runs.csv")));
             PrintWriter trace = new PrintWriter(Files.newBufferedWriter(dir.resolve("plans.csv")))) {
            out.println("tasks,seed,algorithm,makespan_s,cost_usd,utilization_pct");
            trace.println("tasks,seed,job,mi,FCFS,RR,GA");
            for (int n : new int[]{30, 100, 300}) {
                for (long seed = 231118027L; seed < 231118037L; seed++) {
                    int[] jobs = new Random(seed).ints(n, 1, 21).map(x -> x * 6000).toArray();
                    int[][] plans = {Planner.fcfs(jobs), Planner.roundRobin(n), Planner.genetic(jobs, seed + 1000)};
                    String[] names = {"FCFS", "RR", "GA"};
                    for (int i = 0; i < n; i++)
                        trace.printf("%d,%d,%d,%d,%d,%d,%d%n", n, seed, i, jobs[i], plans[0][i], plans[1][i], plans[2][i]);
                    for (int a = 0; a < plans.length; a++) {
                        Metrics m = simulate(jobs, plans[a]);
                        String row = String.format("%d,%d,%s,%.3f,%.8f,%.4f", n, seed, names[a], m.seconds, m.cost, m.usage);
                        out.println(row);
                        System.out.println(row);
                    }
                }
            }
            if (out.checkError() || trace.checkError()) throw new IOException("CSV yazılamadı");
        }
    }
}
