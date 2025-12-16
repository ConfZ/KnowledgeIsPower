import requests
import csv
import json
import os
def get_virustotal_report(api_key, MD5):
    url = f'https://www.virustotal.com/api/v3/files/{MD5}'
    headers = {
        "x-apikey": api_key,
        "accept": "application/json"
    }
    response = requests.get(url, headers=headers)
    return response.json()

# 使用方法
api_key = 'cffa2f1dc9dea6c5e55dc7f733172c0954663498e473864df6256d3fecf9cec6'
# sha256 = '5E90AC95015FEEF88F2B0B0420909438C356D454A87A6E8D8011195720B3F587'
# report = get_virustotal_report(api_key, sha256)

with open('C:\\Users\\86188\\PycharmProjects\\Knowledge_is_Power\\2021.csv', 'r') as csv_file:
    reader = csv.DictReader(csv_file)
    for row in reader:
        md5 = row['MD5']  # 请确保你的CSV文件中有一个名为'md5'的列
        json_file_path = f'C:/Users/86188/PycharmProjects/Knowledge_is_Power/AVClass Result/JSON/{md5}.json'

        # 检查是否已经存在一个同名的JSON文件
        if os.path.exists(json_file_path):
            print(f"Skipping file {json_file_path} because it already exists")
            continue

        report = get_virustotal_report(api_key, md5)

        # 将JSON数据保存到文件中
        with open(json_file_path, 'w') as json_file:
            json.dump(report, json_file)