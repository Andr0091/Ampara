package com.example.ampara.alarmes

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun PermissoesAlarmes(alarmes: AlarmesLocais, mostrarCanal: Boolean = true) {
    val ctx = LocalContext.current
    var atualizacao by remember { mutableIntStateOf(0) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, evento -> if (evento == Lifecycle.Event.ON_RESUME) atualizacao++ }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }
    val prefs = remember { ctx.getSharedPreferences("ampara_permissoes_avisos", android.content.Context.MODE_PRIVATE) }
    val pedido = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        prefs.edit().putBoolean("solicitada", true).apply()
        atualizacao++
    }
    val habilitadas = remember(atualizacao) { alarmes.avisosPermitidos() }
    val exatas = remember(atualizacao) { alarmes.exatosPermitidos() }
    if (!habilitadas) {
        Text("Os avisos estão desativados. Seus lembretes continuam salvos no aparelho.")
        TextButton(onClick = {
            if (Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(ctx,
                    Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED &&
                (!prefs.getBoolean("solicitada", false) ||
                 (ctx as? android.app.Activity)?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true)) {
                pedido.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName))
            }
        }) { Text("Ativar avisos dos lembretes") }
    }
    if (!exatas) {
        Text("Sem acesso a alarmes exatos, o aviso poderá atrasar. Avisos com mais de uma hora de atraso serão ignorados.")
        TextButton(onClick = {
            if (Build.VERSION.SDK_INT >= 31) runCatching {
                ctx.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}")))
            }
        }) { Text("Autorizar horário exato") }
    }
    if (mostrarCanal) TextButton(onClick = {
        ctx.startActivity(Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName).putExtra(Settings.EXTRA_CHANNEL_ID, AlarmesLocais.CANAL))
    }) { Text("Som e vibração dos lembretes") }
}
