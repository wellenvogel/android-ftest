package de.wellenvogel.readid;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.ui.AppBarConfiguration;
import de.wellenvogel.readid.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;
    private ActivityMainBinding binding;

    private static final TestAction[] actions={
            new FsAction(),
            new BatAction()
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        /*
        <Button
            android:id="@+id/runButton"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Run" />
         */
        LinearLayout btframe=findViewById(R.id.btlist);
        TextView result=findViewById(R.id.textView);
        for (TestAction action:actions){
            Button btnTag = new Button(this);
            btnTag.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            btnTag.setText(action.title);
            btnTag.setOnClickListener(v -> {
                StringBuilder rs=new StringBuilder();
                rs.append("****").append(action.title).append("****\n");
                action.action(this,rs);
                result.setText(rs.toString());
            });

            //add button to the layout
            btframe.addView(btnTag);
        }
    }


}