package com.example.ampara.ui.screens.auth.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.ampara.model.enums.PerfilAcessibilidade
import com.example.ampara.ui.theme.textFieldColors
import com.example.ampara.ui.theme.AmparaTheme
import com.example.ampara.ui.screens.perfil.ConfiguracoesAcessibilidade
import com.example.ampara.ui.screens.perfil.TamanhoFonteOpcao
import com.example.ampara.ui.screens.perfil.recomendada
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

internal object TelefoneBrasilVisual : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw=text.text
        if(raw.isEmpty()) return TransformedText(text,OffsetMapping.Identity)
        val origem=IntArray(raw.length+1)
        val pontos=mutableListOf<Int>()
        val visual=buildString {
            raw.forEachIndexed { i,c ->
                if(i==0) append("(")
                if(i==2) append(") ")
                if(i==if(raw.length>10) 7 else 6) append("-")
                origem[i]=length;pontos.add(length);append(c)
            }
            origem[raw.length]=length
        }
        return TransformedText(AnnotatedString(visual),object:OffsetMapping {
            override fun originalToTransformed(offset:Int)=origem[offset.coerceIn(0,raw.length)]
            override fun transformedToOriginal(offset:Int)=pontos.count { it < offset }
        })
    }
}

/** Regra apenas desta etapa; não altera credenciais ou provedores de contas existentes. */
internal fun emailOnboardingValido(valor: String): Boolean {
    val email = com.example.ampara.seguranca.CredenciaisLocais.normalizarEmail(valor)
    return com.example.ampara.seguranca.CredenciaisLocais.emailValido(email) &&
        email.substringAfter('@') in setOf("gmail.com", "outlook.com", "hotmail.com")
}

data class OnboardingDados(
    val perfil: PerfilAcessibilidade = PerfilAcessibilidade.PADRAO,
    val nome: String = "",
    val telefone: String = "",
    val email: String? = null,
    val tamanhoFonte: String = "MEDIO",
    val altoContraste: Boolean = false,
    val eParaMesmoUsuario: Boolean = true,
    val ehApoiador: Boolean = false,
    val criarIdentidadeOnline: Boolean = false,
    val codigoPareamento: String? = null
)

@Composable
fun OnboardingScreen(
    salvando: Boolean = false,
    onNavigateToLogin: () -> Unit,
    onConcluirUsuarioPrincipal: (OnboardingDados, (String) -> Unit) -> Unit,
    onConcluirApoiador: (OnboardingDados, (String) -> Unit) -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(1) }
    var perfil by rememberSaveable { mutableStateOf<PerfilAcessibilidade?>(null) }
    var nome by rememberSaveable { mutableStateOf("") }
    var telefone by rememberSaveable(stateSaver=TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    var email by rememberSaveable { mutableStateOf("") }
    var ajuda by rememberSaveable { mutableStateOf(false) }
    var mesmoUsuario by rememberSaveable { mutableStateOf(true) }
    var escolherOutraPessoa by rememberSaveable { mutableStateOf(false) }
    var outraPessoa by rememberSaveable { mutableStateOf<String?>(null) }
    var salvarOnline by rememberSaveable { mutableStateOf(false) }
    var erro by rememberSaveable { mutableStateOf<String?>(null) }
    val recomendacao = perfil?.let { ConfiguracoesAcessibilidade().recomendada(it) }
        ?: ConfiguracoesAcessibilidade(tamanhoFonte=TamanhoFonteOpcao.EXTRA_GRANDE,altoContraste=true)
    val toqueAmpliado = perfil == null || perfil in setOf(PerfilAcessibilidade.ELDER,PerfilAcessibilidade.VISUAL,PerfilAcessibilidade.MOTORA)
    val view = LocalView.current
    androidx.activity.compose.BackHandler(enabled=salvando) {}
    fun voltar() {
        erro=null
        when {
            step==4 && ajuda -> ajuda=false
            step==5 && escolherOutraPessoa -> escolherOutraPessoa=false
            step>1 -> step--
        }
    }
    fun concluir() {
        val apoio = !mesmoUsuario && outraPessoa=="REDE_APOIO"
        val perfilFinal = if(apoio) PerfilAcessibilidade.PADRAO else checkNotNull(perfil)
        val configFinal = ConfiguracoesAcessibilidade().recomendada(perfilFinal)
        val dados=OnboardingDados(perfil=perfilFinal,nome=nome.trim(),telefone=telefone.text,
            email=email.ifBlank { null },
            tamanhoFonte=configFinal.tamanhoFonte.name,altoContraste=configFinal.altoContraste,
            criarIdentidadeOnline=salvarOnline, eParaMesmoUsuario=mesmoUsuario,ehApoiador=!mesmoUsuario && outraPessoa=="REDE_APOIO")
        if(dados.ehApoiador) onConcluirApoiador(dados){erro=it}
        else onConcluirUsuarioPrincipal(dados){erro=it}
    }
    AmparaTheme(darkTheme=false,fontScale=recomendacao.tamanhoFonte.scale,altoContraste=recomendacao.altoContraste,
        perfil=if(toqueAmpliado) PerfilAcessibilidade.MOTORA else PerfilAcessibilidade.PADRAO) {
    Surface(color=MaterialTheme.colorScheme.background,contentColor=MaterialTheme.colorScheme.onBackground) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding()
        .imePadding().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Text("Etapa $step de 5",Modifier.weight(1f),style=MaterialTheme.typography.labelMedium)
            TextButton(enabled=!salvando,onClick={perfil=null;step=1;onNavigateToLogin()}){Text("Entrar ou criar conta")}
        }
        LinearProgressIndicator(progress={step/5f},trackColor=MaterialTheme.colorScheme.primary.copy(alpha=.15f),
            modifier=Modifier.fillMaxWidth().height(6.dp),drawStopIndicator={})
        val pergunta=when(step) {
            1 -> "Qual desses perfis combina mais com você?"
            2 -> "Como devemos te chamar?"
            3 -> "Qual o telefone de contato?"
            4 -> if(ajuda) "Preciso de ajuda" else "Qual é o seu e-mail?"
            else -> "É você que vai usar o aplicativo?"
        }
        Text(pergunta,style=MaterialTheme.typography.titleLarge,modifier=Modifier.semantics { heading() })
        LeituraOnboarding(pergunta,automatica=perfil==null || perfil in setOf(PerfilAcessibilidade.ELDER,PerfilAcessibilidade.VISUAL),salvando=salvando)
        when(step) {
            1 -> { Text("A visualização será ajustada ao perfil escolhido.",style=MaterialTheme.typography.bodySmall)
            PerfilAcessibilidade.entries.forEach { opcao ->
                val titulo=when(opcao) {
                    PerfilAcessibilidade.PADRAO -> "Perfil padrão"
                    PerfilAcessibilidade.ELDER -> "Idoso"
                    PerfilAcessibilidade.AUDITION -> "Deficiência auditiva"
                    PerfilAcessibilidade.VISUAL -> "Deficiência visual"
                    PerfilAcessibilidade.MOTORA -> "Deficiência motora"
                }
                OpcaoOnboarding(titulo,perfil==opcao,!salvando){perfil=opcao
                    if(opcao!=PerfilAcessibilidade.PADRAO) view.performHapticFeedback(
                        if(opcao==PerfilAcessibilidade.VISUAL) android.view.HapticFeedbackConstants.LONG_PRESS
                        else android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                }
            } }
            2 -> OutlinedTextField(value=nome,onValueChange={nome=it;erro=null},label={Text("Nome completo")},
                enabled=!salvando,singleLine=true,colors=textFieldColors(),modifier=Modifier.fillMaxWidth())
            3 -> OutlinedTextField(value=telefone,onValueChange={ novo ->
                val numeros=novo.text.filter { it in '0'..'9' }.take(11)
                fun posicao(i:Int)=novo.text.take(i).count { it in '0'..'9' }.coerceAtMost(numeros.length)
                telefone=TextFieldValue(numeros,TextRange(posicao(novo.selection.start),posicao(novo.selection.end)));erro=null
            },label={Text("Telefone / Celular")},visualTransformation=TelefoneBrasilVisual,enabled=!salvando,singleLine=true,
                keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Phone),colors=textFieldColors(),modifier=Modifier.fillMaxWidth())
            4 -> if(ajuda) {
                Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.primaryContainer,
                    contentColor=MaterialTheme.colorScheme.onPrimaryContainer) {
                    Text("Peça ajuda a uma pessoa de confiança. Você também pode usar o Ampara sem e-mail.",
                        modifier=Modifier.fillMaxWidth().padding(20.dp))
                }
                TextButton(enabled=!salvando,onClick={ajuda=false;erro=null}){Text("Informar meu e-mail")}
                OutlinedButton(enabled=!salvando,onClick={email="";ajuda=false;erro=null;step=5},modifier=Modifier.fillMaxWidth()) {
                    Text("Continuar cadastro sem e-mail")
                }
            } else {
                OutlinedTextField(value=email,onValueChange={email=it;erro=null},label={Text("E-mail")},enabled=!salvando,
                    isError=erro!=null,supportingText={erro?.let {Text(it)}},singleLine=true,
                    keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Email),colors=textFieldColors(),modifier=Modifier.fillMaxWidth())
                TextButton(enabled=!salvando,onClick={ajuda=true;erro=null}){Text("Não sei meu e-mail")}
            }
            5 -> if(escolherOutraPessoa) {
                OpcaoOnboarding("Estou configurando para outra pessoa usar",outraPessoa=="CONFIGURAR_OUTRO",!salvando){outraPessoa="CONFIGURAR_OUTRO";erro=null}
                OpcaoOnboarding("Quero ser um apoio",outraPessoa=="REDE_APOIO",!salvando){outraPessoa="REDE_APOIO";erro=null}
            } else {
                OpcaoOnboarding("Sim, sou eu que vou usar",mesmoUsuario,!salvando){mesmoUsuario=true;outraPessoa=null}
                OpcaoOnboarding("Não, estou configurando para outra pessoa",!mesmoUsuario,!salvando){mesmoUsuario=false}
            }
        }
        if(step==5) {
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                Checkbox(checked=salvarOnline,enabled=!salvando,onCheckedChange={salvarOnline=it})
                Text("Salvar também meu perfil básico online.",Modifier.weight(1f))
            }
            Text("Envia nome, papel e identificadores. Identidade temporária, sem recuperação por e-mail ou senha.",style=MaterialTheme.typography.bodySmall)
        }
        if(erro!=null && (step!=4 || ajuda)) Text(erro!!,color=MaterialTheme.colorScheme.error)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            if(step>1) OutlinedButton(enabled=!salvando,onClick={voltar()},modifier=Modifier.weight(1f).heightIn(min=if(toqueAmpliado) 64.dp else 48.dp)){Text("Voltar")}
            Button(enabled=!salvando && (step!=1 || perfil!=null),onClick={
                when(step) {
                    1 -> step=2
                    2 -> if(nome.isBlank()) erro="Por favor, informe o seu nome para continuar." else {erro=null;step=3}
                    3 -> if(telefone.text.length !in 10..11) erro="Informe um telefone com DDD e 10 ou 11 dígitos." else {erro=null;step=4}
                    4 -> if(!emailOnboardingValido(email)) erro="Informe um e-mail válido do Gmail, Outlook ou Hotmail para continuar." else {
                        email=com.example.ampara.seguranca.CredenciaisLocais.normalizarEmail(email);erro=null;step=5
                    }
                    5 -> when {
                        mesmoUsuario -> concluir()
                        !escolherOutraPessoa -> {escolherOutraPessoa=true;erro=null}
                        outraPessoa==null -> erro="Escolha como deseja continuar."
                        else -> concluir()
                    }
                }
            },modifier=Modifier.weight(1f).heightIn(min=if(toqueAmpliado) 64.dp else 48.dp)){
                Text(if(salvando) "Salvando..." else if(step==5 || step==1) "Continuar" else "Próximo")
            }
        }
    }
    }
    }
}

@Composable
private fun OpcaoOnboarding(titulo:String,selecionado:Boolean,habilitado:Boolean,onClick:()->Unit) {
    Surface(shape=MaterialTheme.shapes.medium,
        border=androidx.compose.foundation.BorderStroke(if(selecionado) 2.dp else 1.dp,
            if(selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        color=if(selecionado)MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface) {
        Row(Modifier.fillMaxWidth().heightIn(min=LocalMinimumInteractiveComponentSize.current).selectable(selected=selecionado,enabled=habilitado,role=Role.RadioButton,onClick=onClick)
            .padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
            RadioButton(selected=selecionado,onClick=null,enabled=habilitado)
            Text(titulo,Modifier.weight(1f).padding(start=12.dp))
        }
    }
}
