import os
import csv
import shutil

csv_file_path = 'C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\AVClass_Result\\align with txt\\result2021_Update.csv'
apk_folder_path = 'F:\\数据\\8.temp\\7.data_in\\androzoo\\2021-malware'
output = 'F:\\数据\\8.temp\\7.data_in\\androzoo\\2021'
os.makedirs(output, exist_ok=True)
# 读取CSV文件并创建一个字典
md5_to_family = {}
with open(csv_file_path, 'r') as csv_file:
    reader = csv.reader(csv_file)
    next(reader)  # 跳过标题行
    for row in reader:
        md5_to_family[row[0]] = row[2]

# 遍历所有apk文件
for apk_file in os.listdir(apk_folder_path):
    md5 = os.path.splitext(apk_file)[0] + '.apk'  # 获取文件名（不包括扩展名）
    if md5 in md5_to_family:
        family_folder_path = os.path.join(output, md5_to_family[md5])
        if not os.path.exists(family_folder_path):
            os.makedirs(family_folder_path)
        shutil.copy(os.path.join(apk_folder_path, apk_file), os.path.join(family_folder_path, apk_file))




# import os
# import csv
# import shutil
#
# csv_file_path = 'F:\\renew\\malware-data\\result-2021.csv'
# apk_folder_path = 'D:\\New-Feature\\2021'
#
# # 读取CSV文件并创建一个字典
# apk_to_family = {}
# with open(csv_file_path, 'r') as csv_file:
#     reader = csv.reader(csv_file)
#     next(reader)  # 跳过标题行
#     for row in reader:
#         apk_to_family[row[1]] = row[2]
#
# # 遍历所有apk文件
# for apk_file in os.listdir(apk_folder_path):
#     apk_name = os.path.splitext(apk_file)[0]  # 获取文件名（不包括扩展名）
#     if apk_name in apk_to_family:
#         family_folder_path = os.path.join(apk_folder_path, apk_to_family[apk_name])
#         if not os.path.exists(family_folder_path):
#             os.makedirs(family_folder_path)
#         shutil.move(os.path.join(apk_folder_path, apk_file), os.path.join(family_folder_path, apk_file))