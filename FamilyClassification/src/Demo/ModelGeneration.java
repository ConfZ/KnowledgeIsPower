package Demo;

import APKData.SmaliGraph.SICG;

import java.io.File;

public class ModelGeneration {
	//public static String inputFilePath="/home/fan/data/Family/demoTest/demo3/1e303d5a5787dd32045a22c85b068547.apk";
	public static String inputFilePath="";
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		// the input format of apk file is like:   a/b/c.apk
		int k=args.length;
		if(k==0){
			System.err.println("There is no argument!");
		}
		else{
			inputFilePath=args[0];
			construct(inputFilePath);
		}
		//construct(inputFilePath);

	}
	public static void construct(String inputFilePath){
		int k=inputFilePath.lastIndexOf("/");
		String outAPKFile=inputFilePath.substring(0,k)+"/apktool/";
		String apkName=inputFilePath.substring(k+1);
		File dirFile=new File(outAPKFile);
		if(!dirFile.exists()){
			dirFile.mkdir();
		}
		File outputFile=new File(dirFile.getAbsolutePath()+"/"+apkName);
		if(inputFilePath.endsWith(".apk")){
				long startTime=System.currentTimeMillis();
				SICG sicg=new SICG(inputFilePath, outputFile.getAbsolutePath());
				long endTime=System.currentTimeMillis();
				long useTime=endTime-startTime;
		}
	
	}

}
