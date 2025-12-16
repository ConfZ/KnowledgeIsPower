from argparse import ArgumentParser, ArgumentDefaultsHelpFormatter
from os import listdir, mkdir
from os.path import isdir, join
from sklearn.feature_extraction.text import TfidfVectorizer
from pickle import dump,load

features_path = 'C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\features.p'
in_directory = 'C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\sensitive_2011-2021\\2021'
out_directory = 'C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\sample_feature_matrix_within_a_year_new'

with open(features_path, 'rb') as file:
    features = load(file)


if not isdir(out_directory):
    mkdir(out_directory)


paths = [join(in_directory, f) for f in listdir(in_directory)]
documents = []
for path in paths:
    with open(path, 'r',encoding='utf-8') as file:
        documents.append(file.read())
vectorizer = TfidfVectorizer(input='content', lowercase=False, vocabulary=features,token_pattern=r"(?u)\b[\w\.]+\b")
tfidf_matrix = vectorizer.fit_transform(documents)
with open(join(out_directory, 'tfidf_matrix-2021.p'), 'wb') as file:
    dump(tfidf_matrix, file)
