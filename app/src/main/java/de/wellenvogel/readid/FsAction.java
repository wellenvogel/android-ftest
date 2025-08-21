package de.wellenvogel.readid;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;

import java.io.File;

public class FsAction extends TestAction{
    public FsAction(){
        title="FS";
    }
    private boolean deleteDirectory(File directoryToBeDeleted) {
        File[] allContents = directoryToBeDeleted.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                deleteDirectory(file);
            }
        }
        return directoryToBeDeleted.delete();
    }
    private void getState(Context ctx,File f,boolean external,StringBuilder rs){
        rs.append(f.getAbsolutePath()).append("\n");
        rs.append("STATE ");
        rs.append(external?"ext ":"int ");
        if (external) {
            rs.append(Environment.getExternalStorageState(f));
            if (Environment.isExternalStorageRemovable(f)) {
                rs.append(" REMOVABLE");
            }
            if (Environment.isExternalStorageEmulated(f)){
                rs.append(" EMULATED");
            }
        }
        rs.append("\n");
        rs.append("FILE ");
        rs.append(f.getFreeSpace()/1024).append("kb/");
        rs.append(f.getTotalSpace()/1024).append("kb\n");
        StatFs stat=new StatFs(f.getAbsolutePath());
        rs.append("STAT ");
        rs.append(stat.getAvailableBytes()/1024).append("kb/");
        rs.append(stat.getTotalBytes()/1024).append("kb\n");
        StorageManager manager=ctx.getSystemService(StorageManager.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                StorageVolume sv=manager.getStorageVolume(f);
                if (sv != null)
                    rs.append("SV ").append(sv.getDescription(ctx));
            } catch (Throwable e) {
                rs.append("SV: exception ").append(e);
            }
            rs.append("\n");
        }
    }
    static final String SDIR="xxtest";
    private void tryWrite(File f,StringBuilder rs){
        try{
            File sdir=new File(f,SDIR);
            if (sdir.exists()){
                if (sdir.isDirectory()){
                    rs.append("removing dir ").append(sdir).append("\n");
                    deleteDirectory(sdir);
                }
                else{
                    rs.append("removing file").append(sdir).append("\n");
                    deleteDirectory(sdir);
                }
            }
            rs.append("making directory ").append(sdir).append("\n");
            if (!sdir.mkdirs()){
                rs.append("unable to create ").append(sdir).append("\n");
            }
            else{
                deleteDirectory(sdir);
            }
        }catch (Throwable t){
            rs.append("Exception: ").append(t);
        }
    }
    @Override
    void action(Context ctx, StringBuilder rs) {
        for (File f: ctx.getExternalFilesDirs(null)){
            getState(ctx,f,true,rs);
            tryWrite(f,rs);
            rs.append("\n");
        }
        File f=ctx.getFilesDir();
        getState(ctx,f,false,rs);
        tryWrite(f,rs);
        rs.append("\n");
    }
}
