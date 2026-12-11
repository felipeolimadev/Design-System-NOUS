#!/usr/bin/env python3
"""Compare decoded video content, not nominal FPS or Android render performance."""
import argparse
import hashlib
import json
import math
import subprocess
import tempfile
from pathlib import Path

WIDTH, HEIGHT = 180, 400


def compare_frames(previous, current, delta=8):
    if len(previous) != len(current) or not previous or len(current) % 3:
        raise ValueError('Expected equally sized RGB24 frames')
    changed = sum(max(abs(previous[i+j]-current[i+j]) for j in range(3)) >= delta
                  for i in range(0, len(current), 3))
    return changed / (len(current)//3)


def summarize(timestamps, frames, delta=8, fraction=.001):
    if not 1 <= delta <= 255 or not 0 < fraction <= 1:
        raise ValueError('Invalid change thresholds')
    if len(timestamps) < 2 or any(not math.isfinite(t) for t in timestamps):
        raise ValueError('Need two finite timestamps')
    gaps = [b-a for a,b in zip(timestamps,timestamps[1:])]
    if min(gaps) < 0 or sum(gaps) <= 0:
        raise ValueError('Invalid timestamp order or span')
    previous = None
    exact = material = count = 0
    changes = []
    for i, frame in enumerate(frames):
        if i >= len(timestamps):
            raise ValueError('More decoded frames than timestamps')
        count += 1
        if previous is not None:
            same = previous == frame
            exact += int(same)
            changed = 0.0 if same else compare_frames(previous, frame, delta)
            if changed >= fraction:
                material += 1
                changes.append(dict(ptsSeconds=round(timestamps[i]-timestamps[0],6), changedFraction=round(changed,6)))
        previous = frame
    if count != len(timestamps):
        raise ValueError('Decoded frame count does not match timestamps')
    span = sum(gaps)
    return dict(frames=count, spanSeconds=round(span,6), decodedFps=round((count-1)/span,3),
                exactAdjacentRepeats=exact, materialChanges=material,
                materialChangesPerSecond=round(material/span,3),
                materialChangeFraction=round(material/(count-1),6),
                deltaRgb=delta, minimumChangedFraction=fraction, changes=changes)


def decoded_frames(path):
    command = ['ffmpeg','-v','error','-i',str(path),'-map','0:v:0','-an','-sn','-dn',
               '-vf',f'scale={WIDTH}:{HEIGHT}:force_original_aspect_ratio=decrease,pad={WIDTH}:{HEIGHT}:(ow-iw)/2:(oh-ih)/2',
               '-pix_fmt','rgb24','-fps_mode','passthrough','-f','rawvideo','pipe:1']
    size = WIDTH*HEIGHT*3
    with tempfile.TemporaryFile() as errors:
        with subprocess.Popen(command, stdout=subprocess.PIPE, stderr=errors) as proc:
            try:
                while True:
                    frame = proc.stdout.read(size)
                    if not frame:
                        break
                    if len(frame) != size:
                        raise ValueError('Truncated decoded frame')
                    yield frame
                if proc.wait(timeout=20):
                    errors.seek(0)
                    raise RuntimeError(errors.read().decode(errors='replace'))
            finally:
                if proc.poll() is None:
                    proc.kill()
                    proc.wait()


def analyze(path, delta=8, fraction=.001):
    path = Path(path)
    raw = subprocess.check_output(['ffprobe','-v','error','-select_streams','v:0','-show_frames',
        '-show_entries','frame=best_effort_timestamp_time','-of','json',str(path)], timeout=90)
    timestamps = [float(f['best_effort_timestamp_time']) for f in json.loads(raw)['frames']]
    frames = decoded_frames(path)
    try:
        report = summarize(timestamps, frames, delta, fraction)
    finally:
        frames.close()
    with path.open('rb') as stream:
        digest = hashlib.file_digest(stream,'sha256').hexdigest()
    return dict(file=path.name, sha256=digest, normalizedWidth=WIDTH, normalizedHeight=HEIGHT,
                caveat='Decoded content at common resolution; idle and codec noise affect counts; not distinct GPU frames or animation-only FPS.', **report)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('videos',nargs='+',type=Path)
    parser.add_argument('--delta',type=int,default=8)
    parser.add_argument('--fraction',type=float,default=.001)
    parser.add_argument('--output',type=Path)
    args = parser.parse_args()
    report = [analyze(v,args.delta,args.fraction) for v in args.videos]
    data = json.dumps(report,indent=2)
    if args.output:
        args.output.write_text(data+'\n',encoding='utf-8')
    else:
        print(data)


if __name__ == '__main__':
    main()
