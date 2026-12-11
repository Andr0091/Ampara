package com.example.ampara

import android.app.NotificationManager
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import com.example.ampara.alarmes.AlarmesLocais

/** Estados reais do Android; permissões alteradas somente por adb no AVD novo. */
class CompatibilidadeAndroid13Test {
    @Test fun permissoesECanalSemExcecao() = runBlocking {
        check(Build.VERSION.SDK_INT >= 33)
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val c=EntryPointAccessors.fromApplication(ctx, ComponentesTesteAlarmes::class.java)
        val concedido=InstrumentationRegistry.getArguments().getString("fase")=="concedido"
        assertEquals(concedido,c.alarmes().avisosPermitidos())
        assertEquals(concedido,c.alarmes().exatosPermitidos())
        c.alarmes().reconciliar() // percorre fallback real com acesso exato negado.
        val canal=ctx.getSystemService(NotificationManager::class.java).getNotificationChannel(AlarmesLocais.CANAL)
        assertNotNull(canal)
        if(!concedido) {
            assertTrue(ctx.getSystemService(NotificationManager::class.java).activeNotifications.none{it.tag?.startsWith("ampara:")==true})
        }
        println("COMPATIBILIDADE: API=${Build.VERSION.SDK_INT}; permissões=${if(concedido) "concedidas" else "negadas/revogadas"}; canal preservado; reconciliação sem SecurityException")
    }
}
