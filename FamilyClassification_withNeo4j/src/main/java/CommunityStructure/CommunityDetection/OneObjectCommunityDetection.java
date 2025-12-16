package CommunityStructure.CommunityDetection;

import java.io.File;

import CommunityStructure.GraphData.GenerateCommunitySubgraph;
import Util.Tool.DirDelete;

public class OneObjectCommunityDetection {
			private String inputAPKFilePath;
			private String weightScoreFilePath;
			
			public OneObjectCommunityDetection(String inputFilePath, String weightScoreFilePath){
				this.inputAPKFilePath=inputFilePath;
				this.weightScoreFilePath=weightScoreFilePath;
				/*
				 *    执行python文件
				 */
				/*
				 *   采用社团划分算法将原图划分成为若干个子图
				 */
				CommunityFinding communityFinding=new CommunityFinding(inputFilePath);
				/*
				 *   将划分结果存储到相应的文件夹中
				 */
				GenerateCommunitySubgraph generateCommunitySubgraph=new GenerateCommunitySubgraph(inputFilePath, weightScoreFilePath);
				/*
				 * 删除多余文件，保留Community_Im以及Community_Result_im.csv
				 */
				deleteMoreFile(inputFilePath);
			}
			public void deleteMoreFile(String inputFileString){
				File file=new File(inputFileString+"SICG/Community/");
				File subfile[]=file.listFiles();
				for(int i=0;i<subfile.length;i++){
					String filePath=subfile[i].getAbsolutePath();
					if(filePath.contains("Community_Im")||filePath.contains("Community_Result_im.csv")){
						
					}
					else{
						DirDelete delete=new DirDelete();
						delete.deleteDir(subfile[i]);
					}
				}
				
			}
	public static void main(String[] args) {
		String inputFilePath = "/home/QiuYu/dataset/GingerMaster/apktool/2e9b8a7a149fcb6bd2367ac36e98a904d4c5e482.apk/"; // 替换为实际的输入文件路径
		String weightScoreFilePath = "/home/QiuYu/dataset/GingerMaster/FamilyInfo/MethodWeight.txt"; // 替换为实际的权重分数文件路径

		OneObjectCommunityDetection oneObjectCommunityDetection = new OneObjectCommunityDetection(inputFilePath, weightScoreFilePath);
	}
}
