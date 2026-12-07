package com.app.chatapp.presentation.activity;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.NavGraph;
import androidx.navigation.fragment.NavHostFragment;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.authentication.domain.repository.AuthRepository;

public class AuthActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_auth);

        ChatApplication application = (ChatApplication) getApplication();
        AuthRepository authRepository = application.getAppComponent().authRepository();

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_auth);
        
        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            NavGraph navGraph = navController.getNavInflater().inflate(R.navigation.nav_auth);

            boolean onboardingCompleted = authRepository.isOnboardingCompleted();
            if (!onboardingCompleted) {
                navGraph.setStartDestination(R.id.onboardingFragment);
            } else {
                navGraph.setStartDestination(R.id.loginFragment);
            }
            navController.setGraph(navGraph);
        }
    }
}
