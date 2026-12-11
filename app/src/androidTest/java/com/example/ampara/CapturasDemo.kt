package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.test.platform.app.InstrumentationRegistry

/** Somente fixtures dos testes, nunca a sessão de usuário que estava aberta. */
internal fun capturaDemo(compose:ComposeTestRule,nome:String,alvo:String?=null) {
    val i=InstrumentationRegistry.getInstrumentation()
    if(InstrumentationRegistry.getArguments().getString("capturasDemo")!="true") return
    alvo?.let { compose.onAllNodesWithText(it,substring=true).onFirst().assertExists() }
    compose.waitForIdle()
    i.waitForIdleSync()
    val file=java.io.File(i.targetContext.getExternalFilesDir(null),"demo-final/$nome.png")
    file.parentFile!!.mkdirs()
    val bitmap=checkNotNull(i.uiAutomation.takeScreenshot())
    file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it) }
    bitmap.recycle()
}
