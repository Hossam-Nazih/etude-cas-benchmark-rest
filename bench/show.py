import csv,sys,collections,subprocess,platform
R='C:/5IIR/tps jee/etude-cas-benchmark-rest/bench/results/'
S=list(csv.DictReader(open(R+'summary.csv'))); E=list(csv.DictReader(open(R+'endpoints.csv')))
names={'A':'A Jersey','C':'C @RestController','D':'D Spring Data REST'}
top={'read':'200','join':'120','mixed':'100','heavy':'60'}
t=sys.argv[1]
def row(*c,w=(22,14,14,20)): print(''.join(str(x).ljust(w[i] if i<len(w) else 14) for i,x in enumerate(c)))
if t=='t0':
    print('T0 - Configuration materielle et logicielle')
    import os
    for k,v in [('Machine','%d coeurs logiques, Windows 11'%os.cpu_count()),('Java','OpenJDK 21 (cible 17), Spring Boot 3.3.5'),('PostgreSQL','16 (docker, 2000 categories / 100000 items)'),('Test de charge','k6 (a la place de JMeter) - 12 s par palier + 3 s de montee'),('Monitoring','Actuator + compteurs CPU/RAM du processus'),('JVM flags','-Xms512m -Xmx512m'),('HikariCP','defaut Spring Boot (max 10)')]: print(f'  {k:16}{v}')
if t=='t2':
    print('T2 - Resultats par scenario (palier max) : RPS / p50 / p95 / p99 (ms) / Err %')
    for sc,v in top.items():
        print(f'\n[{sc.upper()}] {v} threads'); row('Mesure','A Jersey','C RestController','D Spring Data REST',w=(12,20,20,22))
        d={r['variant']:r for r in S if r['scenario']==sc and r['vus']==v}
        for lab,k in [('RPS','rps'),('p50 (ms)','p50_ms'),('p95 (ms)','p95_ms'),('p99 (ms)','p99_ms'),('Err %','err_pct')]:
            row(lab,*(d[x][k] for x in 'ACD'),w=(12,20,20,22))
if t=='t3':
    print('T3 - Ressources JVM (moyenne / pic sur tous les paliers)'); row('Variante','CPU % moy','CPU % pic','RAM MB moy','RAM MB pic',w=(22,12,12,13,12))
    for x in 'ACD':
        d=[r for r in S if r['variant']==x]; c=[float(r['cpu_pct']) for r in d]; m=[float(r['rss_mb']) for r in d]
        row(names[x],f'{sum(c)/len(c):.1f}',f'{max(c):.1f}',f'{sum(m)/len(m):.0f}',f'{max(m):.0f}',w=(22,12,12,13,12))
if t in('t4','t5'):
    sc,v,ttl=('read','200','T4 - Details par endpoint (scenario READ-heavy, 200 threads)') if t=='t4' else ('mixed','100','T5 - Details par endpoint (scenario MIXED, 100 threads)')
    print(ttl); row('Endpoint','Variante','RPS','p95 (ms)','Err %',w=(16,22,10,10,8))
    for ep in sorted({r['endpoint'] for r in E if r['scenario']==sc and r['vus']==v}):
        for x in 'ACD':
            r=[q for q in E if q['variant']==x and q['scenario']==sc and q['vus']==v and q['endpoint']==ep]
            if r: row(ep,names[x],r[0]['rps'],r[0]['p95_ms'],r[0]['err_pct'],w=(16,22,10,10,8))
if t=='t7':
    print('T7 - Synthese'); 
    tot={x:sum(float(r['rps']) for r in S if r['variant']==x and r['vus']==top[r['scenario']]) for x in 'ACD'}
    p95={x:sum(float(r['p95_ms']) for r in S if r['variant']==x and r['vus']==top[r['scenario']])/4 for x in 'ACD'}
    err={x:sum(float(r['err_pct']) for r in S if r['variant']==x)/len([1 for r in S if r['variant']==x]) for x in 'ACD'}
    cpu={x:sum(float(r['cpu_pct']) for r in S if r['variant']==x)/len([1 for r in S if r['variant']==x]) for x in 'ACD'}
    ram={x:sum(float(r['rss_mb']) for r in S if r['variant']==x)/len([1 for r in S if r['variant']==x]) for x in 'ACD'}
    row('Critere','Meilleure variante','Valeurs (A / C / D)',w=(28,24,50))
    b=lambda d,hi: names[(max if hi else min)(d,key=d.get)]
    row('Debit global (somme RPS)',b(tot,1),' / '.join(f'{tot[x]:.0f}' for x in 'ACD'),w=(28,24,50))
    row('Latence p95 moyenne (ms)',b(p95,0),' / '.join(f'{p95[x]:.0f}' for x in 'ACD'),w=(28,24,50))
    row('Stabilite (erreurs %)',b(err,0),' / '.join(f'{err[x]:.2f}' for x in 'ACD'),w=(28,24,50))
    row('Empreinte CPU (%)',b(cpu,0),' / '.join(f'{cpu[x]:.1f}' for x in 'ACD'),w=(28,24,50))
    row('Empreinte RAM (MB)',b(ram,0),' / '.join(f'{ram[x]:.0f}' for x in 'ACD'),w=(28,24,50))
    row('Exposition relationnelle','D Spring Data REST','CRUD + /categories/{id}/items sans code (HAL)',w=(28,24,50))
