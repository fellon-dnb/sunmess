package com.sanya.android;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {
    private static ChatClient client;
    public static ChatClient getClient() {
        return client;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        client = new ChatClient("10.0.2.2", 12345, "AndroidUser",
                msg -> {
                    if (msg != null) {
                        runOnUiThread(() -> {
                            Fragment f = getSupportFragmentManager().findFragmentByTag("f0");
                            if (f instanceof ChatFragment fragment) {
                                fragment.appendMessage(msg.toString());
                            }
                        });
                    }
                },
                err -> runOnUiThread(() ->
                        Toast.makeText(this, err, Toast.LENGTH_SHORT).show())
        );
        client.connect();
        ViewPager2 viewPager = findViewById(R.id.viewPager);
        TabLayout tabLayout = findViewById(R.id.tabLayout);

        viewPager.setAdapter(new PagerAdapter(this));
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0: tab.setText("Чат"); break;
                        case 1: tab.setText("Пользователи"); break;
                        case 2: tab.setText("Файлы"); break;
                        case 3: tab.setText("Голос"); break;
                    }
                }).attach();
    }

    private static class PagerAdapter extends FragmentStateAdapter {
        PagerAdapter(@NonNull AppCompatActivity fa) { super(fa); }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0: return new ChatFragment();
                case 1: return new UsersFragment();
                case 2: return new FilesFragment();
                case 3: return new VoiceFragment();
                default: return new ChatFragment();
            }
        }
        private static ChatClient client;


        @Override
        public int getItemCount() { return 4; }
    }
}
