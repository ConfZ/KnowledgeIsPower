package CheckComplete;

import java.io.File;

import ConstantVar.ConstantValue;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class CheckCommunityFileComplete {
	public static int k=0;
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		familyCheck();
		System.out.println(k);
	}
	public static void familyCheck(){
		k=0;
		ConstantValue.getVar();
		File file=new File(ConstantValue.FAMILIESDIRPATH_STRING);
		try{
			FileWriter fileWriter = new FileWriter("/home/QiuYu/b.txt", true);
			BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
			File year[] = file.listFiles();
//			for (int i = 0; i < year.length; i++) {
				//String yearString = year[i].getAbsolutePath() + "/";
			String yearString = "/home/QiuYu/dataset/Androzoo/2021/";
			File yearFile = new File(yearString);
			File family[] = yearFile.listFiles();
			for (int j = 0; j < family.length; j++) {
				String familyApktoolString=family[j].getAbsolutePath()+"/apktool/";
				File apktoolFile=new File(familyApktoolString);
				File apks[]=apktoolFile.listFiles();
				for(int t=0;t<apks.length;t++) {
					String apkPathString = apks[t].getAbsolutePath();
					//	String fgPathString=apkPathString+"/SICG/Community/Community_Result_fg.csv";
					String imPathString = apkPathString + "/SICG/Community/Community_Result_im.csv";
					String imComminityFilePath = apkPathString + "/SICG/Community/Community_Im/";
					//	String lpPathString=apkPathString+"/SICG/Community/Community_Result_lp.csv";
					//	String mlPathString=apkPathString+"/SICG/Community/Community_Result_ml.csv";
					try {
						//		File fg=new File(fgPathString);
						File im = new File(imPathString);
						//		File lp=new File(lpPathString);
						//		File ml=new File(mlPathString);
						File comFile = new File(imComminityFilePath);
						File comGexfs[] = comFile.listFiles();

						if (!im.exists() || (im.length()==0) || (!comFile.exists()) || (comGexfs.length == 0)) {
							System.out.println(apkPathString);
							bufferedWriter.write(apkPathString+"\n");
							k++;
						}

					} catch (Exception e) {
						// TODO: handle exception
						e.printStackTrace();
					}
				}

			}

			//}
			bufferedWriter.close();
			fileWriter.close();

		}catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}

	}
}
