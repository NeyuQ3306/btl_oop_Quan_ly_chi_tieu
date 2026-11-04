"""Local OCR worker. Setup downloads models; inference requires local model files."""
import argparse
import contextlib
import os
from pathlib import Path
import sys
import hashlib

os.environ['PADDLE_PDX_DISABLE_MODEL_SOURCE_CHECK'] = 'True'
os.environ['PADDLE_PDX_MODEL_SOURCE'] = 'BOS'
MODELS = ('PP-OCRv5_mobile_det', 'latin_PP-OCRv5_mobile_rec')
HASHES = {
    MODELS[0]: ('05feef1acb00aa4cd7362b15f7f501fc4f99d7b1fa73c1c871e0c7b1504b0f5c',
                'afa1820cb16c1fd0dad589d0f8b389139061c1ef6d68019685fd07be997dda5b',
                '98069072e1b6b37d727fd9d9f11725faa46d6ea0de012f2ed26caea011c37699'),
    MODELS[1]: ('820b2ee8e5072de5156c3d55124c2b03c82ef278d59f453f857c0789bacb4da1',
                '53cdc8b481a7394bb108f96d0fb3432b0a8f392e22c7d18f06dbb2d42b8b25f9',
                '0bbe984570f597af3638e50bdf2e8276f3ab26a61966096538b3b0d1849f5c84')}


def verify_models(root):
    for model, hashes in HASHES.items():
        for filename, expected in zip(('inference.json', 'inference.pdiparams', 'inference.yml'), hashes):
            path = root / model / filename
            if not path.is_file() or hashlib.sha256(path.read_bytes()).hexdigest() != expected:
                raise RuntimeError('Missing/changed local models; run setup-ocr-local.ps1')


def create_engine(root, setup=False):
    from paddleocr import PaddleOCR
    options = dict(text_detection_model_name=MODELS[0], text_recognition_model_name=MODELS[1],
                   use_doc_orientation_classify=False, use_doc_unwarping=False,
                   use_textline_orientation=False, enable_mkldnn=False, cpu_threads=4)
    if not setup:
        verify_models(root)
        options.update(text_detection_model_dir=str(root / MODELS[0]),
                       text_recognition_model_dir=str(root / MODELS[1]))
    return PaddleOCR(**options)


def reading_order(result):
    from statistics import median
    words = []
    for text, polygon in zip(result['rec_texts'], result['rec_polys']):
        x = min(p[0] for p in polygon)
        y = min(p[1] for p in polygon)
        height = max(p[1] for p in polygon) - y
        right = max(p[0] for p in polygon)
        text = ' '.join(text.split())
        if text and height > 0 and right > x:
            words.append((y + height / 2, x, height, text, right))
    words.sort()
    rows = []
    for word in words:
        candidates = []
        for index, row in enumerate(rows):
            center = median(w[0] for w in row)
            height = median(w[2] for w in row)
            overlap = min(center + height / 2, word[0] + word[2] / 2) - max(center - height / 2, word[0] - word[2] / 2)
            # A short price box can sit inside a taller name box on the same
            # baseline. Require vertical overlap, and reject boxes occupying
            # the same column so neighbouring item rows are not merged.
            collision = any(min(word[4], w[4]) - max(word[1], w[1]) > .25 * min(word[4] - word[1], w[4] - w[1]) for w in row)
            if overlap >= .6 * min(height, word[2]) and not collision:
                candidates.append((abs(center - word[0]) / max(height, word[2]), index))
        if candidates:
            rows[min(candidates)[1]].append(word)
        else:
            rows.append([word])
    rows.sort(key=lambda row: (median(w[0] for w in row), min(w[1] for w in row)))
    return '\n'.join(' '.join(w[3] for w in sorted(row, key=lambda w: w[1])) for row in rows)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--setup', action='store_true')
    parser.add_argument('--check', action='store_true', help='Load and verify local models without reading a receipt')
    parser.add_argument('--models', type=Path, required=True)
    parser.add_argument('--numeric-tesseract', help='Enable bounded numeric crop OCR as a second candidate')
    parser.add_argument('image', nargs='?', type=Path)
    args = parser.parse_args()
    if args.setup and args.check:
        parser.error('--setup and --check are mutually exclusive')
    if args.check:
        with contextlib.redirect_stdout(sys.stderr):
            create_engine(args.models)
            from importlib.metadata import version
            details = 'python=' + sys.version.split()[0] + ' ' + ' '.join(name + '=' + version(name) for name in ('paddleocr', 'paddlepaddle', 'paddlex'))
        sys.stdout.buffer.write(('RECEIPT_OCR_READY_V1\n' + details + '\n').encode('utf-8'))
        return
    with contextlib.redirect_stdout(sys.stderr):
        if args.setup:
            import shutil
            create_engine(args.models, setup=True)
            for model in MODELS:
                source = Path.home() / '.paddlex' / 'official_models' / model
                shutil.copytree(source, args.models / model, dirs_exist_ok=True)
            verify_models(args.models)
            return
        if args.image is None or not args.image.is_file() or args.image.stat().st_size > 20 * 1024 * 1024:
            raise ValueError('Invalid or oversized image')
        from PIL import Image
        with Image.open(args.image) as image:
            if image.width * image.height > 40_000_000:
                raise ValueError('Image exceeds 40 million pixels')
        engine = create_engine(args.models)
        result = engine.predict(str(args.image))[0].json
        if isinstance(result, str):
            import json
            result = json.loads(result)
        text = reading_order(result['res'])
        enhanced = None
        if args.numeric_tesseract:
            try:
                from receipt_numeric import refine_numbers
                high = engine.predict(str(args.image), text_rec_score_thresh=0.0,
                                      text_det_limit_side_len=1536, text_det_limit_type='min')[0].json
                if isinstance(high, str):
                    import json
                    high = json.loads(high)
                with Image.open(args.image) as source:
                    enhanced = reading_order(refine_numbers(source.convert('RGB'), high['res'], args.numeric_tesseract))
            except (OSError, ValueError, RuntimeError):
                enhanced = None
    if enhanced is None:
        sys.stdout.buffer.write(('RECEIPT_OCR_V1\n' + text).encode('utf-8'))
    else:
        import base64
        payload = 'RECEIPT_OCR_V2\n' + '\n'.join(base64.b64encode(t.encode('utf-8')).decode('ascii') for t in (text, enhanced)) + '\n'
        sys.stdout.buffer.write(payload.encode('ascii'))


if __name__ == '__main__':
    main()
