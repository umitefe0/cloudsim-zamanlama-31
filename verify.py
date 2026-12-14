"""Python 3, ek paket gerektirmez. CSV dosyalarını bağımsız denetler."""
import csv
from pathlib import Path
from collections import defaultdict
import sys

folder = Path(sys.argv[1] if len(sys.argv) > 1 else 'results')
def read(name):
    with (folder / name).open() as f:
        return list(csv.DictReader(f))

plans = defaultdict(list)
for row in read('plans.csv'):
    plans[int(row['tasks']), int(row['seed'])].append(row)

seen = set()
speed = [1000, 1500, 2000, 3000]
errors = []
for row in read('runs.csv'):
    n, seed, alg = int(row['tasks']), int(row['seed']), row['algorithm']
    jobs = plans[n, seed]
    assert len(jobs) == n and (n, seed, alg) not in seen
    seen.add((n, seed, alg))
    load = [0.] * 4
    for i, job in enumerate(jobs):
        vm = int(job[alg])
        assert int(job['job']) == i and 0 <= vm < 4
        if alg == 'RR':
            assert vm == i % 4
        if alg == 'FCFS':
            assert vm == load.index(min(load))
        load[vm] += int(job['mi']) / speed[vm]
    t = float(row['makespan_s'])
    errors.append(abs(t - max(load)) / max(load))
    assert abs(float(row['cost_usd']) - t * .43 / 3600) < 1e-7
    assert 0 < float(row['utilization_pct']) <= 100
    assert abs(float(row['utilization_pct']) - 25 * sum(load) / max(load)) < .5

assert seen == {(n, seed, a) for n in (30, 100, 300)
                for seed in range(231118027, 231118037) for a in ('FCFS','RR','GA')}
assert max(errors) < .005
print(f'OK: {len(seen)} runs, maximum relative deviation: {max(errors):.4%}')
