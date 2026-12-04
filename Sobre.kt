@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.dividas

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** >>> TROQUE ESTES 3 VALORES antes de publicar <<< */
object Info {
    const val DEV_NAME = "WellForced"
    const val EMAIL = "wellforced@gmail.com"
    const val POLICY_URL = "https://wellforced.github.io/minhas-dividas-privacidade/"
    /** Arquivo que o app consulta ao abrir para saber se existe versão nova. */
    val UPDATE_URL: String get() = POLICY_URL.trimEnd('/') + "/versao.json"
}

fun openUrl(ctx: Context, url: String) {
    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(ctx, "Não consegui abrir o link", Toast.LENGTH_LONG).show() }
}

fun sendMail(ctx: Context) {
    val i = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(Info.EMAIL)); putExtra(Intent.EXTRA_SUBJECT, "Minhas Dívidas - contato")
    }
    runCatching { ctx.startActivity(i) }.onFailure { Toast.makeText(ctx, "Nenhum app de e-mail encontrado", Toast.LENGTH_LONG).show() }
}

val PRIVACY: List<Pair<String, String>> = listOf(
    "1. Quem somos" to "O Minhas Dívidas é um aplicativo para organizar dívidas, parcelas, vencimentos e salário. Desenvolvedor responsável: ${Info.DEV_NAME}. Contato: ${Info.EMAIL}.",
    "2. Dados que coletamos" to "Conta: e-mail e senha (gerenciados pelo Firebase Authentication; nós não temos acesso à sua senha) ou, no modo anônimo, apenas um identificador anônimo gerado automaticamente. Dados que você cadastra: nomes e valores das dívidas, datas de vencimento, parcelas, categorias, observações, nomes e fotos (miniaturas que você escolher) de pessoas (inclusive de quem lhe deve), valores a receber, valores e dias de pagamento do salário. Notificações: um identificador do aparelho (token do Firebase Cloud Messaging) para entregar avisos. Preferências no aparelho: tema, modo simples e tipo de visualização.",
    "3. O que NÃO coletamos" to "Não coletamos localização, contatos, mensagens, microfone nem dados bancários. As únicas imagens guardadas são as miniaturas de perfil que você escolhe para as pessoas cadastradas. O app não pede número de cartão, senha de banco ou CPF. Não exibimos anúncios.",
    "4. Para que usamos os dados" to "Para fazer o app funcionar: guardar e sincronizar suas dívidas entre os aparelhos da mesma conta, calcular totais, gráficos e cores, enviar lembretes de vencimento e, se você permitir, enviar avisos, novidades e conselhos.",
    "5. Onde os dados ficam" to "Os dados ficam nos serviços do Google Firebase (Authentication, Cloud Firestore e Cloud Messaging), em servidores do Google, com transmissão criptografada (HTTPS). As regras de segurança permitem que cada conta acesse somente os próprios dados.",
    "6. Compartilhamento" to "Não vendemos nem alugamos seus dados e não os compartilhamos com anunciantes. O Google (Firebase) atua como operador da infraestrutura. Quem usar o mesmo login que você enxerga os mesmos dados: compartilhe a conta apenas com quem você confia.",
    "7. Modo anônimo" to "Ao entrar sem conta, seus dados ficam ligados a um identificador anônimo deste aparelho. Se você desinstalar o app, limpar os dados ou sair, pode perder o acesso a eles. Para evitar isso, vincule um e-mail em Configurações.",
    "8. Seus direitos (LGPD)" to "Você pode confirmar a existência de tratamento, acessar, corrigir, exportar e excluir seus dados e revogar consentimentos. Dentro do app, você edita e apaga suas dívidas a qualquer momento e pode excluir a conta e todos os dados em Configurações > Excluir minha conta e dados. Também pode pedir pelo e-mail ${Info.EMAIL}.",
    "9. Por quanto tempo guardamos" to "Enquanto sua conta existir. Ao excluir a conta, os dados são apagados; cópias técnicas de segurança podem permanecer por um período limitado até serem removidas automaticamente.",
    "10. Notificações e avisos" to "Os lembretes de vencimento são gerados no próprio aparelho. Avisos, novidades e conselhos são enviados pelo Firebase Cloud Messaging e podem ser desligados na aba Salário (Avisos do app) ou nas configurações de notificação do Android.",
    "11. Crianças" to "O app não é direcionado a crianças. Menores de 18 anos devem usá-lo com autorização de um responsável.",
    "12. Segurança" to "Usamos os recursos de segurança do Firebase e conexões criptografadas. Nenhum sistema é 100% seguro; use uma senha forte e não compartilhe o seu acesso.",
    "13. Mudanças nesta política" to "Podemos atualizar esta política. Quando houver mudanças relevantes, avisaremos no app. Última atualização: 25 de novembro de 2026.",
    "14. Contato" to "Dúvidas ou pedidos sobre seus dados: ${Info.EMAIL}.",
)

val TERMS: List<Pair<String, String>> = listOf(
    "1. Aceitação" to "Ao usar o Minhas Dívidas você concorda com estes termos e com a Política de Privacidade. Se não concordar, não use o app.",
    "2. O que o app é" to "Uma ferramenta de organização pessoal de dívidas e vencimentos. Ele não é consultoria financeira, jurídica, contábil nem de investimentos. Os gráficos, cores e conselhos têm caráter informativo.",
    "3. Seus dados e sua responsabilidade" to "Você é responsável pelas informações que cadastra, pela exatidão delas e por manter seu login em segurança. Quem tiver acesso à sua conta pode ver e alterar seus dados.",
    "4. Lembretes e notificações" to "Os avisos dependem do sistema do aparelho, da bateria, da internet e de permissões, e podem atrasar ou falhar. Não nos responsabilizamos por multas, juros ou prejuízos causados por pagamento em atraso. Confira sempre seus vencimentos nos canais oficiais dos credores.",
    "5. Uso adequado" to "Não use o app para fins ilegais, nem tente acessar dados de outras pessoas ou prejudicar o funcionamento do serviço.",
    "6. Disponibilidade" to "O app é oferecido como está, sem garantia de funcionamento ininterrupto. Podemos alterar, suspender ou encerrar recursos a qualquer momento, procurando avisar com antecedência.",
    "7. Encerramento" to "Você pode parar de usar o app e excluir sua conta quando quiser, em Configurações. Podemos suspender contas usadas de forma abusiva.",
    "8. Mudanças" to "Estes termos podem ser atualizados. O uso continuado após a mudança indica concordância.",
    "9. Lei aplicável" to "Estes termos seguem as leis do Brasil.",
    "10. Contato" to "${Info.EMAIL}.",
)

fun aboutSections(version: String): List<Pair<String, String>> = listOf(
    "Minhas Dívidas" to "Organize dívidas, parcelas e vencimentos, veja tudo em lista ou calendário e acompanhe quanto do salário está comprometido.",
    "Versão" to "$version",
    "Desenvolvedor" to "${Info.DEV_NAME}",
    "Contato" to "${Info.EMAIL}",
    "Tecnologias" to "Feito com Kotlin, Jetpack Compose e Firebase.",
    "Aviso" to "O app é uma ferramenta de organização e não substitui orientação financeira profissional.",
)

@Composable
fun DocDialog(kind: String, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val version = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "1.0" }
    val (title, sections) = when (kind) {
        "privacy" -> "🔒 Política de Privacidade" to PRIVACY
        "terms" -> "📄 Termos de Uso" to TERMS
        else -> "ℹ️ Sobre o app" to aboutSections(version)
    }
    AlertDialog(onDismissRequest = onClose, title = { Text(title) },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            sections.forEach { (h, t) -> Text(h, fontWeight = FontWeight.Bold); Text(t, fontSize = 13.sp) }
            if (kind == "privacy" || kind == "terms") TextButton({ openUrl(ctx, Info.POLICY_URL) }) { Text("🌐 Abrir versão online") }
        } },
        confirmButton = { TextButton(onClose) { Text("Fechar") } })
}
