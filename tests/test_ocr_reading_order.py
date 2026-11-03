import importlib.util
from pathlib import Path
import unittest

spec=importlib.util.spec_from_file_location('worker',Path(__file__).parents[1]/'tools/receipt_ocr.py')
worker=importlib.util.module_from_spec(spec);spec.loader.exec_module(worker)

def box(text,x,y,width,height):
    return text,[[x,y],[x+width,y],[x+width,y+height],[x,y+height]]

def read(boxes):
    return worker.reading_order(dict(rec_texts=[b[0] for b in boxes],rec_polys=[b[1] for b in boxes]))

class ReadingOrderTest(unittest.TestCase):
    def test_short_prices_inside_tall_names(self):
        self.assertEqual(read([box('Tra',0,0,60,30),box('2',100,20,10,8),box('12000',130,20,50,8)]),'Tra 2 12000')

    def test_three_separate_rows(self):
        rows=[]
        for i in range(3):
            rows += [box('Mon'+str(i),0,i*24,70,20),box('1',100,i*24+5,10,12),box('5000',140,i*24+5,40,12)]
        self.assertEqual(read(rows[::-1]),'\n'.join('Mon'+str(i)+' 1 5000' for i in range(3)))

    def test_overlapping_same_column_not_merged(self):
        self.assertEqual(read([box('First',0,0,70,30),box('Second',0,10,70,30)]),'First\nSecond')

    def test_wrapped_names_stay_separate(self):
        self.assertEqual(read([box('Product',0,0,70,10),box('(large)',0,14,60,10),box('1',100,0,10,10)]),'Product 1\n(large)')

    def test_same_baseline_sorted_left_to_right(self):
        self.assertEqual(read([box('5000',150,10,40,10),box('Item',0,10,60,10),box('1',100,10,10,10)]),'Item 1 5000')

    def test_empty_and_zero_size(self):
        self.assertEqual(read([box('  ',0,0,10,10),box('noise',0,0,0,10)]),'')

if __name__=='__main__':unittest.main()
