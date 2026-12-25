#!/bin/bash
# usage: run-all.sh [duree_palier]  (les 3 variantes doivent tourner sur 8101/8102/8103)
DIR="$(cd "$(dirname "$0")" && pwd)"; R="$DIR/results"; mkdir -p "$R"; D=${1:-12}
CORES=$(nproc)
if [ -z "$APPEND" ]; then echo "variant,scenario,vus,rps,avg_ms,p50_ms,p95_ms,p99_ms,err_pct,cpu_pct,rss_mb" > "$R/summary.csv"
echo "variant,scenario,vus,endpoint,rps,p95_ms,err_pct" > "$R/endpoints.csv"; fi
LEVELS="${LEVELS:-read:50 read:100 read:200 join:60 join:120 mixed:50 mixed:100 heavy:30 heavy:60}"
for v in A C D; do
  port=$((8100 + $(echo "A C D" | tr ' ' '\n' | grep -n "^$v$" | cut -d: -f1) ))
  [ $v = C ] && port=8102; [ $v = D ] && port=8103; [ $v = A ] && port=8101
  k6 run -q --no-summary -e VARIANT=$v -e SCENARIO=read -e VUS=50 -e DUR=8s "$DIR/scenarios.js" >/dev/null 2>&1   # échauffement JVM
  for L in $LEVELS; do
    sc=${L%%:*}; n=${L##*:}
    s0=$(powershell -NoProfile -File "$DIR/snap.ps1" -Port $port); T0=$(date +%s.%N)
    k6 run -q --summary-export="$R/k6.json" -e VARIANT=$v -e SCENARIO=$sc -e VUS=$n -e DUR=${D}s "$DIR/scenarios.js" >/dev/null 2>&1
    T1=$(date +%s.%N); s1=$(powershell -NoProfile -File "$DIR/snap.ps1" -Port $port)
    python - "$v" "$sc" "$n" "$R" "$s0" "$s1" "$T0" "$T1" "$CORES" "$D" <<'PY'
import sys,json
v,sc,n,R,s0,s1,t0,t1,cores,D=sys.argv[1:11]
m=json.load(open(R+'/k6.json'))['metrics']; d=m['http_req_duration']; f=m['http_req_failed']
cpu=(float(s1.split(',')[0])-float(s0.split(',')[0]))/(float(t1)-float(t0))/int(cores)*100
open(R+'/summary.csv','a').write(f"{v},{sc},{n},{m['http_reqs']['rate']:.1f},{d['avg']:.1f},{d['med']:.1f},{d['p(95)']:.1f},{d['p(99)']:.1f},{f['value']*100:.2f},{cpu:.1f},{s1.split(',')[1]}\n")
out=open(R+'/endpoints.csv','a')
for k in m:
    if k.startswith('http_req_duration{ep:'):
        ep=k[len('http_req_duration{ep:'):-1]
        cnt=m.get(f'http_reqs{{ep:{ep}}}',{}).get('count',0); fe=m.get(f'http_req_failed{{ep:{ep}}}',{}).get('value',0)
        if cnt: out.write(f"{v},{sc},{n},{ep},{cnt/(int(D)+3):.1f},{m[k]['p(95)']:.1f},{fe*100:.2f}\n")
PY
    echo "done $v $sc $n"
  done
done
echo ALLDONE
