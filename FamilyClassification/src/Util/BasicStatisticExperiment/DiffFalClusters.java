package Util.BasicStatisticExperiment;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import GraphSimilarity.FamilySubGraphSet;
import CandicateFamily.FamilyWeightScore;
import ConstantVar.ConstantValue;
import GraphSimilarity.CommunitySubGraph;
import GraphSimilarity.HierarchicalClustering.Cluster;
import GraphSimilarity.KMeans.ClusterKmeans;

public class DiffFalClusters {
    public static ArrayList<Cluster> clusterList1=new ArrayList<>();
    public static ArrayList<Cluster> clusterList2=new ArrayList<>();
    public static ArrayList<CommunitySubGraph> graphList=new ArrayList<>();
    public static Map<String, Double> simMap=new HashMap<>();

    public static String result="";

    public static void main(String[] args) {
        // TODO Auto-generated method stub
        File dataFile = new File(ConstantValue.getVar().FAMILIESDIRPATH_STRING);
        File year[] = dataFile.listFiles();
        for (int i = 0; i < year.length; i++) {
            String yearString = year[i].getAbsolutePath() + "/";
            File yearFile = new File(yearString);
            File fals[] = yearFile.listFiles();
            int srck = fals.length;
            for (int j = 0; j < fals.length; j++) {
                String tmpFamily = fals[j].getAbsolutePath();
                oneFalToAll_otherYear(tmpFamily,yearFile, srck);
                System.out.println("Finish: " + year[i].getName() + " " + fals[j].getName());
            }
        }
        //showSimMap();
        System.out.println();
        System.out.print(result);
    }
    public static void oneFalToAll_otherYear(String familyDir,File yearS, int k){
        int srck = -1;
        int dstk = -1;
        srck = k;
        String srcSigDir = familyDir;
        String srcyear = yearS.getName();
        File dataFile=new File(ConstantValue.getVar().FAMILIESDIRPATH_STRING);
        File year[]=dataFile.listFiles();
        String content="";
        for (int i = 0; i < year.length; i++) {
            String yearString = year[i].getAbsolutePath() + "/";
            File yearFile = new File(yearString);
            String dstyear = yearFile.getName();
            if (!srcyear.equals(dstyear)) {
                File fals[] = yearFile.listFiles();
                dstk = fals.length;
                for (int j = 0; j < fals.length; j++) {
                    String dstSigDir = fals[j].getAbsolutePath();
                    simCluster(srcSigDir, srck, dstSigDir, dstk);
                }
            }
        }
    }
    public static void simCluster(String srcfamilyDirPath, int srck, String dstfamilyDirPath, int dstk){
        String type = "Im";
        int k = srcfamilyDirPath.lastIndexOf("/");
        String srcfamilyName = srcfamilyDirPath.substring(k+1);
        String yearString=srcfamilyDirPath.substring(0,k);
        k=yearString.lastIndexOf("/");
        String srcyearName=yearString.substring(k+1);

        k = dstfamilyDirPath.lastIndexOf("/");
        String dstfamilyName = dstfamilyDirPath.substring(k+1);
        yearString=dstfamilyDirPath.substring(0,k);
        k=yearString.lastIndexOf("/");
        String dstyearName=yearString.substring(k+1);

        FamilySubGraphSet srcfamilySubGraphSet = new FamilySubGraphSet(srcfamilyDirPath + "/", type);
        FamilySubGraphSet dstfamilySubGraphSet = new FamilySubGraphSet(dstfamilyDirPath + "/", type);
        //familySubGraphSet.getGraphList(), k , familyDirPath
        ClusterKmeans clusterKmeans1=new ClusterKmeans(srcfamilySubGraphSet.getGraphList(), srck , srcfamilyDirPath + "/");
        ClusterKmeans clusterKmeans2=new ClusterKmeans(dstfamilySubGraphSet.getGraphList(), dstk , dstfamilyDirPath + "/");
        FamilyWeightScore srcWeightScore = new FamilyWeightScore(srcfamilyDirPath + "/"+"FamilyInfo/MethodWeight.txt");
        FamilyWeightScore dstWeightScore = new FamilyWeightScore(dstfamilyDirPath + "/"+"FamilyInfo/MethodWeight.txt");
        clusterList1 = clusterKmeans1.getClusterList();
        clusterList2 = clusterKmeans2.getClusterList();
        for(int i=0;i<clusterList1.size();i++){
            Cluster cluster1=clusterList1.get(i);
            ArrayList<CommunitySubGraph> clusterGraphList1 = cluster1.getClusterGraphList();
            for(int j=0;j<clusterList2.size();j++){
                Cluster cluster2=clusterList2.get(j);
                ArrayList<CommunitySubGraph> clusterGraphList2 = cluster2.getClusterGraphList();
                double sim=cluster1.getAverageSimForOneCluster(clusterGraphList1, clusterGraphList2,srcWeightScore, dstWeightScore);
                //sim怎样输出？
                result += srcyearName+"_"+srcfamilyName+":"+cluster1.getSignificantSubgraph().getFileName()+"---"+dstyearName+"_"+dstfamilyName+":"+cluster2.getSignificantSubgraph().getFileName()+" # "+sim+"\n";
            }
        }
        result += "\n";
    }
    public static void writeResultFileToOneFal(String writeFilePath, String content){
        try {
            File logFile=new File(writeFilePath);
            FileWriter fWriter=new FileWriter(logFile);
            BufferedWriter bWriter=new BufferedWriter(fWriter);
            bWriter.write(content);
            bWriter.close();
            fWriter.close();
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
        }
    }
}
