package GraphSimilarity.HierarchicalClustering;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

//import com.sun.org.apache.xml.internal.security.keys.content.RetrievalMethod;

import CandicateFamily.FamilyWeightScore;
import ConstantVar.ConstantValue;
import GraphSimilarity.CommunitySubGraph;
import GraphSimilarity.SubGraphSimilarity;

/*
 *      层次聚类中的一个簇，每一个元素是一个社团子图，
 *      并且包含一个apkName和社团子图subgraph的映射列表
 * 
 */
public class Cluster {
		private ArrayList<CommunitySubGraph> clusterGraphList=new ArrayList<>();
		private ArrayList<Integer> clusterIndexList=new ArrayList<>();
		private Map<String, String> apkSubgraphNameMap=new HashMap<>();
		private String index="";

		private ArrayList<CommunitySubGraph> clusterGraphList1=new ArrayList<>();

		private ArrayList<CommunitySubGraph> clusterGraphList2=new ArrayList<>();
		
		public Cluster(){
			
		}
		public void iniApkNameSet(){
			for(int i=0;i<clusterGraphList.size();i++){
				String path=clusterGraphList.get(i).getFilePath();
				 int k=path.indexOf("SICG");
				 String name=path.substring(0, k);
				 apkSubgraphNameMap.put(name, clusterGraphList.get(i).getFileName());
			}
		}
		public void addOneSubgraph(CommunitySubGraph subGraph){
			this.clusterGraphList.add(subGraph);
		}
		public void addOneIndex(int k){
			clusterIndexList.add(k);
		}
		public String getClusterInfo(){
			String info="";
			Iterator<String> iterator=apkSubgraphNameMap.keySet().iterator();
			while(iterator.hasNext()){
				String apkName=iterator.next();
				String graphName=apkSubgraphNameMap.get(apkName);
				info +="	"+apkName+": "+graphName+"\n";
			}
			return info;
		}
		public void mergeCluster(Cluster cluster){
			  for(int i=0;i<cluster.clusterGraphList.size();i++){
				  clusterGraphList.add(cluster.clusterGraphList.get(i));
				  clusterIndexList.add(cluster.clusterIndexList.get(i));
			  }
		}
		public ArrayList<CommunitySubGraph> getClusterGraphList() {
			return clusterGraphList;
		}
		public void setClusterGraphList(ArrayList<CommunitySubGraph> clusterGraphList) {
			this.clusterGraphList = clusterGraphList;
		}
		public ArrayList<Integer> getClusterIndexList() {
			return clusterIndexList;
		}
		public void setClusterIndexList(ArrayList<Integer> clusterIndexList) {
			this.clusterIndexList = clusterIndexList;
		}
		public String getIndex() {
			return index;
		}
		public void setIndex(String index) {
			this.index = index;
		}
		/*
		 *     获取该簇的代表性子图，选取方法为 子图集合中 分值最大的那一个
		 */
		public CommunitySubGraph getSignificantSubgraph(){
			CommunitySubGraph subGraph=new CommunitySubGraph();
			double tmp=0.0D;
			int index=-1;
			for(int i=0;i<clusterGraphList.size();i++){
				double score=clusterGraphList.get(i).getSensitiveScore();
				if(score>tmp){
					tmp=score;
					index=i;
				}
			}
			subGraph=clusterGraphList.get(index);
			return subGraph;
		}
		/*
		 *    在Kmeans算法中，计算新来的子图与该簇的相似性,取平均值
		 */
		public double getAverageSimForOneGraph(CommunitySubGraph subGraph, FamilyWeightScore weightScore){
			double sim=0.0D;
			for(int i=0;i<clusterGraphList.size();i++){
				double tmp=0.0D;
				double dstScore=subGraph.getSensitiveScore();
				double srcScore=clusterGraphList.get(i).getSensitiveScore();
				double result=getDivideScore(srcScore, dstScore);
				if(result>=ConstantValue.getVar().minScoreSim){
					SubGraphSimilarity subGraphSimilarity=new SubGraphSimilarity(clusterGraphList.get(i).getGraph(),
							subGraph.getGraph(), weightScore);
					tmp=subGraphSimilarity.getSimScore();
				}
				else{
					tmp=0.0D;
				}
				sim += tmp;
			}
			sim = sim/Double.valueOf(this.clusterGraphList.size());
			return sim;
		}
		public double getDivideScore(double srcScore, double dstScore){
			double result=0.0D;
			if(srcScore<=0.0D || dstScore <=0.0D){
				return result;
			}
			if(srcScore>=dstScore){
				result = dstScore/srcScore;
			}
			else{
				result = srcScore/dstScore;
			}
			return result;
		}
		public Map<String, String> getApkSubgraphNameMap() {
			return apkSubgraphNameMap;
		}
		public void setApkSubgraphNameMap(Map<String, String> apkSubgraphNameMap) {
			this.apkSubgraphNameMap = apkSubgraphNameMap;
		}
		public boolean containOneAPKName(String apkName){
			boolean contain=false;
			Iterator<String> iterator=apkSubgraphNameMap.keySet().iterator();
			while(iterator.hasNext()){
				String tmpName=iterator.next();
				if(tmpName.equals(apkName)){
					contain=true;
					return contain;
				}
			}
			return contain;
		}
		public double getAverageSimForOneCluster(ArrayList<CommunitySubGraph> clusterGraphList1,ArrayList<CommunitySubGraph> clusterGraphList2, FamilyWeightScore srcWeightScore, FamilyWeightScore dstWeightScore){
			this.clusterGraphList1=clusterGraphList1;
			this.clusterGraphList2=clusterGraphList2;
			double simAll=0.0D;
			for(int i=0;i<clusterGraphList1.size();i++){
				double sim=0.0D;
				double srcScore=clusterGraphList1.get(i).getSensitiveScore();
				for(int j=0;j<clusterGraphList2.size();j++){
					double tmp=0.0D;
					double dstScore=clusterGraphList2.get(j).getSensitiveScore();
					double result=getDivideScore(srcScore, dstScore);
					if(result>=ConstantValue.getVar().minScoreSim){
						SubGraphSimilarity srcSim=new SubGraphSimilarity(clusterGraphList1.get(i).getGraph(),
								clusterGraphList2.get(j).getGraph(), srcWeightScore);
						SubGraphSimilarity dstSim=new SubGraphSimilarity(clusterGraphList1.get(i).getGraph(),
								clusterGraphList2.get(j).getGraph(), dstWeightScore);
						if(srcSim.getSimScore() >= dstSim.getSimScore()){
							tmp=srcSim.getSimScore();
						}
						else{
							tmp=dstSim.getSimScore();
						}
					}
					else{
						tmp=0.0D;
					}
					sim += tmp;
				}
				sim = sim/Double.valueOf(this.clusterGraphList2.size());
				simAll = simAll+sim;
			}
			simAll = simAll/Double.valueOf(this.clusterGraphList1.size());
			return simAll;
		}
}
