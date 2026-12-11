#!/usr/bin/env python3
"""Independent debug-emulator capture experiment; no CI trigger or frame interpolation."""
import argparse
import importlib.util
import json
import math
from pathlib import Path
import select
import statistics
import subprocess
import time

PROFILES = {'baseline': ('720x1600', 4000000), 'lighter': ('540x1200', 2500000)}


def frame_stats(timestamps):
    if len(timestamps) < 2 or any(not math.isfinite(t) for t in timestamps):
        raise ValueError('Insufficient valid frame timestamps')
    gaps = [b-a for a,b in zip(timestamps,timestamps[1:])]
    if min(gaps) < 0 or sum(gaps) <= 0:
        raise ValueError('Nonmonotonic or zero-duration frames')
    return dict(frames=len(timestamps), measuredFps=round(len(gaps)/sum(gaps), 2),
                medianGapMs=round(statistics.median(gaps)*1000, 1),
                p95GapMs=round(sorted(gaps)[math.ceil(.95*len(gaps))-1]*1000, 1),
                maxGapMs=round(max(gaps)*1000, 1), gapsOver100Ms=sum(g > .100 for g in gaps))


def probe(path):
    command = ['ffprobe','-v','error','-select_streams','v:0','-show_frames','-show_entries',
               'frame=best_effort_timestamp_time','-of','json',str(path)]
    frames = json.loads(subprocess.check_output(command, timeout=90))['frames']
    result = frame_stats([float(f['best_effort_timestamp_time']) for f in frames])
    return dict(file=str(path), **result)


def load_review():
    spec = importlib.util.spec_from_file_location('review_video', Path(__file__).with_name('spatial-review-video.py'))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def capture(profile, variant, destination):
    review = load_review()
    adb = review.adb
    # Do not allow this debug fixture experiment on a personal device.
    if adb('shell','getprop','ro.kernel.qemu') != '1':
        raise RuntimeError('Disposable Android emulator required')
    size, bitrate = PROFILES[profile]
    destination = Path(destination)
    if destination.exists():
        raise FileExistsError(destination)
    destination.parent.mkdir(parents=True, exist_ok=True)
    remote = '/sdcard/nous-p0-motion-quality.mp4'
    saved = {k:adb('shell','settings','get','global',k) for k in review.SCALES}
    labels = ('A \u00b7 Imediata','B \u00b7 Cont\u00ednua','C \u00b7 T\u00e1til')
    proc = None
    pid = None
    events = []
    try:
        for key in saved:
            adb('shell','settings','put','global',key,'1.0')
        review.prepare_living_variant(variant-1, labels[variant-1])
        root = review.hierarchy()
        adb('shell','rm','-f',remote)
        proc = subprocess.Popen(['adb','shell',f'echo $$; exec screenrecord --size {size} --bit-rate {bitrate} --time-limit 90 {remote}'],
                                stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        origin = time.monotonic()
        if not select.select([proc.stdout],[],[],10)[0]:
            raise RuntimeError('Recorder PID unavailable')
        pid = proc.stdout.readline().strip()
        if not pid.isdigit():
            raise RuntimeError('Invalid recorder PID')
        time.sleep(1.2)
        if proc.poll() is not None:
            raise RuntimeError('Recorder exited before input')
        for label, hold in [('Salvos',300),('Lidos',0),('Todos',0)]:
            # One current hierarchy per state, used both to validate previous
            # selection and locate the next real input. Never fixed coordinates.
            target = review.matching(root, label)
            if target is None:
                raise RuntimeError(f'Missing choice: {label}')
            _, (x,y) = target
            events.append(dict(label=label, holdMs=hold, hostElapsedSeconds=round(time.monotonic()-origin,3)))
            if hold:
                adb('shell','input','swipe',str(x),str(y),str(x),str(y),str(hold))
            else:
                adb('shell','input','tap',str(x),str(y))
            time.sleep(.65)
            root = review.hierarchy()
            selected = review.matching(root,label)
            if selected is None or not review.selection_is_active(selected[0],label):
                raise RuntimeError(f'Input did not select {label}')
        time.sleep(1)
        if proc.poll() is not None:
            raise RuntimeError('Recorder exited prematurely')
    finally:
        try:
            if proc is not None:
                if pid and pid.isdigit() and proc.poll() is None:
                    adb('shell','kill','-2',pid,check=False)
                try:
                    proc.communicate(timeout=15)
                except subprocess.TimeoutExpired:
                    proc.kill()
                    proc.communicate()
                    raise RuntimeError('Recorder did not stop cleanly')
                adb('pull',remote,str(destination),timeout=45)
        finally:
            for key,value in saved.items():
                if value in ('','null'):
                    adb('shell','settings','delete','global',key,check=False)
                else:
                    adb('shell','settings','put','global',key,value,check=False)
            adb('shell','rm','-f',remote,check=False)
    return dict(profile=profile, resolution=size, bitrate=bitrate, variant=variant, events=events, **probe(destination))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest='command',required=True)
    analyze = sub.add_parser('analyze')
    analyze.add_argument('videos',nargs='+',type=Path)
    compare = sub.add_parser('compare', help='Matched capture profiles; preserve errors')
    compare.add_argument('directory', type=Path)
    compare.add_argument('--variant', type=int, choices=(1,2,3), default=3)
    record = sub.add_parser('capture')
    record.add_argument('--profile',choices=PROFILES,required=True)
    record.add_argument('--variant',type=int,choices=(1,2,3),required=True)
    record.add_argument('output',type=Path)
    args = parser.parse_args()
    if args.command == 'analyze':
        result = [probe(v) for v in args.videos]
    elif args.command == 'compare':
        args.directory.mkdir(parents=True, exist_ok=True)
        result = []
        for profile in PROFILES:
            destination = args.directory / (profile + '.mp4')
            try:
                item = capture(profile, args.variant, destination)
            except Exception as exc:
                item = dict(profile=profile, variant=args.variant, error=str(exc))
            result.append(item)
            destination.with_suffix('.json').write_text(json.dumps(item, indent=2), encoding='utf-8')
        (args.directory / 'comparison.json').write_text(json.dumps(result, indent=2), encoding='utf-8')
        print(json.dumps(result, indent=2))
        return int(any('error' in item for item in result))
    else:
        result = capture(args.profile,args.variant,args.output)
        args.output.with_suffix('.json').write_text(json.dumps(result,indent=2),encoding='utf-8')
    print(json.dumps(result,indent=2))


if __name__ == '__main__':
    raise SystemExit(main())
