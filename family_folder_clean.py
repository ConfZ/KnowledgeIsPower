import os
import shutil

# 指定你的文件夹路径
folder_path = 'C:\\Users\\86188\\PycharmProjects\\Knowledge is Power\\malware_family_with_time\\2021'

# 获取文件夹下的所有子文件夹
subfolders = [os.path.join(folder_path, subfolder) for subfolder in os.listdir(folder_path) if os.path.isdir(os.path.join(folder_path, subfolder))]

# 遍历每个子文件夹
for subfolder in subfolders:
    # 获取子文件夹中的所有文件
    files = os.listdir(subfolder)
    # 如果子文件夹中只有一个文件
    if len(files) == 1:
        # 删除整个子文件夹
        shutil.rmtree(subfolder)