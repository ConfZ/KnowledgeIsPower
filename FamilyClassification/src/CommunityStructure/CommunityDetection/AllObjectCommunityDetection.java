package CommunityStructure.CommunityDetection;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;

import ConstantVar.ConstantValue;
import Util.Tool.DirDelete;

public class AllObjectCommunityDetection {
		public ArrayList<Double> comTimeList=new ArrayList<>();
		//public String filePath="/home/QiuYu/dataset/malware-genome/jResult/time/funcTime.txt";
		public AllObjectCommunityDetection(){
			GenerateAllCommunity();
			
		//	writeFile(filePath);
		}
		public void writeFile(String filePath, String line){
			try {
				File file=new File(filePath);
				FileWriter fileWriter=new FileWriter(file, true);
				BufferedWriter bWriter=new BufferedWriter(fileWriter);
//				for(int i=0;i<comTimeList.size();i++){
//					bWriter.write(comTimeList.get(i)+","+"\n");
//				}
				bWriter.write(line+"\n");
				bWriter.close();
				fileWriter.close();
			} catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
			}
		}
		public void GenerateAllCommunity(){
			ConstantValue.getVar();
			String dataDirPathString=ConstantValue.FAMILIESDIRPATH_STRING;
			File file=new File(dataDirPathString);
			File year[] = file.listFiles();
			for (int i = 0; i < year.length; i++) {
				String yearString = year[i].getAbsolutePath() + "/";
				File yearFile = new File(yearString);
				File family[] = yearFile.listFiles();
				for (int j = 0; j < family.length; j++) {
					//	if(family[i].getAbsolutePath().contains("fakeinst")){
					String apkFilePathString = family[j].getAbsolutePath() + "/apktool/";
					String weightScoreFilePath = family[j].getAbsolutePath() + "/FamilyInfo/MethodWeight.txt";

					//String weightScoreFilePath="/home/fan/lab/Family/extend/train/droidkungfu/FamilyInfo/MethodWeight.txt";
					File apktoolFile = new File(apkFilePathString);
					File apks[] = apktoolFile.listFiles();
					for (int t = 0; t < apks.length; t++) {
						//	if(apks[j].getName().contains("0a1b0cc8b30533f5919223a371a04590.apk")){
						String inputFilePath = apks[t].getAbsolutePath() + "/";
						String imPathString = inputFilePath + "SICG/Community/Community_Result_im.csv";
						String imComminityFilePath = inputFilePath + "SICG/Community/Community_Im/";
						File im = new File(imPathString);
						File comFile = new File(imComminityFilePath);
						File comGexfs[] = comFile.listFiles();
						if (im.exists() && comFile.exists()){
							if((im.length()!=0)&& (comGexfs.length != 0)){
								continue;
							}
							else{
								DirDelete delete=new DirDelete();
								delete.deleteDir(new File(inputFilePath+"SICG/Community/"));
							}
						}

						System.out.println("Year: 2021"+" FamilyNum: " + j + "  APKNum: " + t + "      " + inputFilePath);
						long startTime = System.currentTimeMillis();
						OneObjectCommunityDetection oneObjectCommunityDetection = new OneObjectCommunityDetection(inputFilePath, weightScoreFilePath);
						long endTime = System.currentTimeMillis();
						long useTime = endTime - startTime;
						comTimeList.add(Double.valueOf(useTime));

						//String timeDouble=String.valueOf(useTime);
						//writeFile(filePath, timeDouble);
						//		}
					}
				}
				//	}
			}
		}
}
