package Util.BasicStatisticExperiment;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import ConstantVar.ConstantValue;
import SubgraphsInDifferentFamily.sigsubgraphFalSimilarity;
import SubgraphsInDifferentFamily.sigsubgraphInOneFal;

/*
 *     计算不同家族之间显著性子图的相似性，对于每一个家族计算其分别与其它家族显著性子图的相似性
 *     并将结果存储在其Im--0.5/familyDiff中
 * 
 */
public class DiffFalSiggraph {

	public static Map<String, Integer> simMap=new HashMap<>();
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		File dataFile=new File(ConstantValue.getVar().FAMILIESDIRPATH_STRING);
		File year[]=dataFile.listFiles();
		for (int i = 0; i < year.length; i++) {
			String yearString = year[i].getAbsolutePath() + "/";
			File yearFile = new File(yearString);
			File fals[] = yearFile.listFiles();
			for (int j = 0; j < fals.length; j++) {
				String tmpFamily = fals[j].getAbsolutePath() + "/";
				oneFalToAll(tmpFamily,yearFile);
				System.out.println("Finish: " + year[i].getName()+" "+ fals[j].getName());
			}
		}
		showSimMap();
	}
   public static void oneFalToAll(String familyDir,File yearS){
	   try {
		   String type="Im--0.5";
		   String srcSigDir=familyDir+"FamilyInfo/"+type+"/";
		   File file = new File(srcSigDir + "familyDiff.txt");
		   if(file.exists() && file.length() > 0) {
			   return;
		   }// familyDiff.txt得重置

//		   File srcFile=new File(familyDir);
//		   String srcName=srcFile.getName();
		   String srcyear = yearS.getName();
		   File dataFile=new File(ConstantValue.getVar().FAMILIESDIRPATH_STRING);
		   sigsubgraphInOneFal srcFal = new sigsubgraphInOneFal(srcSigDir);
		   File year[]=dataFile.listFiles();
		   String content="";
		   for (int i = 0; i < year.length; i++) {
			   String yearString = year[i].getAbsolutePath() + "/";
			   File yearFile = new File(yearString);
			   String dstyear = yearFile.getName();
			   if (!srcyear.equals(dstyear)) {
				   File fals[] = yearFile.listFiles();
				   for (int j = 0; j < fals.length; j++) {
					   String dstSigDir = fals[j].getAbsolutePath() + "/FamilyInfo/" + type + "/";
					   sigsubgraphInOneFal dstFal = new sigsubgraphInOneFal(dstSigDir);
					   sigsubgraphFalSimilarity similarity = new sigsubgraphFalSimilarity(srcFal, dstFal);
					   int k = similarity.getSimGraphNum();
					   String simString = similarity.getSrcYearName()+"_"+similarity.getSrcFalName() + "---" + similarity.getDstYearName()+"_"+similarity.getDstFalName();
					   if (k > 0) {
						   simMap.put(simString, k);
					   }
					   content += similarity.getLog();
				   }
			   }

		   }
		   String writeStringPath = srcSigDir + "familyDiff.txt";
		   writeLogToOneFal(writeStringPath, content);
	} catch (Exception e) {
		// TODO: handle exception
		e.printStackTrace();
	}
	   
   }
   public static void writeLogToOneFal(String writeFilePath, String content){
	   try {
		File file=new File(writeFilePath);
		FileWriter fWriter=new FileWriter(file);
		BufferedWriter bWriter=new BufferedWriter(fWriter);
		bWriter.write(content);
		bWriter.close();
		fWriter.close();
	} catch (Exception e) {
		// TODO: handle exception
		e.printStackTrace();
	}
   }
   public static void showSimMap(){
	   Iterator<String> simIterator=simMap.keySet().iterator();
	   while(simIterator.hasNext()){
		   String simString=simIterator.next();
		   int k=simMap.get(simString);
		   System.out.println(simString+": "+k);
	   }
   }
}
