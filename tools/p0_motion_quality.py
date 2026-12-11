#!/usr/bin/env python3
"""Matched debug-emulator capture experiment; no frame interpolation."""
import argparse
import importlib.util
import json
import math
from pathlib import Path
import select
import shutil
import tempfile
import statistics
import subprocess
import time

PROFILES = {'baseline': ('720x1600', 4000000), 'lighter': ('540x1200', 2500000),
            'host': (None, None)}


def output_suffix(profile):
    return '.webm' if profile == 'host' else '.mp4'


def console(adb, *args):
    response = adb('emu', *args, timeout=30)
    lines = response.splitlines()
    if any(line.strip().startswith('KO') for line in lines) or not any(line.strip() == 'OK' for line in lines):
        raise RuntimeError(f'Emulator console {args[0]} failed: {response}')
    return response


class HostRecorder:
    """Local emulator console WebM. Never pull this file from guest storage."""
    def __init__(self, adb, destination):
        self.adb = adb
        self.destination = Path(destination)
        self.temp = tempfile.TemporaryDirectory(prefix='nous-motion-')
        self.output = Path(self.temp.name) / 'host.webm'
        self.started = False

    def start(self):
        # Android Studio uses the same console command and absolute path.
        # No optional size/fps flag assumed across emulator versions.
        response = console(self.adb, 'screenrecord', 'start', '--time-limit', '90', str(self.output))
        self.started = True
        return response

    def close(self):
        try:
            if self.started:
                console(self.adb, 'screenrecord', 'stop')
                # The console acknowledges stop, but file finalization can lag.
                deadline = time.monotonic() + 10
                previous_size = -1
                stable = 0
                while time.monotonic() < deadline:
                    size = self.output.stat().st_size if self.output.is_file() else 0
                    stable = stable + 1 if size > 0 and size == previous_size else 0
                    if stable >= 2:
                        break
                    previous_size = size
                    time.sleep(.25)
                if stable < 2:
                    raise RuntimeError('Host WebM did not finalize')
        finally:
            try:
                # Preserve partial evidence even when stop failed.
                if self.output.is_file() and self.output.stat().st_size:
                    shutil.copyfile(self.output, self.destination)
            finally:
                self.temp.cleanup()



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
    command = ['ffprobe','-v','error','-select_streams','v:0','-show_frames','-show_streams','-show_format','-show_entries',
               'frame=best_effort_timestamp_time:stream=width,height,codec_name:format=duration','-of','json',str(path)]
    info = json.loads(subprocess.check_output(command, timeout=90))
    timestamps = [float(f['best_effort_timestamp_time']) for f in info['frames']]
    result = frame_stats(timestamps)
    stream = info['streams'][0]
    return dict(file=str(path), width=stream['width'], height=stream['height'],
                codec=stream['codec_name'], ptsSpanSeconds=round(timestamps[-1]-timestamps[0], 3),
                durationSeconds=float(info['format']['duration']), **result)


def load_review():
    spec = importlib.util.spec_from_file_location('review_video', Path(__file__).with_name('spatial-review-video.py'))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def guest_record_command(size, bitrate, remote):
    # Print the shell PID, then exec so the recorder keeps that PID for SIGINT.
    return f'echo {chr(36) * 2}; exec screenrecord --size {size} --bit-rate {bitrate} --time-limit 90 {remote}'


def capture(profile, variant, destination):
    review = load_review()
    adb = review.adb
    # Do not allow this debug fixture experiment on a personal device.
    if adb('shell','getprop','ro.kernel.qemu') != '1':
        raise RuntimeError('Disposable Android emulator required')
    size, bitrate = PROFILES[profile]
    destination = Path(destination)
    if destination.suffix.lower() != output_suffix(profile):
        raise ValueError(f'{profile} requires {output_suffix(profile)}')
    if destination.exists():
        raise FileExistsError(destination)
    destination.parent.mkdir(parents=True, exist_ok=True)
    remote = '/sdcard/nous-p0-motion-quality.mp4'
    saved = {k:adb('shell','settings','get','global',k) for k in review.SCALES}
    labels = ('A \u00b7 Imediata','B \u00b7 Cont\u00ednua','C \u00b7 T\u00e1til')
    proc = None
    host = None
    pid = None
    events = []
    try:
        for key in saved:
            adb('shell','settings','put','global',key,'1.0')
        review.prepare_living_variant(variant-1, labels[variant-1])
        root = review.hierarchy()
        if profile == 'host':
            host = HostRecorder(adb, destination)
            origin = time.monotonic()
            host.start()
        else:
            adb('shell','rm','-f',remote)
            proc = subprocess.Popen(['adb','shell',guest_record_command(size, bitrate, remote)],
                                    stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
            origin = time.monotonic()
            if not select.select([proc.stdout],[],[],10)[0]:
                raise RuntimeError('Recorder PID unavailable')
            pid = proc.stdout.readline().strip()
            if not pid.isdigit():
                raise RuntimeError('Invalid recorder PID')
        time.sleep(1.2)
        if proc is not None and proc.poll() is not None:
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
        if proc is not None and proc.poll() is not None:
            raise RuntimeError('Recorder exited prematurely')
    finally:
        try:
            if host is not None:
                host.close()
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
            if profile != 'host':
                adb('shell','rm','-f',remote,check=False)
    measured = probe(destination)
    if len(events) != 3 or measured['durationSeconds'] + 2 < events[-1]['hostElapsedSeconds']:
        raise RuntimeError('Recording did not cover the complete input sequence')
    return dict(profile=profile, backend='emulator-console' if profile == 'host' else 'guest-screenrecord',
                resolution=size, bitrate=bitrate, variant=variant, events=events, **measured)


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
            destination = args.directory / (profile + output_suffix(profile))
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
