package APKData.SmaliGraph;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import APKData.APKTool;
import APKData.ReduceGraph.ReduceGraph;
import Util.Tool.DirDelete;

/*
 *     最外层封装类，输入为一个apk文件路径，输出为一个文件夹，文件夹内是apk文件的
 *     反编译文件，并且新建一个子文件夹 SICG，内部包含
 *     SICG-source.gexf   完整的函数调用关系图
 *     SICG-reduce.gexf　约减的函数调用关系图
 *     SICG-reduce.dot    约减的函数调用关系图的dot存储格式
 *     source.txt　敏感源节点列表
 *     sink.txt　敏感目的节点列表
 *     Information.txt	该文件的基本相关信息，包括文件名，smali文件数目，节点个数，节点边数，敏感源节点个数，敏感目的节点个数
 *
 */
public class SICG {
	private Boolean flag1 = false;
	private Boolean flag2 = false;
	private MethodGraph graph;
	private MethodGraph reduceGraph;
	private String apkFileString;
	private String outFileString;
	private String writeFileString;
	public SICG(String inAPKFileString, String outFileString){
		this.apkFileString=inAPKFileString;
		this.outFileString=outFileString;
		apktool();
		if (!this.flag1) {
 			iniGraph();
			newSICGFile();
			deleteFilesIfGraphEmpty();
			if(this.flag2){
				return;
			}
			writeInformationTXT();
			writeSourceTXT();
			writeSinkTXT();
			writeSourceGraphGexf();
			writeReducedGraphGexf();
			writeGraphDotFile();
			deleteMoreFile();
		}

	}
	/*
	 *   删除多余的文件，如反编译后的源码文件夹以及资源文件夹
	 */
	public void deleteMoreFile(){
		File outfile=new File(outFileString);
		File files[]=outfile.listFiles();
		for(int i=0;i<files.length;i++){
			String name=files[i].getAbsolutePath();
			if((!name.contains("SICG"))&&(!name.contains("AndroidManifest.xml"))){
				DirDelete delete=new DirDelete();
				delete.deleteDir(files[i]);
			}
		}
		String InformationString=this.writeFileString+"Information.txt";
		String SinkString=this.writeFileString+"Source.txt";
		String SourceString=this.writeFileString+"Sink.txt";
		if (isFileEmpty(new File(InformationString))|| isFileEmpty(new File(SinkString)) || isFileEmpty(new File(SourceString))) {
			DirDelete delete=new DirDelete();
			delete.deleteDir(new File(outFileString));
			File apkFile = new File(this.apkFileString);
			apkFile.delete();
		}
	}
	public void apktool(){
		File sicgDir = new File(outFileString+"/SICG/");
		File sourceFile = new File(sicgDir.getAbsolutePath()+"/"+"Source.txt");
		File sinkFile = new File(sicgDir.getAbsolutePath()+"/"+"Sink.txt");
		File informationFile = new File(sicgDir.getAbsolutePath()+"/"+"Information.txt");
		if (sicgDir.exists()) {
			if (isFileEmpty(sourceFile) || isFileEmpty(sinkFile) || isFileEmpty(informationFile)) {
				DirDelete delete=new DirDelete();
				delete.deleteDir(new File(outFileString));
			}
			else{
				this.flag1 = true;
				return;
			}
		}
		APKTool apkTool=new APKTool(apkFileString, outFileString);
	}   //outFileString=/apktool/saksheuwej.apk/
	public void iniGraph(){
		File file=new File(outFileString);
		MethodGraph graph=new MethodGraph(file);
		this.graph=new MethodGraph();
		this.graph=graph;
	}
	public void deleteFilesIfGraphEmpty() {
		if (this.graph.getSmaliClassList().size() == 0) {
			try {
				// 删除apkFileString文件
				File apkFile = new File(this.apkFileString);
				if (apkFile.exists()) {
					apkFile.delete();
				}

				// 删除outFileString文件夹
				File outFile = new File(this.outFileString);
				if (outFile.exists()) {
					DirDelete delete=new DirDelete();
					delete.deleteDir(outFile);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			this.flag2=true;
		}

	}
	public void newSICGFile(){
		try {
			File file=new File(outFileString+"/SICG/");
			file.mkdir();
			this.writeFileString=outFileString+"/SICG/";
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}
	public void writeInformationTXT(){
		String writeString=this.writeFileString+"Information.txt";
		try {
			File  file=new File(writeString);
			FileWriter fWriter=new FileWriter(file);
			BufferedWriter bWriter=new BufferedWriter(fWriter);
			String lineString= this.graph.getGraphInformation();
			bWriter.write(lineString);
			bWriter.close();
			fWriter.close();
			System.out.println("Finish writing Information.txt");
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}
	public void writeSourceTXT(){
		String writeString=this.writeFileString+"Source.txt";
		try {
			File  file=new File(writeString);
			FileWriter fWriter=new FileWriter(file);
			BufferedWriter bWriter=new BufferedWriter(fWriter);
			String lineString="";
			Set<MethodNode> sourceNodes=new HashSet<>();
			sourceNodes=this.graph.getSourceNodeSet();
			if(sourceNodes.size()==0){
				System.out.println("No Source Nodes!!!");
			}
			Iterator<MethodNode> sourceIterator=sourceNodes.iterator();
			while(sourceIterator.hasNext()){
				MethodNode node=sourceIterator.next();
				String nameString=node.getNodeLabelString();
				String categoryString=node.getNodeCategoryString();
				lineString += nameString +","+categoryString+"\n";
			}
			bWriter.write(lineString);
			bWriter.close();
			fWriter.close();
			System.out.println("Finish writing Source.txt");
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}
	public void writeSinkTXT(){
		String writeString=this.writeFileString+"Sink.txt";
		try {
			File  file=new File(writeString);
			FileWriter fWriter=new FileWriter(file);
			BufferedWriter bWriter=new BufferedWriter(fWriter);
			String lineString="";
			Set<MethodNode> sinkNodes=new HashSet<>();
			sinkNodes=this.graph.getSinkNodeSet();
			if(sinkNodes.size()==0){
				System.out.println("No Source Nodes!!!");
			}
			Iterator<MethodNode> sinkIterator=sinkNodes.iterator();
			while(sinkIterator.hasNext()){
				MethodNode node=sinkIterator.next();
				String nameString=node.getNodeLabelString();
				String categoryString=node.getNodeCategoryString();
				lineString += nameString +","+categoryString+"\n";
			}
			bWriter.write(lineString);
			bWriter.close();
			fWriter.close();
			System.out.println("Finish writing Sink.txt");
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}
	public void writeSourceGraphGexf(){
		String writeString=this.writeFileString+"SourceGraph.gexf";
		GraphToGexf graphToGexf=new GraphToGexf(this.graph, writeString);
		System.out.println("Finish writing SourceGraph.gexf");
	}
	public void writeReducedGraphGexf(){
		String writeString=this.writeFileString+"ReducedGraph.gexf";
		ReduceGraph reduceGraph=new ReduceGraph(this.graph);
		GraphToGexf graphToGexf=new GraphToGexf(reduceGraph.getReduceGraph(), writeString);
		System.out.println("Finish writing ReducedGraph.gexf");
		this.reduceGraph=new MethodGraph();
		this.reduceGraph=reduceGraph.getReduceGraph();
	}
	public void writeGraphDotFile(){
		String writeString=this.writeFileString+"ReducedGraph.dot";
		GraphToDot graphToDot=new GraphToDot(this.reduceGraph, writeString);
		System.out.println("Finish writing ReducedGraph.dot");
	}

	private boolean isFileEmpty(File file) {
		return file.exists() && file.length() == 0;
	}

}