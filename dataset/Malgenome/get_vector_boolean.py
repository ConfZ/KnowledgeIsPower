import os
from argparse import ArgumentParser, ArgumentDefaultsHelpFormatter
from os import listdir, mkdir
from os.path import isdir, join,basename
from pickle import dump,load
import csv
import pandas as pd

features_path = '/home/QiuYu/features.p'
in_directory = '/home/QiuYu/dataset/mal-analysis'
out_directory = '/home/QiuYu/dataset/new'

# apk_to_MD5 = {}
# with open(csv_file_path, 'r') as csv_file:
#     reader = csv.reader(csv_file)
#     next(reader)  # 跳过标题行
#     for row in reader:
#         apk_to_MD5[row[1]] = row[0]
def generate_vectors(features_path=features_path, in_directory=in_directory, out_directory=out_directory):
    if not isdir(out_directory):
        mkdir(out_directory)
    with open(features_path, 'rb') as file:
        features = load(file)
    paths = [join(in_directory, f) for f in listdir(in_directory)]
    observations = []
    index_list = []
    family_label = []
    year_lable= []
    for path in paths:
        file_paths = [join(path, f) for f in listdir(path)]
        for file_path in file_paths:
            family_label.append(basename(path))
            print('Processing file: '+ file_path)
            with open(file_path, 'r',encoding='utf-8') as file:
                observation = []
                lines = file.read().splitlines()
                # observation = [0]*len(features)  # Initialize observation vector with zeros
                # lines = file.read().splitlines()
                for feature in features:
                    if feature in lines:
                        observation.append(1)
                    else:
                        observation.append(0)
                observations.append(observation)

            apk = os.path.splitext(os.path.splitext(basename(file_path))[0])[0]
            index_list.append(apk)
        # if apk in apk_to_MD5:
        #     index_list.append(apk_to_MD5[apk])
            # observation = [0]*len(features)  # Initialize observation vector with zeros
            # lines = file.read().splitlines()
            # for line in lines:
            #     for feature in features:
            #         if feature in line:
            #             feature_index = features.index(feature)
            #             observation[feature_index] = 1  # Set the corresponding feature position to 1
        # Save the observation vector
        # filename = basename(path).replace('.txt', '.p')
    df = pd.DataFrame(observations, columns=features)
    df.index = index_list
    df['family'] = family_label
    with open(join(out_directory, 'malgenome.p'), 'wb') as file:
        dump(observations, file)
    with open(join(out_directory, 'df_malgenome.p'), 'wb') as file:
        dump(df, file)

generate_vectors(features_path,in_directory, out_directory)