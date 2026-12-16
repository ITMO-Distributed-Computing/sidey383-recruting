"""Sample Kubernetes container CPU/memory through Metrics Server (read-only)."""
import argparse
import csv
from datetime import datetime, timezone
import subprocess
import sys
import time

def cpu(value):
    return float(value[:-1]) if value.endswith("m") else float(value)*1000

def memory(value):
    for suffix, multiplier in [("Ki",1024),("Mi",1024**2),("Gi",1024**3),("K",1000),("M",1000**2),("G",1000**3)]:
        if value.endswith(suffix):return float(value[:-len(suffix)])*multiplier
    return float(value)

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--context', required=True)
    p.add_argument('--seconds',type=int,default=300)
    p.add_argument('--interval',type=float,default=5)
    args=p.parse_args()
    if args.seconds<=0 or args.interval<=0:p.error('seconds and interval must be positive')
    writer=csv.writer(sys.stdout)
    writer.writerow(['timestamp_utc','pod','container','cpu_millicores','memory_bytes','error'])
    end=time.monotonic()+args.seconds
    while time.monotonic()<end:
        timestamp=datetime.now(timezone.utc).isoformat()
        try:
            result=subprocess.run(['kubectl','--context',args.context,'-n','recruiting-lab','top','pod','--containers','--no-headers'],capture_output=True,text=True,timeout=15)
            if result.returncode:writer.writerow([timestamp,'','','','',result.stderr.strip()])
            else:
                for line in result.stdout.splitlines():
                    pod,container,c,m=line.split()
                    writer.writerow([timestamp,pod,container,cpu(c),memory(m),''])
        except (subprocess.TimeoutExpired, OSError) as error:
            writer.writerow([timestamp,'','','','',str(error)])
        sys.stdout.flush()
        time.sleep(min(args.interval,max(0,end-time.monotonic())))
if __name__=='__main__':main()
