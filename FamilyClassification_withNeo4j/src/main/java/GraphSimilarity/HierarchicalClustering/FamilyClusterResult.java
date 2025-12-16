package GraphSimilarity.HierarchicalClustering;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

import ConstantVar.ConstantValue;
import GraphSimilarity.CommunitySubGraph;
import GraphSimilarity.FamilySubGraphSet;
import GraphSimilarity.KMeans.ClusterKmeans;
import Util.Tool.DirDelete;
import Util.Tool.Neo4jExample;

/*
 *      输入为一个家族的根目录， 例如 ADRD/ , 以及社团划分算法的选择， 例如im  
 *      输出为在该家族目录 ADRD/FamilyInfo/Im/  目录下，Cluster文件夹中存放的都是 该家族在特定输入阈值下的代表性子图
 *      另外两个文件 
 *      ACMap.txt:    对应的是apkName   :     ClusterID
 *      CAMap.txt:    对应的是ClusterID   :     apkName#subgraphName
 * 
 */
public class FamilyClusterResult {
	public Map<String, List<String>> familySubGraphs = new HashMap<>();
	private ArrayList<Cluster> clusterList=new ArrayList<>();
	private ArrayList<CommunitySubGraph> significantSubGraphList=new ArrayList<>();
	private Set<String> apkNameSet=new HashSet<>();
	private String log="";

	public FamilyClusterResult(String familyDirPath, String type){
		long starttime=System.currentTimeMillis();
		iniClusterList(familyDirPath, type);
		iniSignificantGraphList();
		iniAPKNameSet(familyDirPath);
		
		String familyClusterPath=familyDirPath+"FamilyInfo/"+type+"--"+ConstantValue.getVar().minSupport+"/";
		writeResultInfo(familyClusterPath);
		neo4j(familyDirPath);
		long endtime=System.currentTimeMillis();
		long usetime=endtime-starttime;
		System.out.println("   using time: "+usetime);
	}
	public void writeResultInfo(String familyClusterPath){
		 File file=new File(familyClusterPath);
		 if(file.exists()){
			 DirDelete delete=new DirDelete();
			 delete.deleteDir(file);
		 }
		 file.mkdirs();
		 mvSignificantSubgraph(familyClusterPath+"Cluster/");
		 writeClusterAPKMap(familyClusterPath+"/CAmap.txt");
		 writeAPKClusterMap(familyClusterPath+"/ACmap.txt");
		 writeLogFile(familyClusterPath+"/log.txt");
	}
	public void iniAPKNameSet(String familyDirPath){
		File file=new File(familyDirPath+"apktool/");
		File apks[]=file.listFiles();
		for(int i=0;i<apks.length;i++){
			String name=apks[i].getAbsolutePath()+"/";
			apkNameSet.add(name);
		}
	}
	public void iniClusterList(String familyDirPath, String type){
		long starttime=System.currentTimeMillis();
		int k=-1;
		File file=new File(familyDirPath+"apktool/");
		File apks[]=file.listFiles();
		k=apks.length;
		FamilySubGraphSet familySubGraphSet=new FamilySubGraphSet(familyDirPath, type);
		long graphListTime=System.currentTimeMillis();
		/*
		 *     下面类采用层次聚类
		 */
//		ClusterMatrix clusterMatrix=new ClusterMatrix(familySubGraphSet.getSimMatrix(), 
//				familySubGraphSet.getGraphList(), k);
//		this.clusterList=clusterMatrix.getClusterList();
		/*
		 *      下面类采用Kmeans聚类
		 */
		ClusterKmeans clusterKmeans=new ClusterKmeans(familySubGraphSet.getGraphList(), k , familyDirPath);
		this.clusterList=clusterKmeans.getClusterList();
		
		long endtime=System.currentTimeMillis();
		long usetime=endtime-starttime;
		System.out.println("Finish analyzing clusters: "+ usetime+"ms");
		
		
		log +="Family Path: "+familyDirPath+"\n";
		log +="Family Size: "+k+"\n";
		log +="Community Detecion Algorithm: "+type+"\n";
		log +="Top Score Ratio: "+(1-ConstantValue.getVar().minTotalGraphScoreRatio)+"\n";
		log +="Min Score Threshold: "+ConstantValue.getVar().minTotalGraphScore+"\n";
		log +="Number of Effective Subgraphs: "+familySubGraphSet.getSubgraphSize()+"\n";
		log +="Min Similarity Threshold: "+ ConstantValue.getVar().minScoreSim+"\n";
		log +="Min Cluster Support: "+ConstantValue.getVar().minSupport+"\n";
		log +="Using time: "+usetime+"ms\n";
		log +="Cluster Infomation:\n";
//		log +=clusterMatrix.getClusterResult();
		log +=clusterKmeans.getClusterResult();
	}
	public void iniSignificantGraphList(){
		for(int i=0;i<clusterList.size();i++){
			CommunitySubGraph subGraph=new CommunitySubGraph();
			subGraph=clusterList.get(i).getSignificantSubgraph();
			significantSubGraphList.add(subGraph);
		}
	}
	public void mvSignificantSubgraph(String dstDir){
		 try {
			 File file=new File(dstDir);
			 // 如果目标文件夹存在，则先删除
			 if(file.exists()){
				 DirDelete delete=new DirDelete();
				 delete.deleteDir(file);
			 }
			 file.mkdirs();
			 
			for(int i=0;i<significantSubGraphList.size();i++){
				String srcFilePath=significantSubGraphList.get(i).getFilePath();
				String dstFilePath=dstDir+significantSubGraphList.get(i).getFileName();
				String cmd="cp "+srcFilePath+" "+dstFilePath;
				//System.out.println(cmd);
				exeCmd(cmd);
			}
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}
	public void writeAPKClusterMap(String ACFilePath){
		try {
			Map<String, ArrayList<String>> APKClusterIDMap=new HashMap<>();
			Iterator<String> iterator=apkNameSet.iterator();
			while(iterator.hasNext()){
				String apkName=iterator.next();
				ArrayList<String> tmpList=new ArrayList<>();
				APKClusterIDMap.put(apkName, tmpList);
			}
			for(int i=0;i<clusterList.size();i++){
				Map<String, String> apkNameGraphMap=new HashMap<>();
				apkNameGraphMap=clusterList.get(i).getApkSubgraphNameMap();
				Iterator<String> mapIterator=apkNameGraphMap.keySet().iterator();
				while(mapIterator.hasNext()){
					String apkName=mapIterator.next();
					String idString=i+"#"+significantSubGraphList.get(i).getFileName();
					APKClusterIDMap.get(apkName).add(idString);
				}
			}
			// 写入文件
		 File file=new File(ACFilePath);
		 FileWriter fWriter=new FileWriter(file);
		 BufferedWriter bWriter=new BufferedWriter(fWriter);
		 String line="";
		 Iterator<String> nameIterator=APKClusterIDMap.keySet().iterator();
		 while(nameIterator.hasNext()){
			 String apkName=nameIterator.next();
			 ArrayList<String> clusterIDList=new ArrayList<>();
			 clusterIDList=APKClusterIDMap.get(apkName);
			 for(int i=0;i<clusterIDList.size();i++){
				 line = apkName+"#"+clusterIDList.get(i);
				 bWriter.write(line+"\n");
			 }
			 line ="\n";
			 bWriter.write(line);
		 }
		 bWriter.close();
		 fWriter.close();
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}
	public void writeClusterAPKMap(String CAFilePath){
		try {
			File file=new File(CAFilePath);
			FileWriter fWriter=new FileWriter(file);
			BufferedWriter bWriter=new BufferedWriter(fWriter);
			String line="";
			for(int i=0;i<clusterList.size();i++){
				line=clusterList.get(i).getSignificantSubgraph().getFileName()+"\n";
				bWriter.write(line);
				Map<String, String> apkSubgraphNameMap=new HashMap<>();
				apkSubgraphNameMap=clusterList.get(i).getApkSubgraphNameMap();
				Iterator<String> iterator=apkSubgraphNameMap.keySet().iterator();
				while(iterator.hasNext()){
					String apkName=iterator.next();
					String filePath=apkSubgraphNameMap.get(apkName);
					line=i+":	"+apkName+"#"+filePath+"\n";
					bWriter.write(line);
				}
				line="\n";
				bWriter.write(line);
			}
			bWriter.close();
			fWriter.close();
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
		
	}
	public void writeLogFile(String logFilePath){
		try {
			File logFile=new File(logFilePath);
			FileWriter fWriter=new FileWriter(logFile);
			BufferedWriter bWriter=new BufferedWriter(fWriter);
			bWriter.write(log);
			bWriter.close();
			fWriter.close();
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}
	public  void exeCmd(String cmd){
		Runtime rnRuntime=Runtime.getRuntime();
		String outInfo="";
		try {
			Process process=rnRuntime.exec(cmd);
			InputStream in = ( process).getErrorStream();//得到错误信息输出。
			BufferedReader br = new BufferedReader(new InputStreamReader(in));
			String line = "";
			while ( (line = br.readLine())!= null) {
				outInfo = outInfo + line + "\n";
			} 
			//System.out.println(outInfo);
		}
			catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}

	}

	public void neo4j(String familyDirPath){
		Neo4jExample example = new Neo4jExample("neo4j+s://6a550b35.databases.neo4j.io", "neo4j", "xrtvwAXZGYPMsftfrxLtE5mHeHp3QS_74TD-_pez2WU");
		List<String> CList = new ArrayList<>();
		for(int i = 0; i < significantSubGraphList.size(); i++) {
			CList.add(significantSubGraphList.get(i).getFileName());  //0.027--0.326--10.gexf fregraph名称
		}
		familyDirPath = familyDirPath.substring(0, familyDirPath.length() - 1);
		int k=familyDirPath.lastIndexOf("/");
		String familyname = familyDirPath.substring(k+1);
		this.familySubGraphs.put(familyname,CList);
		example.createFamilyGraph(familySubGraphs);
		example.close();
	}

}
