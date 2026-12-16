"""Extract observational paired timing from the real browser test XML."""
import json
from pathlib import Path
from statistics import median
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parent
MARKER = "NOUS_BATCH_TIMING "

def main():
    records=[]
    for file in (ROOT/"build/test-results").rglob("TEST-*.xml"):
        root=ET.parse(file).getroot()
        for node in root.findall(".//system-out"):
            raw=node.text or ""
            for part in raw.split(MARKER)[1:]:
                data,_=json.JSONDecoder().raw_decode(part)
                records.append(data)
    assert len(records)==1, ("Expected one batch timing record",len(records))
    record=records[0]
    n=record["updatesPerBatch"]
    a,b=record["baselineNs"],record["reuseNs"]
    assert n==336 and record["pairs"]==6 and len(a)==len(b)==6
    assert all(isinstance(x,int) and x>=0 for x in a+b)
    record.update({
        "order":["AB" if i%2==0 else "BA" for i in range(len(a))],
        "baselineMedianBatchNs":median(a),
        "reuseMedianBatchNs":median(b),
        "medianPairedDifferenceNs":median([x-y for x,y in zip(a,b)]),
        "baselineTotalNs":sum(a),
        "reuseTotalNs":sum(b),
        "zeroBatches":sum(x==0 for x in a+b),
        "scope":"Synchronous construction, accounting and disposal; no raster, draw or presentation",
        "observational":True,
    })
    out=ROOT/"build/reports/optical-batch-timing.json"
    out.parent.mkdir(parents=True,exist_ok=True)
    out.write_text(json.dumps(record,indent=2)+"\n")
    print(json.dumps(record,indent=2))

if __name__=="__main__":
    main()
