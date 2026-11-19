"""Bounded re-recognition of malformed numeric boxes from pixels, never labels."""
from collections import Counter
import io
import re
import subprocess
import time


def suspect_number(text):
    text = text.strip()
    if re.fullmatch(r'\d{1,3}(?:[.,]\d{3})+[dđ]?|\d+[dđ]?|\d+[.,]\d{1,2}', text):
        return False
    return (len(text) <= 18 and re.fullmatch(r'[0-9.,/()±|IOC]+', text) is not None
            and len(re.findall(r'\d', text)) >= 3 and re.search(r'[.,]', text) is not None
            and text.count('/') <= 1)


def consensus(readings):
    valid = []
    for reading in readings:
        value = reading.strip().rstrip('.,')
        if re.fullmatch(r'\d{1,3}(?:[.,]\d{3})+', value):
            valid.append(value.replace('.', ','))
    votes = Counter(valid).most_common()
    if votes and votes[0][1] >= 2 and (len(votes) == 1 or votes[0][1] > votes[1][1]):
        return votes[0][0]
    return None


def refine_numbers(image, result, executable, budget_seconds=18.0):
    texts = list(result['rec_texts'])
    if budget_seconds <= 0:
        return dict(result, rec_texts=texts)
    import cv2
    import numpy as np
    from PIL import Image, ImageOps
    deadline = time.monotonic() + budget_seconds
    examined = 0
    source_pixels = None
    for index, (text, polygon) in enumerate(zip(texts, result['rec_polys'])):
        if time.monotonic() >= deadline or examined >= 24:
            break
        if not suspect_number(text):
            continue
        examined += 1
        p = np.asarray(polygon, dtype=float)
        if p.shape != (4, 2) or not np.isfinite(p).all():
            continue
        left, top = p.min(axis=0); right, bottom = p.max(axis=0)
        width, height = right-left, bottom-top
        if min(width, height) < 2:
            continue
        box = (max(0, int(left-width*.05)), max(0, int(top-height*.175)),
               min(image.width, int(right+width*.05)+1), min(image.height, int(bottom+height*.175)+1))
        if box[2] <= box[0] or box[3] <= box[1]:
            continue
        crop = image.crop(box).convert('L')
        scale = min(3.0, 1800/crop.width, 240/crop.height)
        crop = crop.resize((max(1,round(crop.width*scale)), max(1,round(crop.height*scale))), Image.Resampling.BICUBIC)
        gray = np.asarray(crop)
        # Each crop geometry must independently reach agreement; never pool ties.
        for geometry in range(2):
            if geometry == 1:
                if time.monotonic() >= deadline:
                    break
                center = p.mean(axis=0)
                expanded = (center+(p-center)*[1.1,1.35]).astype('float32')
                w = min(1800,max(6,round(max(np.linalg.norm(expanded[1]-expanded[0]),np.linalg.norm(expanded[2]-expanded[3]))*3)))
                h = min(240,max(6,round(max(np.linalg.norm(expanded[3]-expanded[0]),np.linalg.norm(expanded[2]-expanded[1]))*3)))
                transform = cv2.getPerspectiveTransform(expanded,np.array([[0,0],[w-1,0],[w-1,h-1],[0,h-1]],dtype='float32'))
                if source_pixels is None:
                    source_pixels = np.asarray(image)
                gray = cv2.cvtColor(cv2.warpPerspective(source_pixels,transform,(w,h),borderMode=cv2.BORDER_REPLICATE),cv2.COLOR_RGB2GRAY)
            readings = []
            for mode, psm in (('gray',7), ('otsu',7), ('otsu',8), ('adaptive',8)):
                remaining = deadline-time.monotonic()
                if remaining <= .05:
                    break
                pixels = gray
                if mode == 'otsu':
                    pixels = cv2.threshold(gray,0,255,cv2.THRESH_BINARY+cv2.THRESH_OTSU)[1]
                elif mode == 'adaptive':
                    pixels = cv2.adaptiveThreshold(gray,255,cv2.ADAPTIVE_THRESH_GAUSSIAN_C,cv2.THRESH_BINARY,31,11)
                data = io.BytesIO()
                ImageOps.expand(Image.fromarray(pixels),15,'white').save(data,format='PNG')
                try:
                    response = subprocess.run([executable,'stdin','stdout','-l','eng','--psm',str(psm),
                        '-c','tessedit_char_whitelist=0123456789.,'], input=data.getvalue(),
                        stdout=subprocess.PIPE,stderr=subprocess.DEVNULL,timeout=min(2.0,remaining),check=False)
                except (OSError, subprocess.TimeoutExpired):
                    return dict(result, rec_texts=texts)
                if response.returncode == 0 and len(response.stdout) <= 1024:
                    readings.append(response.stdout.decode('utf-8',errors='replace'))
            value = consensus(readings)
            if value is not None:
                texts[index] = value
                break
    return dict(result, rec_texts=texts)
