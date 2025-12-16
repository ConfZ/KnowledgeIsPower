import os

from androguard.misc import AnalyzeAPK
import csv
# Path to the folder containing the APK files
apk_folder = "/home/QiuYu/dataset/malware-genome"
output_folder = "/home/QiuYu/dataset/mal-analysis"
subfolders = [f.name for f in os.scandir(apk_folder) if f.is_dir()]
# 读取 features.csv 文件并将 permission 和 API 列的值存储到两个集合中
permissions = set()
apis = set()
with open('/home/QiuYu/features.csv', 'r') as f:
    reader = csv.DictReader(f)
    for row in reader:
        permissions.add(row['PERMISSION'])
        apis.add(row['API CALL'])
permissions.discard('')
os.makedirs(output_folder, exist_ok=True)
# Iterate over each file in the folder
for sub in subfolders:
    family_folder = os.path.join(apk_folder, sub)
    for filename in os.listdir(family_folder):
        if filename.endswith(".apk"):
            output_folder_path = os.path.join(os.path.join(output_folder,sub), filename + ".txt")
            if os.path.exists(output_folder_path):
                print(f"Skipping file {filename} because it already exists")
                continue
            # Load the APK file
            document = []
            apk_path = os.path.join(family_folder, filename)
            try:
                a, d, dx = AnalyzeAPK(apk_path)
            except Exception as e:
                print(f"Error processing file {filename}: {e}")
                continue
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
            os.makedirs(os.path.join(output_folder, sub), exist_ok=True)
            with open(output_folder_path, "w") as f:
                for i in document:
                    f.write(i + "\n")

            print(apk_path +"解析成功")