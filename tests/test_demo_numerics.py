import csv
import importlib.util
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('gate', Path(__file__).with_name('check-demo-numerics.py'))
gate = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gate)


class EvidenceGateTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.score = dict(image='arbitrary.jpg', expected_items='3', actual_items='3', add_rows='0',
                          delete_rows='0', total_correct='true', date_correct='true')
        self.fields = [dict(image='arbitrary.jpg', field=k, status='CORRECT', actual='1')
                       for k in ['date', 'totalVnd'] + [f'item.{i}.{v}' for i in range(1, 4)
                                                       for v in ['quantity', 'amountVnd', 'name']]]

    def write(self):
        (self.root / 'COMPLETE.txt').write_text('Complete')
        for file, rows, delimiter in [('accuracy.csv', [self.score], ','), ('fields.tsv', self.fields, '\t')]:
            with (self.root / file).open('w', newline='', encoding='utf-8') as stream:
                writer = csv.DictWriter(stream, fieldnames=rows[0].keys(), delimiter=delimiter)
                writer.writeheader()
                writer.writerows(rows)

    def test_valid(self):
        self.write()
        self.assertEqual(gate.check(self.root), 1)

    def test_missing_row(self):
        self.score['actual_items'] = '2'
        self.write()
        with self.assertRaises(ValueError): gate.check(self.root)

    def test_wrong_quantity(self):
        self.fields[2]['status'] = 'EDIT'
        self.write()
        with self.assertRaises(ValueError): gate.check(self.root)

    def test_missing_field(self):
        self.fields.pop(2)
        self.write()
        with self.assertRaises(ValueError): gate.check(self.root)

    def test_duplicate_field(self):
        self.fields.append(self.fields[2].copy())
        self.write()
        with self.assertRaises(ValueError): gate.check(self.root)

    def test_incomplete(self):
        with self.assertRaises(ValueError): gate.check(self.root)

    def test_names_may_need_light_edit(self):
        self.fields[-1].update(status='EDIT', actual='OCR spelling')
        self.write()
        self.assertEqual(gate.check(self.root), 1)


if __name__ == '__main__':
    unittest.main()
