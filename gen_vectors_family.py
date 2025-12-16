# from sklearn.feature_extraction.text import TfidfVectorizer
# from os import listdir
# from os.path import join
# from pickle import load,dump
# import os,csv
# def calculate_tfidf(features_path, in_directory,out_directory):
#     os.makedirs(out_directory, exist_ok=True)
#     # Load features
#     with open(features_path, 'rb') as file:
#         features = load(file)
#
#     # Read all txt files in the directory
#     documents = []
#     paths = [join(in_directory, f) for f in listdir(in_directory) if f.endswith('.txt')]
#     with open('D:\\file_order-2021.csv', 'w', newline='') as file:
#         writer = csv.writer(file)
#         writer.writerow(['Order', 'Filename'])
#         for i, path in enumerate(paths):
#             writer.writerow([i, os.path.splitext(os.path.basename(path))[0]])
#     for path in paths:
#         with open(path, 'r') as file:
#             documents.append(file.read())
#
#     # # Calculate TF-IDF
#     # vectorizer = TfidfVectorizer(vocabulary=features,lowercase=False)
#     # tfidf_matrix = vectorizer.fit_transform(documents)
#     # A=tfidf_matrix.toarray()
#     # with open(join(out_directory, 'tfidf_matrix-2021.p'), 'wb') as file:
#     #     dump(A, file)
#
# # Usage
# features_path = 'D:\\newnew\\sensitive features\\features.p'
# in_directory = 'D:\\newnew\\2021'
# out_directory = 'D:\\newnew\\sample_feature_matrix_within_a_year'
#
# tfidf_matrix = calculate_tfidf(features_path, in_directory,out_directory)





from argparse import ArgumentParser, ArgumentDefaultsHelpFormatter
from os import listdir, mkdir
from os.path import isdir, join
from sklearn.feature_extraction.text import TfidfVectorizer
from pickle import dump,load
import os
import pandas as pd

features_path = 'C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\features.p'
in_directory = 'C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\malware_family_with_time'
out_directory = 'C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\family_features_2011_2021'

def generate_vectors(features_path, in_directory, out_directory):
    if not isdir(out_directory):
        os.mkdir(out_directory)
    l = []
    # Load features
    with open(features_path, 'rb') as file:
        features = load(file)
    re = []
    # Walk through all subdirectories
    for subdir in os.listdir(in_directory):
        documents = []
        for subsubdir in os.listdir(join(in_directory, subdir)):
            l.append(subdir + subsubdir)
            content = ""
            for file in os.listdir(join(join(in_directory, subdir), subsubdir)):
                if file.endswith('.txt'):
                    with open(join(join(join(in_directory, subdir), subsubdir), file), 'r') as f:
                        content += f.read()
            documents.append(content)
        re.extend(documents)

    if re:  # Check if there are any documents in the subdirectory
        vectorizer = TfidfVectorizer(input='content', lowercase=False, vocabulary=features,token_pattern=r"(?u)\b[\w\.]+\b")
        tfidf_matrix = vectorizer.fit_transform(re).toarray()
        # subdir_name = os.path.basename(subdir)
        # if subdir_name == '2021':
        #         continue
        df = pd.DataFrame(tfidf_matrix)

        df.index = l
        df.columns = features
        with open(join(out_directory, 'family_pd.p'), 'wb') as file:
            dump(df, file)

generate_vectors(features_path, in_directory, out_directory)

