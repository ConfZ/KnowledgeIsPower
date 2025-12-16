import os
import csv

# 读取 features.csv 文件并将 permission 和 API 列的值存储到两个集合中
permissions = set()
apis = set()
with open('C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\features.csv', 'r') as f:
    reader = csv.DictReader(f)
    for row in reader:
        permissions.add(row['PERMISSION'])
        apis.add(row['API CALL'])
permissions.discard('')
# 指定要遍历的文件夹
folder_path = 'F:\\数据\\8.temp\\8.data_out\\androzoo-info\\2013-malware'
output_path = 'D:\\newnew\\new_2011-2021\\2013'
os.makedirs(output_path, exist_ok=True)
# 遍历文件夹中的所有 txt 文件
for filename in os.listdir(folder_path):
    if filename.endswith('.txt'):
        features = []
        with open(os.path.join(folder_path, filename), 'r',encoding='utf-8') as f:
            content = f.read()
            # 分割文件内容以获取 DECLARED PERMISSIONS，REQUESTED PERMISSIONS 和 METHODS 部分
            lines = content.split('\n')
            flag = 0
            for line in lines:
                if 'REQUESTED PERMISSIONS:' in line:
                    flag = 1
                    continue
                if 'MAIN ACTIVITY:' in line:
                    flag = 0
                    continue
                if flag == 1:
                    for permission in permissions:
                        if permission in line and permission not in features:
                            features.append(permission)
                if flag == 2:
                    for api in apis:
                        if api in line and api not in features:
                            features.append(api)
                if 'DECLARED PERMISSIONS:' in line:
                    flag = 1
                    continue
                elif 'METHODS:' in line:
                    flag = 2
                    continue
            for feature in features:
                with open(os.path.join(output_path, filename), 'a') as new_file:
                    new_file.write(feature+ '\n')