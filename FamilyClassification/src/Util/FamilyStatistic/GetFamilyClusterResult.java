package Util.FamilyStatistic;

import java.io.File;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import ConstantVar.ConstantValue;
import GraphSimilarity.HierarchicalClustering.FamilyClusterResult;
import Util.BasicStatisticExperiment.GenerateTrainFile;

/*
 *       给每一个家族分析其聚类结果，
 *       函数OneFamilyClusterResult生成一个家族的子图聚类结果
 */
public class GetFamilyClusterResult {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Set<Double> supportSetInt=new HashSet<>();
//		supportSetInt.add(0.1D);
//		supportSetInt.add(0.2D);
//		supportSetInt.add(0.3D);
		supportSetInt.add(0.4D);		
		supportSetInt.add(0.5D);		
		supportSetInt.add(0.6D);		
		supportSetInt.add(0.7D);  
		supportSetInt.add(0.8D);	
		supportSetInt.add(0.9D);	
		Iterator<Double> iterator=supportSetInt.iterator();
		while(iterator.hasNext()){
			double sur=iterator.next();
			System.out.println(sur);
			oneSupportType(sur);
		}
	}
	public static void oneSupportType(double support){
		ConstantValue.getVar().minSupport=support;
		System.out.println("Start supprot :"+ConstantValue.getVar().minSupport+"********************************************");
		File dataFile=new File(ConstantValue.getVar().FAMILIESDIRPATH_STRING);
		File year[]=dataFile.listFiles();
		for (int i = 0; i < year.length; i++) {
			String yearString = year[i].getAbsolutePath() + "/";
			File yearFile = new File(yearString);
			File family[] = yearFile.listFiles();
			for (int j = 0; j < family.length; j++) {
				//    	if(family[i].getName().contains("dowgin")){
				System.out.println("**************************Start Year 2021"+" Family " + j + ":" + family[j].getName() + " ************************");
				String familyDir = family[j].getAbsolutePath() + "/";
				String type = "Im";
				OneFamilyClusterResult(familyDir, type);
				ConstantValue.getVar().iniValue();
				System.out.println("**************************Finish Year 2021"+" Family " + j +":" + family[j].getName() + " ************************");
				//	   	}
			}
		}
	    System.out.println("Finish supprot :"+ConstantValue.getVar().minSupport+"********************************************");
	}


	public static void OneFamilyClusterResult(String familyDirPath, String type){
		String familyClusterPath=familyDirPath+"FamilyInfo/"+type+"--"+ConstantValue.getVar().minSupport+"/";
		File file=new File(familyClusterPath);
		File clusterDir = new File(familyClusterPath + "Cluster/");
		File caMapFile = new File(familyClusterPath + "/CAmap.txt");
		File acMapFile = new File(familyClusterPath + "/ACmap.txt");
		File logFile = new File(familyClusterPath + "/log.txt");
		if (clusterDir.exists() && clusterDir.list().length > 0 &&
				caMapFile.exists() && caMapFile.length() > 0 &&
				acMapFile.exists() && acMapFile.length() > 0 &&
				logFile.exists() && logFile.length() > 0) {
			// 如果文件夹和文件都存在且不为空，那么跳过
			return;
		}
		FamilyClusterResult clusterResult=new FamilyClusterResult(familyDirPath, type);
	}

	public static void MultiFamilyClusterResult(String familyDirPath, String type){
		FamilyClusterResult clusterResult=new FamilyClusterResult(familyDirPath, type);
	}
}
