import os
import struct
from androguard.core.bytecodes.dvm import DalvikVMFormat
from androguard.core.bytecodes.apk import APK
from androguard.core.analysis.analysis import Analysis
from androguard.misc import AnalyzeAPK
import csv
# Path to the folder containing the APK files
apk_folder = "F:\\数据\\8.temp\\7.data_in\\androzoo\\2011-malware"
output_folder = "D:\\newnew\\2011-new"

# 读取 features.csv 文件并将 permission 和 API 列的值存储到两个集合中
permissions = set()
apis = set()
with open('C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\features.csv', 'r') as f:
    reader = csv.DictReader(f)
    for row in reader:
        permissions.add(row['PERMISSION'])
        apis.add(row['API CALL'])
permissions.discard('')
os.makedirs(output_folder, exist_ok=True)
# Iterate over each file in the folder
for filename in os.listdir(apk_folder):
    if filename.endswith(".apk"):
        output_folder_path = os.path.join(output_folder, filename + ".txt")
        if os.path.exists(output_folder_path):
            print(f"Skipping file {filename} because it already exists")
            continue
        # Load the APK file
        document = []
        apk_path = os.path.join(apk_folder, filename)
        a, d, dx = AnalyzeAPK(apk_path)
        # Get permissions and API calls
        for i in a.get_permissions():
            for j in permissions:
                if j in i and j not in document:
                    document.append(j)
        for i in dx.get_methods():
            str = i.get_method().get_class_name().replace(';','').split('/')[-1] + "." + i.get_method().get_name()
            for j in apis:
                if j in str and j not in document:
                    document.append(j)
        with open(os.path.join(output_folder, filename+".txt"), "w") as f:
            for i in document:
                f.write(i + "\n")

        print(apk_path +"解析成功")