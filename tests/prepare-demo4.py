"""Create the fixed 3+1 demo pack; verify all source/answer hashes before writing."""
import argparse
import hashlib
import importlib.util
import json
from pathlib import Path
import shutil
import tempfile
import zipfile

IDS = ('00003116.jpg', '00002140.jpg', '00005659.jpg', '00002906.jpg')

def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('output', type=Path, help='NEW directory; also creates output.zip')
    ap.add_argument('--source', type=Path, help='existing ReceiptVQA photos, for offline preparation')
    args = ap.parse_args()
    target = args.output.resolve()
    archive = target.with_suffix('.zip')
    if target.exists() or archive.exists():
        raise ValueError('Use a new output folder and ZIP name')
    root = Path(__file__).resolve().parent.parent
    fixture = root / 'tests/fixtures/receiptvqa-12'
    manifest = json.loads((fixture / 'manifest.json').read_text(encoding='utf-8'))
    rows = [next(r for r in manifest['receipts'] if r['image'] == name) for name in IDS]
    data = None
    if not args.source:
        spec = importlib.util.spec_from_file_location('prepare_receiptvqa', root / 'tests/prepare-receiptvqa.py')
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        data = module.download_prefix(max(r['archive_offset']+r['archive_length'] for r in rows))
    payload = []
    for row in rows:
        image = (args.source / row['image']).read_bytes() if args.source else module.extract_entry(data,row)
        answer = (fixture / (row['image']+'.expected.properties')).read_bytes()
        if hashlib.sha256(image).hexdigest()!=row['sha256'] or hashlib.sha256(answer).hexdigest()!=row['expected_sha256']:
            raise ValueError('Hash mismatch: '+row['image'])
        payload.append((row,image,answer))
    target.parent.mkdir(parents=True, exist_ok=True)
    staging = Path(tempfile.mkdtemp(prefix='demo4-', dir=target.parent))
    try:
        photos=staging/'photos';photos.mkdir()
        for row,image,answer in payload:
            (photos/row['image']).write_bytes(image)
            (photos/(row['image']+'.expected.properties')).write_bytes(answer)
        subset={**manifest,'selection':'Fixed demo 3 main + 1 reserve, deliberately includes successes and manual corrections; not an accuracy benchmark.',
                'demo_order':list(IDS),'reserve':IDS[-1],'receipts':rows}
        (staging/'manifest.json').write_text(json.dumps(subset,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
        shutil.copyfile(fixture/'README.md',staging/'DATA_LICENSE_AND_SOURCE.md')
        shutil.copyfile(root/'docs/dai/week2/DEMO4_HANDOFF_20261027.md',staging/'DEMO_GUIDE.md')
        with zipfile.ZipFile(archive,'x',zipfile.ZIP_DEFLATED) as z:
            for p in sorted(staging.rglob('*')):
                if p.is_file(): z.write(p,p.relative_to(staging))
        staging.rename(target)
    finally:
        if staging.exists(): shutil.rmtree(staging)
    print('DEMO_IMAGES=4; verified image and answer hashes. Folder:',target,'ZIP:',archive)

if __name__=='__main__': main()
