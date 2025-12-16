# README

### Data Process

./sensitive_2011-2021是Androzoo数据集经过特征提取后得到的每个APK的txt文件

./features.p是158个特征（permissions+API calls)

./sample_feature_matrix_within_a_year_new 是Androzoo数据集与特征序列的TF-IDF矩阵 (以./new/为准)

./feature_extract中是3个feature_extractor,根据158个特征从初始APKs中提取出包含特征的语句，存储在txt文件中

./malware_family_with_time 中是根据一条得到的txt文件经过年份（2011-2021）和malware family 的二级分类

./dataset 中是Androzoo的APKs和特征序列的TF-IDF矩阵(即文章中的sample-level vectors)，用于Traceability Analysis of Malware中的深度学习算法。

./family_timeline中是不同年份之间malware family的cosine distance, 用于构建大概的malware family knowledge graph on the timeline

./family_features_2011_2021是Androzoo的malware familiers和特征序列的TF-IDF矩阵(即文章中的family-level vectors).

还有其他的.py数据处理代码

### Traceability Analysis of Malware

./HFT-CNN 是这一部分的代码，参考源代码是./HFT-CNN/HFT-CNN.zip，参考模型HFT

代码结果在./HFT-CNN/CNN/RESULT中

###  Traceability Explanation of Behaviors

./FamilyClassification  数据集在服务器中，IDEA需修改配置环境为Run on SSH  java9.0

./FamilyClassification_withNeo4j  是在./FamilyClassification加上Neo4j可视化的代码，需要配置自己的neo4j后修改变量值。

参考文章Ming Fan, Jun Liu, Xiapu Luo, Kai Chen, Zhenzhou Tian, Qinghua Zheng, and Ting Liu. 2018. Android malware familial classification and representative sample selection via frequent subgraph analysis. *IEEE Transactions on Information* *Forensics and Security (TIFS)* 13, 8 (2018), 1890–1905.

### Project Paper

./KG_for_malware_evolution___ICSE24.pdf
