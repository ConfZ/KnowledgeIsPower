package Util.BasicStatisticExperiment;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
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
	public static Map<String, String> relationships = new HashMap<>();
	public static Map<String, Integer> simMap=new HashMap<>();
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		File dataFile=new File(ConstantValue.getVar().FAMILIESDIRPATH_STRING);
		File fals[]=dataFile.listFiles();
		for(int i=0;i<fals.length;i++){
			String tmpFamily=fals[i].getAbsolutePath()+"/";
			oneFalToAll(tmpFamily);
			System.out.println("Finish: "+fals[i].getName());
		}
		showSimMap();
	}
   public static void oneFalToAll(String familyDir){
	   try {
		   String type="Im--0.5";
		   String srcSigDir=familyDir+"FamilyInfo/"+type+"/";
		   File srcFile=new File(familyDir);
		   String srcName=srcFile.getName();
		   File dataFile=new File(ConstantValue.getVar().FAMILIESDIRPATH_STRING);
		   File fals[]=dataFile.listFiles();
		   String content="";
		   sigsubgraphInOneFal srcFal=new sigsubgraphInOneFal(srcSigDir);
		   for(int i=0;i<fals.length;i++){
			   String dstName=fals[i].getName();
			   if(!srcName.equals(dstName)){
				   String dstSigDir=fals[i].getAbsolutePath()+"/FamilyInfo/"+type+"/";
				   sigsubgraphInOneFal dstFal=new sigsubgraphInOneFal(dstSigDir);
				   sigsubgraphFalSimilarity similarity=new sigsubgraphFalSimilarity(srcFal, dstFal);
				   int k=similarity.getSimGraphNum();
				   String simString=similarity.getSrcFalName()+"---"+similarity.getDstFalName();
				   //neo4j(similarity.getSrcFalName(),similarity.getDstFalName());
				   if(k>0){
					   simMap.put(simString, k);
				   }
				   content +=similarity.getLog();
			   }
		   }
		   String writeStringPath=srcSigDir+"familyDiff.txt";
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
//   public static void neo4j(String src,String dst){
//	   Neo4jExample example = new Neo4jExample("neo4j+s://6a550b35.databases.neo4j.io", "neo4j", "xrtvwAXZGYPMsftfrxLtE5mHeHp3QS_74TD-_pez2WU");
//	   relationships.put(src,dst);
//	   example.createRelationships(relationships);
//	   example.close();
//   }

}
