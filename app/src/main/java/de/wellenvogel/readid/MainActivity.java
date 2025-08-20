package de.wellenvogel.readid;

import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Environment;
import android.os.StatFs;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

import androidx.navigation.ui.AppBarConfiguration;
import de.wellenvogel.readid.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;
    private ActivityMainBinding binding;
    private boolean deleteDirectory(File directoryToBeDeleted) {
        File[] allContents = directoryToBeDeleted.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                deleteDirectory(file);
            }
        }
        return directoryToBeDeleted.delete();
    }
    private void getState(File f,boolean external,StringBuilder rs){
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
        StorageManager manager=getSystemService(StorageManager.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                StorageVolume sv=manager.getStorageVolume(f);
                if (sv != null)
                rs.append("SV ").append(sv.getDescription(this));
            } catch (Throwable e) {
                rs.append("SV: exception ").append(e);
            }
            rs.append("\n");
        }
    }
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
    static final String SDIR="xxtest";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Button run=findViewById(R.id.runButton);
        TextView result=findViewById(R.id.textView);
        run.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                StringBuilder rs=new StringBuilder();
                for (File f: getExternalFilesDirs(null)){
                    getState(f,true,rs);
                    tryWrite(f,rs);
                    rs.append("\n");
                }
                File f=getFilesDir();
                getState(f,false,rs);
                tryWrite(f,rs);
                rs.append("\n");
                result.setText(rs.toString());
            }
        });
    }


}