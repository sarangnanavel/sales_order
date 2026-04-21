package com.cov.orderbooking.Activity.screen;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.bumptech.glide.Glide;
import com.cov.orderbooking.Model.LoginModel;
import com.cov.orderbooking.R;
import com.cov.orderbooking.Service.ApiService;
import com.cov.orderbooking.Service.ApiUtils;
import com.cov.orderbooking.ViewModel.AppViewModel;
import com.google.android.gms.auth.api.identity.BeginSignInRequest;
import com.google.android.gms.auth.api.identity.Identity;
import com.google.android.gms.auth.api.identity.SignInClient;
import com.google.android.gms.auth.api.identity.SignInCredential;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class LoginActivity extends AppCompatActivity {


    private Context context;
    TextView _tvSignIn;
    private TextInputEditText etUsername, etPassword;
    private MaterialButton btnLogin;
    private AppViewModel appViewModel;
    private SharedPreferences sharedPreferences;
    String myPreference = "myPref";
    private Boolean isFirstTry = true;
    private ApiService apiService;
    private static final int RC_SIGN_IN = 100;
    private SignInClient mGoogleSignInClient;
    private FirebaseAuth mAuth;
    BeginSignInRequest _beginSignInRequest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_login);

        FirebaseApp.initializeApp(context);
        etUsername = findViewById(R.id.etUseName);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.login);
        _tvSignIn = findViewById(R.id.sign_in);
        _tvSignIn.setPaintFlags(_tvSignIn.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        apiService = ApiUtils.getApiService(this);

        sharedPreferences = getApplicationContext().getSharedPreferences(myPreference, Context.MODE_PRIVATE);
        if(sharedPreferences.getBoolean("IsLogged",false)){
            Intent i = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(i);
            finish();
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnLogin.setOnClickListener(view -> {
            String Username = etUsername.getText()+"";
            Log.e("Username",Username);
            String password = etPassword.getText()+"";
            Log.e("password",password);
            apiService.checkLogin(Username,password).enqueue(new Callback<LoginModel>() {
                @Override
                public void onResponse(Call<LoginModel> call, Response<LoginModel> response) {
                    if (response.isSuccessful()){
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("LoggedUser",response.body().getResponseObject().get(0).getUserCode());
                        Log.e("LoggedUser",response.body().getResponseObject().get(0).getUserCode());
                        editor.putBoolean("IsLogged",true);
                        editor.commit();
                        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                        startActivity(intent);
                        finish();
                        Toast.makeText(getApplicationContext(), response.body().getStatusMessage(), Toast.LENGTH_SHORT).show();
                    }else {
                        Toast.makeText(getApplicationContext(), response.body().getStatusMessage(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<LoginModel> call, Throwable t) {
                    Toast.makeText(getApplicationContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("TAG",t.toString());
                    t.printStackTrace();
                }
            });
        });

        // Google Permissions
        /*GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id)) // Get it from google-services.json
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);*/

        mGoogleSignInClient = Identity.getSignInClient(this);
        _beginSignInRequest = BeginSignInRequest.builder()
                .setGoogleIdTokenRequestOptions(BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                        .setSupported(true)
                        .setServerClientId(getString(R.string.default_web_client_id))
                        .setFilterByAuthorizedAccounts(false)
                        .build())
                .build();
        mAuth = FirebaseAuth.getInstance();
        _tvSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signIn();
            }
        });
    }

    private void signIn() {
        /*Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        _ResultLauncher.launch(signInIntent );*/
       // startActivityForResult(signInIntent, RC_SIGN_IN);
        mGoogleSignInClient.beginSignIn(_beginSignInRequest)
                .addOnSuccessListener(this, result -> {
                    try{
                        startIntentSenderForResult(result.getPendingIntent().getIntentSender(), RC_SIGN_IN,
                                null, 0, 0, 0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                })
                .addOnFailureListener(this, e ->
                                Log.e("SignIn", "Sign-in failed: " + e.getMessage())
                );
    }

    /*private final ActivityResultLauncher<Intent> _ResultLauncher =  registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult o) {
            if (o.getResultCode() == RESULT_OK) {
                Task<GoogleSignInAccount> _AccountTask = GoogleSignIn.getSignedInAccountFromIntent(o.getData());
                try {
                    GoogleSignInAccount _account = _AccountTask.getResult(ApiException.class);
                    String firstName = _account.getGivenName();   // First Name
                    String lastName = _account.getFamilyName();   // Last Name
                    String email = _account.getEmail();           // Email
                    String idToken = _account.getIdToken();       // Google Token
                    Log.e("TAG_idToken",idToken);
                    Log.e("TAG_email",email);
                    Log.e("TAG_firstName",firstName);
                    Log.e("TAG_lastName",lastName);
                    AuthCredential _AuthCredential = GoogleAuthProvider.getCredential(_account.getIdToken(),null);
                    mAuth.signInWithCredential(_AuthCredential).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()){
                                mAuth = FirebaseAuth.getInstance();
                                FirebaseUser user = mAuth.getCurrentUser();
                                String phoneNo = user.getPhoneNumber();
                                Log.e("TAG_phoneNo",phoneNo);
                                Glide.with(LoginActivity.this).load(mAuth.getCurrentUser().getPhotoUrl());
                                Toast.makeText(LoginActivity.this,"Sign In Successfully",Toast.LENGTH_SHORT).show();
                            }else {
                                Toast.makeText(LoginActivity.this,"Sign In Failed:"+task.getException(),Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                } catch (ApiException e) {
                    e.printStackTrace();
                }
            }
        }
    });*/

   /* @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {

            try {
                GoogleSignInAccount account = GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException.class);
                firebaseAuthWithGoogle(account);
            } catch (ApiException e) {
                Log.w("GoogleSignIn", "SignIn Failed", e);
                Toast.makeText(this, "Google Sign-In Failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(GoogleSignInAccount account) {
        AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        Toast.makeText(LoginActivity.this, "Welcome " + user.getDisplayName(), Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Authentication Failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }*/

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RC_SIGN_IN){
            try {
                SignInCredential _signInCredential = mGoogleSignInClient.getSignInCredentialFromIntent(data);
                String _token = _signInCredential.getGoogleIdToken();
                Log.e("TAG_idToken",_token);
                if (_token != null){
                    firebaseAuthWithGoogle(_token);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void firebaseAuthWithGoogle(String token) {
        AuthCredential credential = GoogleAuthProvider.getCredential(token, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this,task -> {
                    if (task.isSuccessful()){
                        FirebaseUser _user = mAuth.getCurrentUser();
                        Toast.makeText(LoginActivity.this, "Welcome " + _user.getDisplayName(), Toast.LENGTH_SHORT).show();
                    }
                    else{
                        Toast.makeText(LoginActivity.this, "Authentication Failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        isFirstTry = true;
    }
}
