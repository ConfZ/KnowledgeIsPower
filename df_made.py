#读取 TF-IDF 矩阵和特征列表，将它们处理成一个 DataFrame，然后将该 DataFrame 保存到一个新文件
import os
from argparse import ArgumentParser, ArgumentDefaultsHelpFormatter
from os import listdir, mkdir
from os.path import isdir, join, basename
from sklearn.feature_extraction.text import TfidfVectorizer
from pickle import dump,load
import csv
import pandas as pd

in_directory = 'C:\\Users\\86188\\PycharmProjects\\Knowledge is Power\\sensitive_2011-2021\\2021'
matrix_path = 'C:\\Users\\86188\\PycharmProjects\\Knowledge is Power\\sample_feature_matrix_within_a_year_new\\tfidf_matrix-2021.p'
features_path = 'C:\\Users\\86188\\PycharmProjects\\Knowledge is Power\\features.p'
out_directory = 'C:\\Users\\86188\\PycharmProjects\\Knowledge is Power\\sample_feature_matrix_within_a_year_new'


with open(features_path, 'rb') as file:
    features = load(file)

with open(matrix_path, 'rb') as file:
    matrix= load(file)

matrix = matrix.toarray()
df = pd.DataFrame(matrix)
paths = [join(in_directory, f) for f in listdir(in_directory)]
df.index = [os.path.splitext(basename(path))[0] for path in paths]
df.columns = features

with open(join(out_directory, 'tfidf_matrix_df-2021.p'), 'wb') as file:
    dump(df, file)

# with open('C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\sample_feature_matrix_within_a_year_new\\tfidf_matrix-2021.p', 'rb') as f:
#     data = pickle.load(f).toarray()
# df = pd.DataFrame(data)

# apk_to_MD5 = {}
# with open(csv_file_path, 'r') as csv_file:
#     reader = csv.reader(csv_file)
#     next(reader)  # 跳过标题行
#     for row in reader:
#         apk_to_MD5[row[1]] = row[0]
#
# with open(features_path, 'rb') as file:
#     features = pickle.load(file)
#
# paths = [join(in_directory, f) for f in listdir(in_directory)]
# index_list = []
# for path in paths:
#     apk = os.path.splitext(basename(path))[0]+'.apk'
#     if apk in apk_to_MD5:
#         index_list.append(apk_to_MD5[apk])
# df.columns = features
# df.index = index_list
# with open(join(out_directory, 'tfidf_matrix_dfMD5-2021.p'), 'wb') as file:
#     dump(df, file)