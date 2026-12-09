package br.com.makecard

import android.Manifest
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.ContextCompat
import androidx.core.content.pm.PackageInfoCompat
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import br.com.makecard.databinding.ActivityTelaMenuBinding
import br.com.makecard.libupdate.Constants
import br.com.makecard.libupdate.InAppUpdateManager
import br.com.makecard.libupdate.InAppUpdateStatus

class TelaMenuActivity : AppCompatActivity() {

    private var mFirebaseRemoteConfig: FirebaseRemoteConfig? = null
    var activityTelaMenuBinding: ActivityTelaMenuBinding? = null
    var appUpdateManager: AppUpdateManager? = null

    private var inAppUpdateManager: InAppUpdateManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tela_menu)
        FirebaseApp.initializeApp(this)

        val composeView = findViewById<ComposeView>(R.id.compose_view)
        val versionCode = getVersionCode()
        val versao = "versão : $versionCode"

        composeView?.let {
            iniciarCompose(
                view = it,
                onUsuarioClick = {
                    val intent = Intent(applicationContext, Activity_tela_User::class.java)
                    startActivity(intent)
                },
                onConvenioClick = {
                    val intent = Intent(applicationContext, Menu2MainActivity::class.java)
                    startActivity(intent)
                },
                onPrivacidadeClick = {
                    val intent = Intent(applicationContext, PoliticaPrivacideActivity::class.java)
                    startActivity(intent)
                },
                versaoText = versao
            )
        }

        askNotificationPermission()
        checkForAppUpdate()

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val a = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(a)
            }
        }
        onBackPressedDispatcher.addCallback(this, callback)
    }

    fun getVersionCode(): Int {
        var pInfo: PackageInfo? = null
        var versionCode = 0
        try {
            pInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                packageManager.getPackageInfo(packageName, 0)
            }
            if (pInfo != null) {
                versionCode = PackageInfoCompat.getLongVersionCode(pInfo).toInt()
            }
        } catch (e: PackageManager.NameNotFoundException) {
            Log.i("MYLOG", "Name not found Exception " + e.message)
        }
        return versionCode
    }

    private fun checkForAppUpdate() {
        inAppUpdateManager = InAppUpdateManager.Builder(this)
            .mode(Constants.UpdateMode.IMMEDIATE)
            .resumeUpdates(true)
            .snackBarMessage("Uma nova versão do aplicativo está pronta!")
            .snackBarAction("ATUALIZAR")
            .handler(object : InAppUpdateManager.InAppUpdateHandler {
                override fun onInAppUpdateError(code: Int, error: Throwable?) {
                    Log.e(TAG, "Erro InAppUpdate: $code", error)
                }

                override fun onInAppUpdateStatus(status: InAppUpdateStatus) {
                    if (status.isDownloaded) {
                        Log.d(TAG, "Atualização baixada com sucesso!")
                    }
                }
            })
        inAppUpdateManager?.let { lifecycle.addObserver(it) }
        inAppUpdateManager?.checkForAppUpdate()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        inAppUpdateManager?.onActivityResult(requestCode, resultCode, data)
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) {
                // permission denied handler
            }
        }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED) {
                // permission granted
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    companion object {
        private const val TAG = "Sample"
    }
}
