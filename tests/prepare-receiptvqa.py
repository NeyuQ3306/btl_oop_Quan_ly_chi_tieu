"""Prepare the fixed 12-receipt research subset without downloading the 4GB archive.
Python standard library only. No images or detailed OCR logs are uploaded.
"""
import argparse
import hashlib
from html.parser import HTMLParser
import json
from pathlib import Path
import shutil
import struct
import tempfile
from urllib.parse import urlencode, urlparse
from urllib.request import Request, urlopen
import zlib

ARCHIVE_ID = "1neyVdo9Lp1yTvLjqm1dG8oiszy-eE27M"
MAX_PREFIX = 25 * 1024 * 1024

class DownloadForm(HTMLParser):
    def __init__(self):
        super().__init__()
        self.action = None
        self.params = {}
    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if tag == "form":
            self.action = attrs.get("action")
        if tag == "input" and "name" in attrs:
            self.params[attrs["name"]] = attrs.get("value", "")

def download_prefix(length):
    entry = "https://drive.google.com/uc?" + urlencode({"export": "download", "id": ARCHIVE_ID})
    with urlopen(entry, timeout=60) as response:
        if "text/html" in response.headers.get("Content-Type", ""):
            form = DownloadForm()
            form.feed(response.read(100_000).decode("utf-8"))
            if not form.action or urlparse(form.action).hostname != "drive.usercontent.google.com":
                raise ValueError("Official download form unavailable; no data downloaded")
            url = form.action + "?" + urlencode(form.params)
        else:
            url = response.url
    with urlopen(Request(url, headers={"Range": f"bytes=0-{length-1}"}), timeout=60) as response:
        if response.status == 206 and not response.headers.get("Content-Range", "").startswith("bytes 0-"):
            raise ValueError("Unexpected archive byte range")
        data = response.read(length)
    if len(data) != length or not data.startswith(b"PK\x03\x04"):
        raise ValueError("Archive download incomplete or not a ZIP")
    return data

def extract_entry(data, row):
    offset = row["archive_offset"]
    header = struct.unpack_from("<4s5H3I2H", data, offset)
    sig, version, flags, method, tm, dt, crc, compressed, unpacked, namesize, extrasize = header
    start = offset + 30 + namesize + extrasize
    name = data[offset+30:offset+30+namesize].decode("utf-8")
    if sig != b"PK\x03\x04" or flags & 9 or method not in (0,8):
        raise ValueError("Unsupported ZIP entry")
    if name != row["archive_member"] or start + compressed - offset != row["archive_length"]:
        raise ValueError("Archive layout changed; review the manifest")
    if unpacked > 20*1024*1024 or start + compressed > len(data):
        raise ValueError("Invalid ZIP entry length")
    encoded = data[start:start+compressed]
    if method == 8:
        decoder = zlib.decompressobj(-15)
        image = decoder.decompress(encoded, unpacked+1)
        if not decoder.eof or decoder.unconsumed_tail or decoder.unused_data:
            raise ValueError("Invalid compressed entry")
    else:
        image = encoded
    if len(image) != unpacked or zlib.crc32(image) != crc:
        raise ValueError("ZIP entry integrity check failed")
    if hashlib.sha256(image).hexdigest() != row["sha256"]:
        raise ValueError("Image SHA256 differs from visually annotated source")
    return image

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path, help="new local directory, e.g. build/receiptvqa-12")
    parser.add_argument("--prefix-file", type=Path, help="optional previously downloaded ZIP prefix")
    args = parser.parse_args()
    if args.output.exists():
        raise ValueError("Output already exists; select a new directory")
    fixture = Path(__file__).resolve().parent / "fixtures" / "receiptvqa-12"
    manifest = json.loads((fixture / "manifest.json").read_text(encoding="utf-8"))
    rows = manifest["receipts"]
    length = max(r["archive_offset"] + r["archive_length"] for r in rows)
    if not 0 < length <= MAX_PREFIX:
        raise ValueError("Unexpected download size")
    data = args.prefix_file.read_bytes() if args.prefix_file else download_prefix(length)
    images = []
    seen = set()
    for row in rows:
        if Path(row["image"]).name != row["image"] or row["sha256"] in seen:
            raise ValueError("Unsafe filename or duplicate image")
        seen.add(row["sha256"])
        expected = (fixture / (row["image"] + ".expected.properties")).read_bytes()
        if hashlib.sha256(expected).hexdigest() != row["expected_sha256"]:
            raise ValueError("Expected-answer hash mismatch")
        images.append((row, extract_entry(data,row), expected))
    args.output.parent.mkdir(parents=True, exist_ok=True)
    staging = Path(tempfile.mkdtemp(prefix="receiptvqa-", dir=args.output.parent))
    try:
        for row, image, expected in images:
            (staging / row["image"]).write_bytes(image)
            (staging / (row["image"] + ".expected.properties")).write_bytes(expected)
        shutil.copyfile(fixture / "manifest.json", staging / "manifest.json")
        shutil.copyfile(fixture / "README.md", staging / "README.md")
        staging.rename(args.output)
    finally:
        if staging.exists():
            shutil.rmtree(staging)
    print(f"PREPARED_IMAGES={len(images)}; all image and answer hashes verified; no OCR PASS implied.")

if __name__ == "__main__":
    main()
