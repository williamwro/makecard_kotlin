package br.com.makecard;

import static br.com.makecard.AppController.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import br.com.makecard.databinding.ActivityHome2MenuBinding;
import br.com.makecard.util.ThemeHelper;

public class Home2ActivityMenu extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityHome2MenuBinding binding;
    String senha;
    String cartao;
    String nome_divisao;
    String nome_associado_string;
    String Mes_Corrente;
    FirebaseAuth mAuth;
    FirebaseUser user;
    FirebaseFirestore firebaseFirestore;
    String newToken;
    String UID_;
    String email;
    String matricula;
    String cpf;
    String empregador;
    private Map<String, String> params;
    public RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHome2MenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        View root = findViewById(R.id.container_home2_menu);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars());
                v.setPadding(v.getPaddingLeft(), statusBarInsets.top, v.getPaddingRight(), 0);
                return insets;
            });
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavigation, (v, insets) -> {
            Insets navBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), navBarInsets.bottom);
            return insets;
        });

        setSupportActionBar(binding.toolbar);

        if (savedInstanceState != null) {
            nome_associado_string = savedInstanceState.getString("nome", "");
            cartao                = savedInstanceState.getString("cartao", "");
            nome_divisao          = savedInstanceState.getString("nome_divisao", "");
            Mes_Corrente          = savedInstanceState.getString("Mes_Corrente", "");
            email                 = savedInstanceState.getString("email", "");
            matricula             = savedInstanceState.getString("matricula", "");
            cpf                   = savedInstanceState.getString("cpf", "");
            empregador            = savedInstanceState.getString("empregador", "");
            senha                 = savedInstanceState.getString("senha", "");
        } else {
            Intent intent         = getIntent();
            if (intent != null) {
                nome_associado_string = intent.getStringExtra("nome");
                cartao                = intent.getStringExtra("cartao");
                nome_divisao          = intent.getStringExtra("nome_divisao");
                Mes_Corrente          = intent.getStringExtra("Mes_Corrente");
                email                 = intent.getStringExtra("email");
                matricula             = intent.getStringExtra("matricula");
                cpf                   = intent.getStringExtra("cpf");
                empregador            = intent.getStringExtra("empregador");
                senha                 = intent.getStringExtra("senha");
            }
        }
        if (nome_associado_string == null) nome_associado_string = "";
        if (cartao == null) cartao = "";
        if (nome_divisao == null) nome_divisao = "";
        if (Mes_Corrente == null) Mes_Corrente = "";
        if (email == null) email = "";
        if (matricula == null) matricula = "";
        if (cpf == null) cpf = "";
        if (empregador == null) empregador = "";
        if (senha == null) senha = "";

        if (getSupportActionBar() != null) {
            if (!nome_associado_string.isEmpty()) {
                getSupportActionBar().setSubtitle(nome_associado_string);
            }
        }

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_home2_activity_menu);
        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            mAppBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.nav_saldo_assoc, R.id.nav_extrato_assoc, R.id.nav_convenios_assoc, R.id.nav_qrcode_assoc, R.id.nav_dados_assoc)
                    .build();

            NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

            OnBackPressedCallback callback = new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    if (navController.getCurrentDestination() != null &&
                            navController.getCurrentDestination().getId() != R.id.nav_saldo_assoc) {
                        navController.navigate(R.id.nav_saldo_assoc);
                    } else {
                        finish();
                    }
                }
            };
            getOnBackPressedDispatcher().addCallback(this, callback);
        }

        firebaseFirestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        get_Token();
    }

    public void get_Token() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        return;
                    }
                    newToken = task.getResult();
                    if (mAuth.getCurrentUser() != null) {
                        FirebaseUser currentUser = mAuth.getCurrentUser();
                        if (email != null && !email.trim().isEmpty() && !email.equalsIgnoreCase("null") &&
                            senha != null && !senha.trim().isEmpty() && !senha.equalsIgnoreCase("null")) {
                            entrar_por_email_senha(email, senha);
                        } else {
                            updateUI(currentUser);
                        }
                        Locale BRAZIL = Locale.forLanguageTag("pt-BR");
                        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", BRAZIL);
                        Date data = new Date();
                        Calendar cal = Calendar.getInstance();
                        cal.setTime(data);
                        Date data_atual = cal.getTime();
                        String data_completa = dateFormat.format(data_atual);
                        Map<String, Object> docData = new HashMap<>();
                        docData.put("cartao", cartao);
                        docData.put("cpf", cpf);
                        docData.put("email", email);
                        docData.put("data_criado", data_completa);
                        docData.put("token", newToken);
                        mAuth = FirebaseAuth.getInstance();
                        FirebaseUser fbUser = mAuth.getCurrentUser();
                        if (fbUser != null) {
                            UID_ = fbUser.getUid();
                            firebaseFirestore.collection("usuario_cartao")
                                    .document(UID_)
                                    .set(docData).addOnSuccessListener(aVoid -> Log.d(TAG, "DocumentSnapshot successfully written!"))
                                    .addOnFailureListener(e -> Log.w(TAG, "Error writing document", e));
                        }
                        atualiza_token_associado(matricula, empregador, newToken);
                    }
                });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("nome", nome_associado_string);
        outState.putString("cartao", cartao);
        outState.putString("nome_divisao", nome_divisao);
        outState.putString("Mes_Corrente", Mes_Corrente);
        outState.putString("email", email);
        outState.putString("matricula", matricula);
        outState.putString("cpf", cpf);
        outState.putString("empregador", empregador);
        outState.putString("senha", senha);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_option_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_change_theme) {
            ThemeHelper.showThemeChooserDialog(this);
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            new AlertDialog.Builder(this)
                    .setTitle("Sair do aplicativo?")
                    .setMessage("Deseja encerrar a sessão?")
                    .setPositiveButton(R.string.ok, (dialog, id) -> {
                        Intent intent = new Intent(getApplicationContext(), Activity_tela_User.class);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_home2_activity_menu);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    private void updateUI(FirebaseUser user) {
        if (user == null) {
            mAuth.signInAnonymously().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    FirebaseUser user1 = mAuth.getCurrentUser();
                    updateUI(user1);
                } else {
                    updateUI(null);
                }
            });
        }
    }

    private void entrar_por_email_senha(String email, String password) {
        if (email != null && !email.trim().isEmpty() && !email.equalsIgnoreCase("null") &&
            password != null && !password.trim().isEmpty() && !password.equalsIgnoreCase("null")) {
            try {
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                FirebaseUser user = mAuth.getCurrentUser();
                                if (task.isSuccessful()) {
                                    updateUI(user);
                                } else {
                                    updateUI(null);
                                }
                            }
                        });
            } catch (Exception e) {
                Log.e(TAG, "Erro signInWithEmailAndPassword", e);
            }
        }
    }

    public void atualiza_token_associado(String matricula, String empregador, String token) {
        String urlm = getResources().getString(R.string.HOST) + "associado_atualiza_token.php";
        requestQueue = Volley.newRequestQueue(Home2ActivityMenu.this);
        StringRequest stringRequest = new StringRequest(Request.Method.POST, urlm,
                response -> {
                }, error -> {
        }) {
            @Override
            public Map<String, String> getParams() {
                params = new HashMap<>();
                params.put("token", token != null ? token : "");
                params.put("matricula", matricula != null ? matricula : "");
                params.put("empregador", empregador != null ? empregador : "");
                return params;
            }
        };

        requestQueue.add(stringRequest);
    }
}
