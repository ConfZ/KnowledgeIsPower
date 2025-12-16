#计算不同malware family之间的cosion distance，并将距离超过阈值的结果保存到CSV文件中，用于构建family timeline knowledge graph
import os
import csv
import numpy as np
from scipy.spatial import distance
from pickle import load
def calculate_cosine_distance(matrix1, matrix2):
    # Flatten the matrices and calculate the cosine distance
    matrix1 = np.array(matrix1.values)
    matrix2 = np.array(matrix2.values)
    dist = 1-distance.cosine(matrix1, matrix2)
    return dist
family_dict = {}
tuples=[]
in_directory = 'C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\malware_family_with_time'
for subdir in os.listdir(in_directory):
    family_list = []
    for subsubdir in os.listdir(os.path.join(in_directory, subdir)):
        family_list.append(subsubdir)
    family_dict[subdir] = family_list
with open('C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\family_features_2011_2021\\family_pd.p', 'rb') as file:
    df = load(file)
# List all families in each year
for i in range(2011,2021):  # 2011-2020
    j = i+1
    for x in family_dict[str(i)]:
        matrix1 = df.loc[str(i) + x]
        max = 0
        index =0
        for y in family_dict[str(j)]:
            matrix2 = df.loc[str(j)+y]
        # Calculate the cosine distance
            dist = calculate_cosine_distance(matrix1, matrix2)
        #     if dist > max:
        #         max = dist
        #         index = y
        # tuples.append((x,index,max,str(i)+'-'+str(j)))
            if dist >0.7:  # 距离超过0.7的结果保存到CSV文件中
                tuples.append((x,y,dist,str(i)+'-'+str(j)))
with open('C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\family_timwline_0.7.csv','w',newline='') as file:
    writer = csv.writer(file)
    writer.writerow(['Family1','Family2','Distance','Year'])
    for tuple in tuples:
        writer.writerow(tuple)
