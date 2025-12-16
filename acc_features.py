#将features.csv文件中的所有特征(permissions+API calls)进行汇总，并将结果保存到features.p文件中。
#!/usr/bin/env python3
from argparse import ArgumentParser, ArgumentDefaultsHelpFormatter
from pickle import dump
from os import listdir, mkdir
from os.path import isdir, join
import csv
# in_directory = 'D:\\New-Feature\\2021'
# out_directory = './features per year'
in_directory = 'D:\\features.csv'
out_directory = 'D:\\newnew\\sensitive features'
def accumulate_features(in_dir=in_directory, out_dir=out_directory):
    if not isdir(out_dir):
        mkdir(out_dir)
    permissions = set()
    apis = set()
    with open(in_dir, 'r') as f:
        reader = csv.DictReader(f)
        for row in reader:
            if row['PERMISSION']:  # 检查权限是否为空
                permissions.add(row['PERMISSION'])
            apis.add(row['API CALL'])

    features = permissions.union(apis)

    with open(join(out_dir, 'features.p'), 'wb') as file:
        dump(features, file)
# def accumulate_features(in_dir=in_directory, out_dir=out_directory):
#     if not isdir(out_dir):
#         mkdir(out_dir)
#     paths = [join(in_dir, f) for f in listdir(in_dir)]
#     features = []
#     for path in paths:
#         with open(path, 'r', encoding='utf-8') as file:
#             lines = file.read().splitlines()
#             for line in lines:
#                 if line not in features:
#                     features.append(line)
#                     print('Accumulated feature', len(features))
#     print(len(features))
#     with open(join(out_dir, 'features-2021.p'), 'wb') as file:
#         dump(features, file)


if __name__ == '__main__':
    parser = ArgumentParser(description='Accumulates all possible features of the observations in sparse string format ',
                            formatter_class=ArgumentDefaultsHelpFormatter)
    parser.add_argument('-i', '--input', type=str, default=in_directory, help='The directory in which the input '
                                                                              'observations in their raw string format '
                                                                              'are located.')
    parser.add_argument('-o', '--output', type=str, default=out_directory, help='The directory which the output file '
                                                                                'should be written to.')
    args = parser.parse_args()
    in_directory = args.input
    out_directory = args.output
    accumulate_features(in_directory, out_directory)
