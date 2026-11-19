"""Read evaluation evidence only; never supply answers to the OCR extractor."""
import argparse
import csv
from pathlib import Path


def check(folder, minimum_items=3):
    if not (folder / 'COMPLETE.txt').is_file():
        raise ValueError('Incomplete measurement')
    with (folder / 'accuracy.csv').open(encoding='utf-8-sig', newline='') as stream:
        scores = list(csv.DictReader(stream))
    with (folder / 'fields.tsv').open(encoding='utf-8-sig', newline='') as stream:
        fields = list(csv.DictReader(stream, delimiter='\t'))
    if not scores or len({r['image'] for r in scores}) != len(scores):
        raise ValueError('Empty or duplicate image results')
    has_multiline = False
    for row in scores:
        name = row['image']
        n = int(row['expected_items'])
        if n <= 0 or int(row['actual_items']) != n or int(row['add_rows']) or int(row['delete_rows']):
            raise ValueError(name + ': missing/extra items')
        if row['total_correct'] != 'true' or row['date_correct'] != 'true':
            raise ValueError(name + ': wrong total/date')
        observed = [f for f in fields if f['image'] == name]
        keys = [f['field'] for f in observed]
        required = ['totalVnd', 'date'] + [f'item.{i}.{key}' for i in range(1, n + 1)
                                                     for key in ('quantity', 'amountVnd')]
        for key in required:
            matches = [f for f in observed if f['field'] == key]
            if len(matches) != 1 or matches[0]['status'] != 'CORRECT':
                raise ValueError(name + ': incorrect/missing/duplicate ' + key)
        for i in range(1, n + 1):
            names = [f for f in observed if f['field'] == f'item.{i}.name']
            if len(names) != 1 or names[0]['actual'] in ('', '<missing>'):
                raise ValueError(name + ': unnamed item')
        if len(keys) != len(set(keys)):
            raise ValueError(name + ': duplicate field')
        has_multiline |= n >= minimum_items
    if not has_multiline:
        raise ValueError('No receipt with at least ' + str(minimum_items) + ' items')
    return len(scores)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('folder', type=Path)
    args = parser.parse_args()
    count = check(args.folder)
    print(f'PASS: numeric OCR evidence for {count} images including a 3+ item receipt.')
    print('Names/categories need visual review. This is not UI/storage/laptop acceptance.')
